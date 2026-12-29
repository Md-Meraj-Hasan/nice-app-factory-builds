package com.niceappfactory.buildloginspector.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.niceappfactory.buildloginspector.data.entity.BuildRun
import kotlinx.coroutines.flow.Flow

@Dao
interface BuildRunDao {
    @Query("SELECT * FROM build_runs")
    fun observeAll(): Flow<List<BuildRun>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: BuildRun)

    @Delete
    suspend fun delete(item: BuildRun)
}
