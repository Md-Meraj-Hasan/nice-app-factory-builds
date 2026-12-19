package com.mp3studio.cutjoinpro.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.mp3studio.cutjoinpro.data.entity.AudioProject
import com.mp3studio.cutjoinpro.data.entity.JoinQueueItem
import com.mp3studio.cutjoinpro.data.entity.ExportHistory
import com.mp3studio.cutjoinpro.data.dao.AudioProjectDao
import com.mp3studio.cutjoinpro.data.dao.JoinQueueItemDao
import com.mp3studio.cutjoinpro.data.dao.ExportHistoryDao

@Database(
    entities = [AudioProject::class, JoinQueueItem::class, ExportHistory::class],
    version = 1,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun audioProjectDao(): AudioProjectDao
    abstract fun joinQueueItemDao(): JoinQueueItemDao
    abstract fun exportHistoryDao(): ExportHistoryDao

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
