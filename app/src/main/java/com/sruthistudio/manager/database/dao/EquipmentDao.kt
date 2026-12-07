package com.sruthistudio.manager.database.dao

import androidx.room.*
import com.sruthistudio.manager.database.entity.Equipment
import kotlinx.coroutines.flow.Flow

@Dao
interface EquipmentDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEquipment(equipment: Equipment)

    @Update
    suspend fun updateEquipment(equipment: Equipment)

    @Query("SELECT * FROM equipment WHERE category = :category ORDER BY name ASC")
    fun getEquipmentByCategory(category: String): Flow<List<Equipment>>

    @Query("SELECT * FROM equipment")
    fun getAllEquipment(): Flow<List<Equipment>>

    @Query("SELECT * FROM equipment WHERE id = :id")
    fun getEquipmentById(id: Long): Equipment?

    @Query("SELECT * FROM equipment WHERE available_quantity < 1")
    fun getLowStockEquipment(): Flow<List<Equipment>>
}
