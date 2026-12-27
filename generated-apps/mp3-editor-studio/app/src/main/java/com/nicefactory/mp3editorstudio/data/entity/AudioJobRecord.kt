package com.nicefactory.mp3editorstudio.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "audio_jobs")
data class AudioJobRecord(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val title: String,
    val sourceUri: String,
    val format: String,
    val sizeBytes: Long,
    val startMs: Long,
    val endMs: Long,
    val operation: String,
    val createdAt: Long
)
