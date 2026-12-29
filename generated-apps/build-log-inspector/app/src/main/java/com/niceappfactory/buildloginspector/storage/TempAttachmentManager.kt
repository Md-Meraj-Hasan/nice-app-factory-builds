package com.niceappfactory.buildloginspector.storage

import android.content.Context
import java.io.File
import java.nio.charset.StandardCharsets
import java.util.Collections
import java.util.UUID

data class TempClearOutcome(
    val cleared: Boolean,
    val verified: Boolean,
    val remainingCount: Int,
    val attempts: Int,
    val message: String,
    val error: String? = null
)

/**
 * Mandatory Temporary Attachment Auto-Deletion Policy Manager.
 * - Stores bug-report screenshots, images, logs, documents, and thumbnails
 *   exclusively inside a session-specific directory under app cacheDir.
 * - Never writes temporary attachments to Downloads, Gallery, or project storage.
 * - Protects active sessions during launch crash-recovery sweeps.
 * - Verifies complete removal with retry on session end and returns honest status.
 */
object TempAttachmentManager {

    const val CONFIRMATION_MESSAGE = "Temporary screenshots and attachments have been cleared."
    const val DEFAULT_FALLBACK_TTL_MS: Long = 6L * 60L * 60L * 1000L // 6 hours
    private const val ROOT_DIR_NAME = "ai-temp-sessions"
    private const val CLEANUP_MARKER = ".cleanup-pending"
    private const val META_FILE = "session.meta"
    private val SAFE_ID = Regex("^[a-zA-Z0-9_-]{8,64}$")
    private val activeSessions: MutableSet<String> = Collections.synchronizedSet(mutableSetOf())

    fun createSessionId(prefix: String = "bug"): String {
        val clean = prefix.replace(Regex("[^a-zA-Z0-9_-]"), "").take(12).ifEmpty { "bug" }
        return "${clean}_${UUID.randomUUID().toString().replace("-", "").take(16)}"
    }

    fun rootDir(context: Context): File = File(context.cacheDir, ROOT_DIR_NAME)

    fun startSession(baseRoot: File, sessionId: String, ttlMs: Long = DEFAULT_FALLBACK_TTL_MS): File {
        require(SAFE_ID.matches(sessionId)) { "Invalid temporary session ID." }
        val sessionDir = safeChild(baseRoot, sessionId)
        File(sessionDir, "files").mkdirs()
        File(sessionDir, "thumbs").mkdirs()
        val safeTtl = ttlMs.coerceIn(60_000L, 86_400_000L)
        val now = System.currentTimeMillis()
        File(sessionDir, META_FILE).writeText(
            "state=active\ncreatedAt=$now\nlastActivityAt=$now\nttlMs=$safeTtl\n",
            StandardCharsets.UTF_8
        )
        activeSessions.add(sessionId)
        return sessionDir
    }

    fun startSession(context: Context, sessionId: String, ttlMs: Long = DEFAULT_FALLBACK_TTL_MS): File =
        startSession(rootDir(context), sessionId, ttlMs)

    fun writeAttachment(
        baseRoot: File,
        sessionId: String,
        fileName: String,
        bytes: ByteArray,
        isThumbnail: Boolean = false
    ): File {
        require(SAFE_ID.matches(sessionId)) { "Invalid temporary session ID." }
        val sessionDir = safeChild(baseRoot, sessionId)
        if (!sessionDir.exists()) startSession(baseRoot, sessionId)
        val subDir = File(sessionDir, if (isThumbnail) "thumbs" else "files")
        subDir.mkdirs()
        val safeName = File(fileName).name.replace(Regex("[^a-zA-Z0-9._-]"), "_").take(80).ifEmpty { "attachment.bin" }
        val target = safeChild(subDir, "${System.currentTimeMillis()}-$safeName")
        target.writeBytes(bytes)
        touchMeta(sessionDir, "active")
        activeSessions.add(sessionId)
        return target
    }

    fun markSessionForCleanup(baseRoot: File, sessionId: String) {
        if (!SAFE_ID.matches(sessionId)) return
        activeSessions.remove(sessionId)
        val sessionDir = safeChildOrNull(baseRoot, sessionId) ?: return
        if (!sessionDir.exists()) return
        touchMeta(sessionDir, "marked_for_cleanup")
        runCatching { File(sessionDir, CLEANUP_MARKER).createNewFile() }
    }

    fun markSessionForCleanup(context: Context, sessionId: String) =
        markSessionForCleanup(rootDir(context), sessionId)

    fun clearSessionAndVerify(baseRoot: File, sessionId: String, maxAttempts: Int = 3): TempClearOutcome {
        if (!SAFE_ID.matches(sessionId)) {
            return TempClearOutcome(false, false, 0, 0, "Invalid temporary session ID.", "Invalid session ID")
        }
        activeSessions.remove(sessionId)
        val sessionDir = safeChildOrNull(baseRoot, sessionId)
            ?: return TempClearOutcome(false, false, 0, 0, "Unsafe temporary session path.", "Path rejected")
        if (!sessionDir.exists()) {
            return TempClearOutcome(true, true, 0, 1, CONFIRMATION_MESSAGE)
        }
        var lastError: String? = null
        var attempts = 0
        for (i in 1..maxAttempts.coerceAtLeast(1)) {
            attempts = i
            deleteRecursive(sessionDir)
            if (!sessionDir.exists()) {
                return TempClearOutcome(true, true, 0, attempts, CONFIRMATION_MESSAGE)
            }
            lastError = "Temporary files remained after cleanup attempt $i."
        }
        val remaining = countRecursive(sessionDir).coerceAtLeast(1)
        return TempClearOutcome(
            cleared = false,
            verified = false,
            remainingCount = remaining,
            attempts = attempts,
            message = "Failed to clear all temporary attachments ($remaining remaining).",
            error = lastError
        )
    }

    fun clearSessionAndVerify(context: Context, sessionId: String): TempClearOutcome =
        clearSessionAndVerify(rootDir(context), sessionId)

    fun sweepExpiredSessions(
        baseRoot: File,
        nowMs: Long = System.currentTimeMillis(),
        defaultTtlMs: Long = DEFAULT_FALLBACK_TTL_MS
    ): Int {
        if (!baseRoot.exists()) return 0
        val children = baseRoot.listFiles() ?: return 0
        var removed = 0
        for (dir in children) {
            if (!dir.isDirectory) continue
            val sid = dir.name
            if (activeSessions.contains(sid)) continue
            val meta = readMeta(dir)
            val state = meta["state"] ?: "marked_for_cleanup"
            val lastActivity = meta["lastActivityAt"]?.toLongOrNull() ?: dir.lastModified()
            val ttl = (meta["ttlMs"]?.toLongOrNull() ?: defaultTtlMs).coerceIn(60_000L, 86_400_000L)
            val marked = state == "marked_for_cleanup" || File(dir, CLEANUP_MARKER).exists()
            val expired = (nowMs - lastActivity) >= ttl
            if (!marked && !expired && state == "active") continue
            deleteRecursive(dir)
            if (!dir.exists()) removed++
        }
        return removed
    }

    fun sweepExpiredSessions(context: Context, defaultTtlMs: Long = DEFAULT_FALLBACK_TTL_MS): Int =
        sweepExpiredSessions(rootDir(context), System.currentTimeMillis(), defaultTtlMs)

    private fun safeChild(base: File, name: String): File {
        val candidate = File(base, name)
        val basePath = base.canonicalPath
        val candPath = candidate.canonicalPath
        require(candPath.startsWith(basePath + File.separator)) { "Unsafe path rejected." }
        return candidate
    }

    private fun safeChildOrNull(base: File, name: String): File? =
        runCatching { safeChild(base, name) }.getOrNull()

    private fun touchMeta(sessionDir: File, newState: String) {
        val existing = readMeta(sessionDir)
        val created = existing["createdAt"]?.toLongOrNull() ?: System.currentTimeMillis()
        val ttl = existing["ttlMs"]?.toLongOrNull() ?: DEFAULT_FALLBACK_TTL_MS
        val now = System.currentTimeMillis()
        runCatching {
            File(sessionDir, META_FILE).writeText(
                "state=$newState\ncreatedAt=$created\nlastActivityAt=$now\nttlMs=$ttl\n",
                StandardCharsets.UTF_8
            )
        }
    }

    private fun readMeta(sessionDir: File): Map<String, String> {
        val f = File(sessionDir, META_FILE)
        if (!f.exists()) return emptyMap()
        return runCatching {
            f.readLines(StandardCharsets.UTF_8)
                .mapNotNull { line ->
                    val idx = line.indexOf('=')
                    if (idx > 0) line.substring(0, idx) to line.substring(idx + 1) else null
                }
                .toMap()
        }.getOrDefault(emptyMap())
    }

    private fun deleteRecursive(target: File): Boolean {
        if (!target.exists()) return true
        if (target.isDirectory) {
            target.listFiles()?.forEach { deleteRecursive(it) }
        }
        return target.delete() || !target.exists()
    }

    private fun countRecursive(target: File): Int {
        if (!target.exists()) return 0
        if (!target.isDirectory) return 1
        return target.listFiles()?.sumOf { if (it.isDirectory) 1 + countRecursive(it) else 1 } ?: 0
    }
}
