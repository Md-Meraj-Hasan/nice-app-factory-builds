package com.mp3studio.cutjoinpro.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.mp3studio.cutjoinpro.data.entity.AudioProject
import kotlinx.coroutines.flow.Flow

@Dao
interface AudioProjectDao {
    @Query("SELECT * FROM audio_projects")
    fun observeAll(): Flow<List<AudioProject>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: AudioProject)

    @Delete
    suspend fun delete(item: AudioProject)
}
