package com.niceappfactory.buildloginspector.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.niceappfactory.buildloginspector.data.entity.LogDiagnostic
import kotlinx.coroutines.flow.Flow

@Dao
interface LogDiagnosticDao {
    @Query("SELECT * FROM log_diagnostics")
    fun observeAll(): Flow<List<LogDiagnostic>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: LogDiagnostic)

    @Delete
    suspend fun delete(item: LogDiagnostic)
}
