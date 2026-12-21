package com.niceapp.expensemanagerpro.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "budgets")
data class BudgetEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val monthKey: String,
    val categoryName: String,
    val limitAmount: Double,
    val alert80Sent: Boolean,
    val alert100Sent: Boolean,
    val updatedAt: Long
)
