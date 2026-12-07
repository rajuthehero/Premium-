package com.sruthistudio.manager.database.dao

import androidx.room.*
import com.sruthistudio.manager.database.entity.ProviderPayment
import kotlinx.coroutines.flow.Flow

@Dao
interface ProviderPaymentDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProviderPayment(payment: ProviderPayment)
    @Update
    suspend fun updateProviderPayment(payment: ProviderPayment)
    @Query("SELECT * FROM provider_payments WHERE sub_order_id = :subOrderId")
    fun getPaymentsBySubOrder(subOrderId: Long): Flow<List<ProviderPayment>>
}
