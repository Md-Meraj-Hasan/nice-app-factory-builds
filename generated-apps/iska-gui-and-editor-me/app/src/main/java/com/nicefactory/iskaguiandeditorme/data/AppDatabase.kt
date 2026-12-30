package com.nicefactory.iskaguiandeditorme.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.nicefactory.iskaguiandeditorme.data.entity.IskaGuiAndRecord
import com.nicefactory.iskaguiandeditorme.data.dao.IskaGuiAndRecordDao

@Database(
    entities = [IskaGuiAndRecord::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun iskaGuiAndRecordDao(): IskaGuiAndRecordDao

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
