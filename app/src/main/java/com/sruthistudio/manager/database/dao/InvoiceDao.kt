package com.sruthistudio.manager.database.dao

import androidx.room.*
import com.sruthistudio.manager.database.entity.Invoice
import kotlinx.coroutines.flow.Flow

@Dao
interface InvoiceDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInvoice(invoice: Invoice)
    @Update
    suspend fun updateInvoice(invoice: Invoice)
    @Delete
    suspend fun deleteInvoice(invoice: Invoice)
    @Query("SELECT * FROM invoices ORDER BY invoice_date DESC")
    fun getAllInvoices(): Flow<List<Invoice>>
    @Query("SELECT * FROM invoices WHERE customer_id = :customerId ORDER BY invoice_date DESC")
    fun getInvoicesByCustomer(customerId: Long): Flow<List<Invoice>>
    @Query("SELECT IFNULL(SUM(total_amount + extra_amount), 0) FROM invoices WHERE customer_id = :customerId")
    fun getTotalInvoiceAmountByCustomer(customerId: Long): Flow<Long>
    @Query("SELECT * FROM invoices WHERE id = :id")
    fun getInvoiceById(id: Long): Invoice?
}
