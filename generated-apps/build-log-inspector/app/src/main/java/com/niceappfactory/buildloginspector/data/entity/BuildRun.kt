package com.niceappfactory.buildloginspector.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "build_runs")
data class BuildRun(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val title: String,
    val referenceUrl: String? = null,
    val rawLogText: String,
    val errorCount: Int,
    val warningCount: Int,
    val createdAtMillis: Long
)
