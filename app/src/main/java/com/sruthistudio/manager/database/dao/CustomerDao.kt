package com.sruthistudio.manager.database.dao

import androidx.room.*
import com.sruthistudio.manager.database.entity.Customer
import kotlinx.coroutines.flow.Flow

@Dao
interface CustomerDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomer(customer: Customer)
    @Update
    suspend fun updateCustomer(customer: Customer)
    @Delete
    suspend fun deleteCustomer(customer: Customer)
    @Query("SELECT * FROM customers WHERE is_archived = 0 ORDER BY name ASC")
    fun getAllActiveCustomers(): Flow<List<Customer>>
    @Query("SELECT * FROM customers WHERE id = :id")
    fun getCustomerById(id: Long): Customer?
    @Query("SELECT IFNULL(SUM(total_amount + extra_amount), 0) FROM invoices WHERE customer_id = :customerId")
    fun getTotalInvoiceAmountByCustomer(customerId: Long): Flow<Long>
}
