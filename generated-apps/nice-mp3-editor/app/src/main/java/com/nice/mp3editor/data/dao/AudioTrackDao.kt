package com.nice.mp3editor.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.nice.mp3editor.data.entity.AudioTrack
import kotlinx.coroutines.flow.Flow

@Dao
interface AudioTrackDao {
    @Query("SELECT * FROM audio_tracks")
    fun observeAll(): Flow<List<AudioTrack>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: AudioTrack)

    @Delete
    suspend fun delete(item: AudioTrack)
}
