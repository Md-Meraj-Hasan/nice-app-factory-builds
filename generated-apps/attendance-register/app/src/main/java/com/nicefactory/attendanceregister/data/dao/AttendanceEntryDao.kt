package com.nicefactory.attendanceregister.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.nicefactory.attendanceregister.data.entity.AttendanceEntry
import kotlinx.coroutines.flow.Flow

@Dao
interface AttendanceEntryDao {
    @Query("SELECT * FROM attendance_entries")
    fun observeAll(): Flow<List<AttendanceEntry>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: AttendanceEntry)

    @Delete
    suspend fun delete(item: AttendanceEntry)
}
