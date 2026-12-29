package com.nicefactory.reall.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "reall_records")
data class ReallRecord(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val title: String,
    val toolName: String,
    val createdAt: Long
)
