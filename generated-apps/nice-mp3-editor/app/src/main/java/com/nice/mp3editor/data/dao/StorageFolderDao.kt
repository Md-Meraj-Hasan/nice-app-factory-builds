package com.nice.mp3editor.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.nice.mp3editor.data.entity.StorageFolder
import kotlinx.coroutines.flow.Flow

@Dao
interface StorageFolderDao {
    @Query("SELECT * FROM storage_folders")
    fun observeAll(): Flow<List<StorageFolder>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: StorageFolder)

    @Delete
    suspend fun delete(item: StorageFolder)
}
