package com.niceappfactory.buildloginspector.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "log_diagnostics")
data class LogDiagnostic(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val runId: Long,
    val lineNumber: Int,
    val severity: String,
    val category: String,
    val message: String
)
