package com.niceapp.expensemanagerpro.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.niceapp.expensemanagerpro.data.entity.TransactionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TransactionEntityDao {
    @Query("SELECT * FROM transactions")
    fun observeAll(): Flow<List<TransactionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: TransactionEntity)

    @Delete
    suspend fun delete(item: TransactionEntity)
}
