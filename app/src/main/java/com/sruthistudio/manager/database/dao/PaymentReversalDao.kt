package com.sruthistudio.manager.database.dao

import androidx.room.*
import com.sruthistudio.manager.database.entity.PaymentReversal
import kotlinx.coroutines.flow.Flow

@Dao
interface PaymentReversalDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReversal(reversal: PaymentReversal)
    @Update
    suspend fun updateReversal(reversal: PaymentReversal)
    @Query("SELECT SUM(amount) FROM payment_reversals")
    fun getTotalReversedAmount(): Flow<Long?>
}
