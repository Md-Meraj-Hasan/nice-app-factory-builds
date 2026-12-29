package com.niceappfactory.buildloginspector.storage

import android.content.Context
import android.os.Environment
import java.io.File
import java.io.InputStream

/**
 * Storage foundation modeled on Md-Meraj-Hasan/Nice-Al-Quran & MOBILE-EXCEL:
 * - Atomic temp-file write + replace (.new -> target) so updates never corrupt files.
 * - App-scoped offline media directory via getExternalFilesDir (no MANAGE_EXTERNAL_STORAGE).
 * - Validated SharedPreferences string-set parser for bookmarks/saved keys.
 */
object AppStorageHelper {
    private const val BOOKMARK_PREFS = "app_bookmarks_prefs"
    private const val BOOKMARK_KEY = "saved_bookmarks"

    /** Returns an app-private offline media directory (fallback to filesDir when external is unavailable). */
    fun offlineMediaDir(context: Context, subDir: String = "media"): File {
        val envType = when (subDir.lowercase()) {
            "music", "audio" -> Environment.DIRECTORY_MUSIC
            "video", "movies" -> Environment.DIRECTORY_MOVIES
            else -> Environment.DIRECTORY_DOWNLOADS
        }
        val base = context.getExternalFilesDir(envType) ?: File(context.filesDir, subDir)
        if (!base.exists()) base.mkdirs()
        return base
    }

    /** Writes bytes atomically via sibling .new file and cleans up on failure. */
    fun writeAtomically(target: File, bytes: ByteArray) {
        target.parentFile?.mkdirs()
        val temp = File(target.parentFile, target.name + ".new")
        if (temp.exists()) temp.delete()
        try {
            temp.outputStream().use { out ->
                out.write(bytes)
                out.flush()
            }
            if (target.exists() && !target.delete()) {
                throw IllegalStateException("Unable to replace existing file: " + target.name)
            }
            if (!temp.renameTo(target)) {
                throw IllegalStateException("Unable to move atomic update into place: " + target.name)
            }
        } catch (err: Exception) {
            if (temp.exists()) temp.delete()
            throw err
        }
    }

    /** Copies an asset stream into app-private filesDir atomically with optional integrity verifier. */
    fun installAssetAtomically(
        assetStream: InputStream,
        target: File,
        verify: (File) -> Boolean = { it.isFile && it.length() > 0L },
    ) {
        target.parentFile?.mkdirs()
        val temp = File(target.parentFile, target.name + ".new")
        if (temp.exists()) temp.delete()
        try {
            assetStream.use { input ->
                temp.outputStream().use { output -> input.copyTo(output) }
            }
            if (!verify(temp)) {
                throw IllegalStateException("Asset validation failed for " + target.name)
            }
            if (target.exists() && !target.delete()) {
                throw IllegalStateException("Unable to replace outdated file: " + target.name)
            }
            if (!temp.renameTo(target)) {
                throw IllegalStateException("Unable to install updated file: " + target.name)
            }
        } catch (err: Exception) {
            if (temp.exists()) temp.delete()
            throw err
        }
    }

    /** Pure-JVM parser enforcing "group:item" positive bounds (mirrors Nice-Al-Quran bookmark validation). */
    fun parseBookmarkEntries(raw: Set<String>): List<String> =
        raw.mapNotNull { entry ->
            val parts = entry.split(":")
            val a = parts.getOrNull(0)?.toIntOrNull()
            val b = parts.getOrNull(1)?.toIntOrNull()
            if (a != null && b != null && a in 1..200 && b > 0) Pair(a, b) else null
        }
            .sortedWith(compareBy<Pair<Int, Int>> { it.first }.thenBy { it.second })
            .map { "${it.first}:${it.second}" }

    fun getBookmarks(context: Context): List<String> {
        val raw = context.getSharedPreferences(BOOKMARK_PREFS, Context.MODE_PRIVATE)
            .getStringSet(BOOKMARK_KEY, emptySet()).orEmpty()
        return parseBookmarkEntries(raw)
    }

    fun toggleBookmark(context: Context, key: String): Boolean {
        val prefs = context.getSharedPreferences(BOOKMARK_PREFS, Context.MODE_PRIVATE)
        val saved = prefs.getStringSet(BOOKMARK_KEY, emptySet()).orEmpty().toMutableSet()
        val added = if (saved.contains(key)) {
            saved.remove(key)
            false
        } else {
            saved.add(key)
            true
        }
        prefs.edit().putStringSet(BOOKMARK_KEY, saved).apply()
        return added
    }
}
