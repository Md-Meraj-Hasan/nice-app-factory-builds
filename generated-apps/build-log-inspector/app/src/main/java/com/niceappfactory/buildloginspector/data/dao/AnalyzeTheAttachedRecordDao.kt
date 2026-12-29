package com.niceappfactory.buildloginspector.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.niceappfactory.buildloginspector.data.entity.AnalyzeTheAttachedRecord
import kotlinx.coroutines.flow.Flow

@Dao
interface AnalyzeTheAttachedRecordDao {
    @Query("SELECT * FROM analyze_the_attached_scree_records")
    fun observeAll(): Flow<List<AnalyzeTheAttachedRecord>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: AnalyzeTheAttachedRecord)

    @Delete
    suspend fun delete(item: AnalyzeTheAttachedRecord)
}
