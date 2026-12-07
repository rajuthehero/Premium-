package com.sruthistudio.manager.database.dao

import androidx.room.*
import com.sruthistudio.manager.database.entity.EquipmentReturn
import kotlinx.coroutines.flow.Flow

@Dao
interface EquipmentReturnDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEquipmentReturn(ret: EquipmentReturn)
    @Update
    suspend fun updateEquipmentReturn(ret: EquipmentReturn)
    @Query("SELECT * FROM equipment_returns WHERE checkout_id = :checkoutId")
    fun getReturnsByCheckout(checkoutId: Long): Flow<List<EquipmentReturn>>
}
