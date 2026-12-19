package com.mp3studio.cutjoinpro.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.mp3studio.cutjoinpro.data.entity.ExportHistory
import kotlinx.coroutines.flow.Flow

@Dao
interface ExportHistoryDao {
    @Query("SELECT * FROM export_history")
    fun observeAll(): Flow<List<ExportHistory>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: ExportHistory)

    @Delete
    suspend fun delete(item: ExportHistory)
}
