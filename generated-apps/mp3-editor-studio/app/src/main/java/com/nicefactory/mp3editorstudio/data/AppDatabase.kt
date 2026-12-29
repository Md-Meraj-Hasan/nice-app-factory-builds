package com.nicefactory.mp3editorstudio.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.nicefactory.mp3editorstudio.data.entity.AudioJobRecord
import com.nicefactory.mp3editorstudio.data.dao.AudioJobRecordDao

@Database(
    entities = [AudioJobRecord::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun audioJobRecordDao(): AudioJobRecordDao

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
