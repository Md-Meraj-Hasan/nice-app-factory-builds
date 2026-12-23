package com.nice.mp3editor.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "audio_presets")
data class AudioPreset(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val name: String,
    val category: String,
    val eqJson: String? = null,
    val fadeInMs: Long,
    val fadeOutMs: Long,
    val gainPercent: Int
)
