package com.sruthistudio.manager.database.dao

import androidx.room.*
import com.sruthistudio.manager.database.entity.Receipt
import kotlinx.coroutines.flow.Flow

@Dao
interface ReceiptDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReceipt(receipt: Receipt)
    @Update
    suspend fun updateReceipt(receipt: Receipt)
    @Query("SELECT IFNULL(SUM(amount), 0) FROM receipts WHERE customer_id = :customerId")
    fun getTotalReceiptsByCustomer(customerId: Long): Flow<Long>
}
