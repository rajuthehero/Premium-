package com.sruthistudio.manager.database.dao

import androidx.room.*
import com.sruthistudio.manager.database.entity.EquipmentCheckout
import kotlinx.coroutines.flow.Flow

@Dao
interface EquipmentCheckoutDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEquipmentCheckout(checkout: EquipmentCheckout)
    @Update
    suspend fun updateEquipmentCheckout(checkout: EquipmentCheckout)
    @Query("SELECT * FROM equipment_checkouts WHERE event_id = :eventId")
    fun getCheckoutsByEvent(eventId: Long): Flow<List<EquipmentCheckout>>
}
