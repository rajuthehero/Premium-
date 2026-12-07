package com.sruthistudio.manager.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ColumnInfo
import androidx.room.ForeignKey
import androidx.room.Index

@Entity(
    tableName = "payment_reversals",
    foreignKeys = [
        ForeignKey(
            entity = Payment::class,
            parentColumns = ["id"],
            childColumns = ["payment_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("payment_id"), Index("reversal_date"), Index("operation_id")]
)
data class PaymentReversal(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    @ColumnInfo(name = "payment_id")
    val paymentId: Long,

    @ColumnInfo(name = "amount")
    val amount: Long, // in paise

    @ColumnInfo(name = "reversal_date")
    val reversalDate: Long,

    @ColumnInfo(name = "reason")
    val reason: String,

    @ColumnInfo(name = "operation_id")
    val operationId: String, // Stable ID for duplicate protection

    @ColumnInfo(name = "created_at")
    val createdAt: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "updated_at")
    val updatedAt: Long = System.currentTimeMillis()
)
