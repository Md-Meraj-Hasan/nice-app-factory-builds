package com.niceappfactory.buildloginspector.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "analyze_the_attached_scree_records")
data class AnalyzeTheAttachedRecord(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val title: String,
    val toolName: String,
    val createdAt: Long
)
