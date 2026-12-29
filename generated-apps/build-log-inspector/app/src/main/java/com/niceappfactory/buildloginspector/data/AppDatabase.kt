package com.niceappfactory.buildloginspector.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.niceappfactory.buildloginspector.data.entity.BuildRun
import com.niceappfactory.buildloginspector.data.entity.LogDiagnostic
import com.niceappfactory.buildloginspector.data.dao.BuildRunDao
import com.niceappfactory.buildloginspector.data.dao.LogDiagnosticDao

@Database(
    entities = [BuildRun::class, LogDiagnostic::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun buildRunDao(): BuildRunDao
    abstract fun logDiagnosticDao(): LogDiagnosticDao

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
