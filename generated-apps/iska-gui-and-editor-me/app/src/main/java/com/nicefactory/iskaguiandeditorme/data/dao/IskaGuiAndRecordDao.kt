package com.nicefactory.iskaguiandeditorme.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.nicefactory.iskaguiandeditorme.data.entity.IskaGuiAndRecord
import kotlinx.coroutines.flow.Flow

@Dao
interface IskaGuiAndRecordDao {
    @Query("SELECT * FROM iska_gui_and_editor_me_records")
    fun observeAll(): Flow<List<IskaGuiAndRecord>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: IskaGuiAndRecord)

    @Delete
    suspend fun delete(item: IskaGuiAndRecord)
}
