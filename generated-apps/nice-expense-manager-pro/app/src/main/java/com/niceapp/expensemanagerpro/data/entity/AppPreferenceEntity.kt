package com.niceapp.expensemanagerpro.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "app_preferences")
data class AppPreferenceEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val prefKey: String,
    val prefValue: String,
    val updatedAt: Long
)
