package com.mp3studio.cutjoinpro.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.mp3studio.cutjoinpro.data.entity.StoragePreference
import kotlinx.coroutines.flow.Flow

@Dao
interface StoragePreferenceDao {
    @Query("SELECT * FROM storage_preferences")
    fun observeAll(): Flow<List<StoragePreference>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: StoragePreference)

    @Delete
    suspend fun delete(item: StoragePreference)
}
