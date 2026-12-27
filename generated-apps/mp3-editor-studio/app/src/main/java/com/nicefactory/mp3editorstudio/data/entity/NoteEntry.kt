package com.nicefactory.mp3editorstudio.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "notes")
data class NoteEntry(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val title: String,
    val toolName: String,
    val createdAt: Long
)
