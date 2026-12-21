package com.niceapp.expensemanagerpro.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.niceapp.expensemanagerpro.data.entity.TransactionEntity
import com.niceapp.expensemanagerpro.data.entity.CategoryEntity
import com.niceapp.expensemanagerpro.data.entity.BudgetEntity
import com.niceapp.expensemanagerpro.data.entity.AppPreferenceEntity
import com.niceapp.expensemanagerpro.data.dao.TransactionEntityDao
import com.niceapp.expensemanagerpro.data.dao.CategoryEntityDao
import com.niceapp.expensemanagerpro.data.dao.BudgetEntityDao
import com.niceapp.expensemanagerpro.data.dao.AppPreferenceEntityDao

@Database(
    entities = [TransactionEntity::class, CategoryEntity::class, BudgetEntity::class, AppPreferenceEntity::class],
    version = 1,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun transactionEntityDao(): TransactionEntityDao
    abstract fun categoryEntityDao(): CategoryEntityDao
    abstract fun budgetEntityDao(): BudgetEntityDao
    abstract fun appPreferenceEntityDao(): AppPreferenceEntityDao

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
