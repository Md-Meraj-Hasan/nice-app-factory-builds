package com.mp3studio.cutjoinpro.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "join_queue_items")
data class JoinQueueItem(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val projectId: String? = null,
    val sourceUri: String,
    val displayName: String,
    val durationMs: String,
    val fileSizeBytes: String,
    val sortOrder: String
)
