package com.nicefactory.iskaguiandeditorme.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "iska_gui_and_editor_me_records")
data class IskaGuiAndRecord(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val title: String,
    val toolName: String,
    val createdAt: Long
)
