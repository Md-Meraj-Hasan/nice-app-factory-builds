package com.niceappfactory.buildloginspector.storage

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import java.io.IOException

data class SelectedFileInfo(
    val uri: Uri,
    val displayName: String,
    val sizeBytes: Long,
    val mimeType: String
)

object SafStorageManager {

    private const val COPY_BUFFER_BYTES = 64 * 1024

    fun persistReadPermission(context: Context, uri: Uri) {
        try {
            context.contentResolver.takePersistableUriPermission(
                uri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
        } catch (_: SecurityException) {
            // Provider may only grant temporary access for this session
        }
    }

    fun persistReadWritePermission(context: Context, uri: Uri) {
        try {
            val flags = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
            context.contentResolver.takePersistableUriPermission(uri, flags)
        } catch (_: SecurityException) {
            persistReadPermission(context, uri)
        }
    }

    fun readFileInfo(context: Context, uri: Uri): SelectedFileInfo {
        val resolver = context.contentResolver
        var displayName = uri.lastPathSegment ?: "selected_file"
        var sizeBytes = 0L

        resolver.query(
            uri,
            arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE),
            null,
            null,
            null
        )?.use { cursor ->
            if (cursor.moveToFirst()) {
                val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
                if (nameIdx >= 0 && !cursor.isNull(nameIdx)) {
                    displayName = cursor.getString(nameIdx)
                }
                if (sizeIdx >= 0 && !cursor.isNull(sizeIdx)) {
                    sizeBytes = cursor.getLong(sizeIdx)
                }
            }
        }

        val mime = resolver.getType(uri) ?: "application/octet-stream"
        return SelectedFileInfo(uri, displayName, sizeBytes, mime)
    }

    fun copyUriSafely(context: Context, sourceUri: Uri, targetUri: Uri): Result<Long> {
        return try {
            val resolver = context.contentResolver
            var totalBytes = 0L
            resolver.openInputStream(sourceUri)?.use { input ->
                resolver.openOutputStream(targetUri)?.use { output ->
                    val buffer = ByteArray(COPY_BUFFER_BYTES)
                    while (true) {
                        val read = input.read(buffer)
                        if (read <= 0) break
                        output.write(buffer, 0, read)
                        totalBytes += read
                    }
                    output.flush()
                } ?: return Result.failure(IOException("Unable to open output destination."))
            } ?: return Result.failure(IOException("Unable to read selected source file."))
            Result.success(totalBytes)
        } catch (err: Exception) {
            Result.failure(err)
        }
    }

    fun formatFileSize(bytes: Long): String {
        if (bytes <= 0L) return "Unknown size"
        val kb = bytes / 1024.0
        val mb = kb / 1024.0
        return when {
            mb >= 1.0 -> String.format("%.2f MB", mb)
            kb >= 1.0 -> String.format("%.1f KB", kb)
            else -> "$bytes B"
        }
    }
}
