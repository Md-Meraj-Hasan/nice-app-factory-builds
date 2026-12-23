package com.nice.mp3editor.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.nice.mp3editor.data.entity.AudioProject
import com.nice.mp3editor.data.entity.AudioTrack
import com.nice.mp3editor.data.entity.EditHistory
import com.nice.mp3editor.data.entity.AudioPreset
import com.nice.mp3editor.data.entity.StorageFolder
import com.nice.mp3editor.data.dao.AudioProjectDao
import com.nice.mp3editor.data.dao.AudioTrackDao
import com.nice.mp3editor.data.dao.EditHistoryDao
import com.nice.mp3editor.data.dao.AudioPresetDao
import com.nice.mp3editor.data.dao.StorageFolderDao

@Database(
    entities = [AudioProject::class, AudioTrack::class, EditHistory::class, AudioPreset::class, StorageFolder::class],
    version = 1,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun audioProjectDao(): AudioProjectDao
    abstract fun audioTrackDao(): AudioTrackDao
    abstract fun editHistoryDao(): EditHistoryDao
    abstract fun audioPresetDao(): AudioPresetDao
    abstract fun storageFolderDao(): StorageFolderDao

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
