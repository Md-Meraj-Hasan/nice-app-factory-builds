package com.nicefactory.mp3editorstudio.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.nicefactory.mp3editorstudio.data.entity.AudioJobRecord
import kotlinx.coroutines.flow.Flow

@Dao
interface AudioJobRecordDao {
    @Query("SELECT * FROM audio_jobs")
    fun observeAll(): Flow<List<AudioJobRecord>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: AudioJobRecord)

    @Delete
    suspend fun delete(item: AudioJobRecord)
}
