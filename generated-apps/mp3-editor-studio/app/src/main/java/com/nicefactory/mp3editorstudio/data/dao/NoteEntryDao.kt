package com.nicefactory.mp3editorstudio.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.nicefactory.mp3editorstudio.data.entity.NoteEntry
import kotlinx.coroutines.flow.Flow

@Dao
interface NoteEntryDao {
    @Query("SELECT * FROM notes")
    fun observeAll(): Flow<List<NoteEntry>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: NoteEntry)

    @Delete
    suspend fun delete(item: NoteEntry)
}
