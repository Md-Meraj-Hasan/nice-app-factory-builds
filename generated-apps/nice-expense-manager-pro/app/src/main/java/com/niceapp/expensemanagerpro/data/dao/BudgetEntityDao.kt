package com.niceapp.expensemanagerpro.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.niceapp.expensemanagerpro.data.entity.BudgetEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BudgetEntityDao {
    @Query("SELECT * FROM budgets")
    fun observeAll(): Flow<List<BudgetEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: BudgetEntity)

    @Delete
    suspend fun delete(item: BudgetEntity)
}
