package com.mp3studio.cutjoinpro.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.mp3studio.cutjoinpro.data.entity.LocalAudioSource
import kotlinx.coroutines.flow.Flow

@Dao
interface LocalAudioSourceDao {
    @Query("SELECT * FROM local_audio_sources")
    fun observeAll(): Flow<List<LocalAudioSource>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: LocalAudioSource)

    @Delete
    suspend fun delete(item: LocalAudioSource)
}
