package com.sruthistudio.manager.database.dao

import androidx.room.*
import com.sruthistudio.manager.database.entity.Payment
import kotlinx.coroutines.flow.Flow

@Dao
interface PaymentDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPayment(payment: Payment)

    @Update
    suspend fun updatePayment(payment: Payment)

    // ✅ అన్ని పేమెంట్స్ తెచ్చే ఫంక్షన్
    @Query("SELECT * FROM payments ORDER BY payment_date DESC")
    fun getAllPayments(): Flow<List<Payment>>

    @Query("SELECT * FROM payments WHERE customer_id = :customerId ORDER BY payment_date DESC")
    fun getPaymentsByCustomer(customerId: Long): Flow<List<Payment>>

    @Query("SELECT SUM(amount) FROM payments WHERE customer_id = :customerId")
    fun getTotalPaymentsByCustomer(customerId: Long): Flow<Long?>

    @Query("SELECT * FROM payments WHERE id = :id")
    fun getPaymentById(id: Long): Payment?
}
