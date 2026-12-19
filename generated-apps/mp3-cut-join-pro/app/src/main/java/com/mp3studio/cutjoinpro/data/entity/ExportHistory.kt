package com.mp3studio.cutjoinpro.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "export_history")
data class ExportHistory(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val outputFileName: String,
    val externalUri: String,
    val mode: String,
    val status: String,
    val completedAt: String
)
