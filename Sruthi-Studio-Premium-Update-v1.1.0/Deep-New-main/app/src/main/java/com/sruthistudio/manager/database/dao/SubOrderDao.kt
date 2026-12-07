package com.sruthistudio.manager.database.dao

import androidx.room.*
import com.sruthistudio.manager.database.entity.SubOrder
import kotlinx.coroutines.flow.Flow

@Dao
interface SubOrderDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubOrder(subOrder: SubOrder)
    @Update
    suspend fun updateSubOrder(subOrder: SubOrder)
    @Query("SELECT * FROM sub_orders WHERE event_id = :eventId")
    fun getSubOrdersByEvent(eventId: Long): Flow<List<SubOrder>>
}
