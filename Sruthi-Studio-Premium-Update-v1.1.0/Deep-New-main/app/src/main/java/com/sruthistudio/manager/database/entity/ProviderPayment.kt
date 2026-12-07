package com.sruthistudio.manager.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ColumnInfo
import androidx.room.ForeignKey
import androidx.room.Index

@Entity(
    tableName = "provider_payments",
    foreignKeys = [
        ForeignKey(
            entity = SubOrder::class,
            parentColumns = ["id"],
            childColumns = ["sub_order_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("sub_order_id"), Index("payment_date")]
)
data class ProviderPayment(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    @ColumnInfo(name = "sub_order_id")
    val subOrderId: Long,

    @ColumnInfo(name = "amount")
    val amount: Long, // in paise

    @ColumnInfo(name = "payment_date")
    val paymentDate: Long,

    @ColumnInfo(name = "payment_method")
    val paymentMethod: String, // CASH, UPI, BANK_TRANSFER

    @ColumnInfo(name = "reference")
    val reference: String?,

    @ColumnInfo(name = "notes")
    val notes: String?,

    @ColumnInfo(name = "created_at")
    val createdAt: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "updated_at")
    val updatedAt: Long = System.currentTimeMillis()
)
