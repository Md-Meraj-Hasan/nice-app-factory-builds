package com.mp3studio.cutjoinpro.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "export_history")
data class ExportHistory(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val outputFileName: String,
    val externalUri: String? = null,
    val mode: String,
    val outputFormat: String? = null,
    val mediaStoreCollection: String? = null,
    val status: String,
    val errorCode: String? = null,
    val errorMessage: String? = null,
    val diagnosticLog: String? = null,
    val sourceInfo: String? = null,
    val retryCount: Int,
    val durationMs: Long? = null,
    val completedAt: Long
)
