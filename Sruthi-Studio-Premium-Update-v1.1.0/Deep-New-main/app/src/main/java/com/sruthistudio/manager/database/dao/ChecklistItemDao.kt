package com.sruthistudio.manager.database.dao

import androidx.room.*
import com.sruthistudio.manager.database.entity.ChecklistItem
import kotlinx.coroutines.flow.Flow

@Dao
interface ChecklistItemDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItem(item: ChecklistItem)

    @Update
    suspend fun updateItem(item: ChecklistItem)

    @Query("SELECT * FROM checklist_items ORDER BY created_at ASC")
    fun getAllItems(): Flow<List<ChecklistItem>>
}
