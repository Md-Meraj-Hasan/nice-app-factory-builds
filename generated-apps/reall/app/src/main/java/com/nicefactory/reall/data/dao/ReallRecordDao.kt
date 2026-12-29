package com.nicefactory.reall.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.nicefactory.reall.data.entity.ReallRecord
import kotlinx.coroutines.flow.Flow

@Dao
interface ReallRecordDao {
    @Query("SELECT * FROM reall_records")
    fun observeAll(): Flow<List<ReallRecord>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: ReallRecord)

    @Delete
    suspend fun delete(item: ReallRecord)
}
