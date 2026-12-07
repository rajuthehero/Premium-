package com.sruthistudio.manager.database.dao

import androidx.room.*
import com.sruthistudio.manager.database.entity.AppSetting
import kotlinx.coroutines.flow.Flow

@Dao
interface AppSettingDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSetting(setting: AppSetting)
    @Update
    suspend fun updateSetting(setting: AppSetting)
    @Query("SELECT * FROM app_settings WHERE `key` = :key")
    fun getSetting(key: String): AppSetting?
    @Query("SELECT * FROM app_settings")
    fun getAllSettings(): Flow<List<AppSetting>>
}
