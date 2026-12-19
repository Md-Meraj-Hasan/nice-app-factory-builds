package com.mp3studio.cutjoinpro.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.mp3studio.cutjoinpro.data.entity.JoinQueueItem
import kotlinx.coroutines.flow.Flow

@Dao
interface JoinQueueItemDao {
    @Query("SELECT * FROM join_queue_items")
    fun observeAll(): Flow<List<JoinQueueItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: JoinQueueItem)

    @Delete
    suspend fun delete(item: JoinQueueItem)
}
