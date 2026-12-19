package com.mp3studio.cutjoinpro.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "audio_projects")
data class AudioProject(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val title: String,
    val contentUri: String,
    val externalPath: String,
    val operationType: String,
    val outputFormat: String,
    val durationMs: Long,
    val fileSizeBytes: Long,
    val bitrateKbps: Int? = null,
    val createdAt: Long
)
