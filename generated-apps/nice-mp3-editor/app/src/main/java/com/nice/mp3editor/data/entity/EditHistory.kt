package com.nice.mp3editor.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "edit_history")
data class EditHistory(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val projectId: Long,
    val actionName: String,
    val startMs: Long,
    val endMs: Long,
    val parametersJson: String? = null,
    val createdAtMs: Long
)
