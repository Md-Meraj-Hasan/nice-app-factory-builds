package com.mp3studio.cutjoinpro.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "local_audio_sources")
data class LocalAudioSource(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val uriString: String,
    val displayName: String,
    val folderName: String,
    val durationMs: Long,
    val fileSizeBytes: Long,
    val bitrateKbps: Int? = null,
    val sampleRateHz: Int? = null,
    val mimeType: String,
    val dateModified: Long,
    val hasPersistableRead: Boolean,
    val sourceType: String? = null,
    val isAccessible: Boolean
)
