package com.nice.mp3editor.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "storage_folders")
data class StorageFolder(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val roleKey: String,
    val treeUri: String,
    val displayLabel: String,
    val isPersistable: Boolean,
    val updatedAtMs: Long
)
