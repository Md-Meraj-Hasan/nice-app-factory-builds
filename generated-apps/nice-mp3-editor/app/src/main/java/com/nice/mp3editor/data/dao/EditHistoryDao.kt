package com.nice.mp3editor.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.nice.mp3editor.data.entity.EditHistory
import kotlinx.coroutines.flow.Flow

@Dao
interface EditHistoryDao {
    @Query("SELECT * FROM edit_history")
    fun observeAll(): Flow<List<EditHistory>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: EditHistory)

    @Delete
    suspend fun delete(item: EditHistory)
}
