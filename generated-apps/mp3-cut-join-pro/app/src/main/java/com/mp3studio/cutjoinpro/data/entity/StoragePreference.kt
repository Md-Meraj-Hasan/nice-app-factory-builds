package com.mp3studio.cutjoinpro.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "storage_preferences")
data class StoragePreference(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val outputRelativePath: String,
    val mediaStoreCollection: String,
    val bufferSizeBytes: Int,
    val persistSafPermissions: Boolean,
    val autoRenameDuplicates: Boolean,
    val autoCleanTempCache: Boolean,
    val lastScanTimestamp: Long
)
