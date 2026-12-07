package com.sruthistudio.manager.database.dao

import androidx.room.*
import com.sruthistudio.manager.database.entity.ChecklistTemplate
import kotlinx.coroutines.flow.Flow

@Dao
interface ChecklistTemplateDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTemplate(template: ChecklistTemplate)
    @Update
    suspend fun updateTemplate(template: ChecklistTemplate)
    @Query("SELECT * FROM checklist_templates WHERE is_default = 1")
    fun getDefaultTemplate(): Flow<ChecklistTemplate?>
}
