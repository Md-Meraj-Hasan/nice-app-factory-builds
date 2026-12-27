package com.nicefactory.mp3editorstudio.media

import android.content.ContentUris
import android.content.Context
import android.net.Uri
import android.os.Build
import android.provider.MediaStore

data class DeviceAudioFile(
    val id: Long,
    val uri: Uri,
    val displayName: String,
    val sizeBytes: Long,
    val durationMs: Long,
    val mimeType: String,
    val folderLabel: String
)

object MediaStoreAudioScanner {

    fun scanAudioFiles(context: Context, maxItems: Int = 250): List<DeviceAudioFile> {
        val results = mutableListOf<DeviceAudioFile>()
        val collection = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            MediaStore.Audio.Media.getContentUri(MediaStore.VOLUME_EXTERNAL)
        } else {
            MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
        }

        val projection = mutableListOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.DISPLAY_NAME,
            MediaStore.Audio.Media.SIZE,
            MediaStore.Audio.Media.DURATION,
            MediaStore.Audio.Media.MIME_TYPE
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            projection.add(MediaStore.Audio.Media.RELATIVE_PATH)
        }

        val selection = "${MediaStore.Audio.Media.IS_MUSIC} != 0 OR ${MediaStore.Audio.Media.MIME_TYPE} LIKE ?"
        val selectionArgs = arrayOf("audio/%")
        val sortOrder = "${MediaStore.Audio.Media.DATE_MODIFIED} DESC"

        return try {
            context.contentResolver.query(
                collection,
                projection.toTypedArray(),
                selection,
                selectionArgs,
                sortOrder
            )?.use { cursor ->
                val idIdx = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
                val nameIdx = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DISPLAY_NAME)
                val sizeIdx = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.SIZE)
                val durIdx = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)
                val mimeIdx = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.MIME_TYPE)
                val relIdx = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    cursor.getColumnIndex(MediaStore.Audio.Media.RELATIVE_PATH)
                } else {
                    -1
                }

                while (cursor.moveToNext() && results.size < maxItems) {
                    val id = cursor.getLong(idIdx)
                    val name = cursor.getString(nameIdx) ?: "Audio_$id"
                    val size = cursor.getLong(sizeIdx)
                    val duration = cursor.getLong(durIdx)
                    val mime = cursor.getString(mimeIdx) ?: "audio/mpeg"
                    val folder = if (relIdx >= 0 && !cursor.isNull(relIdx)) {
                        cursor.getString(relIdx) ?: "Storage"
                    } else {
                        "Device Storage"
                    }
                    val contentUri = ContentUris.withAppendedId(collection, id)
                    results.add(
                        DeviceAudioFile(
                            id = id,
                            uri = contentUri,
                            displayName = name,
                            sizeBytes = size,
                            durationMs = duration,
                            mimeType = mime,
                            folderLabel = folder
                        )
                    )
                }
            }
            results
        } catch (_: SecurityException) {
            emptyList()
        } catch (_: Exception) {
            emptyList()
        }
    }
}
