package com.niceapp.expensemanagerpro.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val type: String,
    val amount: Double,
    val description: String,
    val categoryName: String,
    val paymentMethod: String,
    val timestampMillis: Long,
    val dateText: String,
    val notes: String? = null,
    val createdAt: Long
)
