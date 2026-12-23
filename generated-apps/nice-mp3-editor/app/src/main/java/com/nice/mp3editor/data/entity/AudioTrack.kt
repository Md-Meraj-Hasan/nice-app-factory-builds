package com.nice.mp3editor.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "audio_tracks")
data class AudioTrack(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val projectId: Long,
    val trackName: String,
    val mediaUri: String,
    val mimeType: String? = null,
    val sizeBytes: Long,
    val durationMs: Long,
    val volumePercent: Int,
    val panValue: Int,
    val isMuted: Boolean,
    val isSolo: Boolean,
    val positionMs: Long
)
