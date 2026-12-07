package com.sruthistudio.manager.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ColumnInfo
import androidx.room.ForeignKey
import androidx.room.Index

@Entity(
    tableName = "payments",
    foreignKeys = [
        ForeignKey(
            entity = Customer::class,
            parentColumns = ["id"],
            childColumns = ["customer_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = Event::class,
            parentColumns = ["id"],
            childColumns = ["event_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = Invoice::class,
            parentColumns = ["id"],
            childColumns = ["invoice_id"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [Index("customer_id"), Index("event_id"), Index("invoice_id"), Index("payment_date"), Index("operation_id")]
)
data class Payment(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    @ColumnInfo(name = "customer_id")
    val customerId: Long,

    @ColumnInfo(name = "event_id")
    val eventId: Long?,

    @ColumnInfo(name = "invoice_id")
    val invoiceId: Long?,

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

    @ColumnInfo(name = "operation_id")
    val operationId: String, // Stable ID for duplicate protection

    @ColumnInfo(name = "created_at")
    val createdAt: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "updated_at")
    val updatedAt: Long = System.currentTimeMillis()
)
