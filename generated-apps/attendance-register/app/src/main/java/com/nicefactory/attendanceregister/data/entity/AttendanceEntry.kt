package com.nicefactory.attendanceregister.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "attendance_entries")
data class AttendanceEntry(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val title: String,
    val toolName: String,
    val createdAt: Long
)
