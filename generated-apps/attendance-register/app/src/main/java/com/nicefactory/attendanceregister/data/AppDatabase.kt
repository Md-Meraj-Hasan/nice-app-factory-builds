package com.nicefactory.attendanceregister.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.nicefactory.attendanceregister.data.entity.AttendanceEntry
import com.nicefactory.attendanceregister.data.dao.AttendanceEntryDao

@Database(
    entities = [AttendanceEntry::class],
    version = 1,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun attendanceEntryDao(): AttendanceEntryDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "nice_app_factory.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
