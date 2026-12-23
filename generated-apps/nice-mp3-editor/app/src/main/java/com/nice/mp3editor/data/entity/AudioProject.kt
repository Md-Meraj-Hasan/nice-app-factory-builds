package com.nice.mp3editor.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "audio_projects")
data class AudioProject(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val title: String,
    val sourceUri: String,
    val workspaceUri: String? = null,
    val durationMs: Long,
    val startMs: Long,
    val endMs: Long,
    val exportFormat: String,
    val bitrateKbps: Int,
    val sampleRateHz: Int,
    val lastModifiedMs: Long
)
