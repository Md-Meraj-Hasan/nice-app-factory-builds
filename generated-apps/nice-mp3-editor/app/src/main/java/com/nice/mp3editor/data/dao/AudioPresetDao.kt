package com.nice.mp3editor.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.nice.mp3editor.data.entity.AudioPreset
import kotlinx.coroutines.flow.Flow

@Dao
interface AudioPresetDao {
    @Query("SELECT * FROM audio_presets")
    fun observeAll(): Flow<List<AudioPreset>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: AudioPreset)

    @Delete
    suspend fun delete(item: AudioPreset)
}
