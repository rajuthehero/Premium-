package com.sruthistudio.manager.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ColumnInfo
import androidx.room.ForeignKey
import androidx.room.Index

@Entity(
    tableName = "receipts",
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
            onDelete = ForeignKey.SET_NULL
        ),
        ForeignKey(
            entity = Invoice::class,
            parentColumns = ["id"],
            childColumns = ["invoice_id"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [Index("customer_id"), Index("event_id"), Index("invoice_id"), Index("receipt_number"), Index("receipt_date")]
)
data class Receipt(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    @ColumnInfo(name = "receipt_number")
    val receiptNumber: String,

    @ColumnInfo(name = "customer_id")
    val customerId: Long,

    @ColumnInfo(name = "event_id")
    val eventId: Long?,

    @ColumnInfo(name = "invoice_id")
    val invoiceId: Long?,

    @ColumnInfo(name = "receipt_date")
    val receiptDate: Long,

    @ColumnInfo(name = "amount")
    val amount: Long, // in paise

    @ColumnInfo(name = "payment_method")
    val paymentMethod: String, // CASH, UPI, BANK_TRANSFER

    @ColumnInfo(name = "reference")
    val reference: String?,

    @ColumnInfo(name = "notes")
    val notes: String?,

    @ColumnInfo(name = "snapshot_data")
    val snapshotData: String, // JSON snapshot of customer and event data at time of receipt

    @ColumnInfo(name = "created_at")
    val createdAt: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "updated_at")
    val updatedAt: Long = System.currentTimeMillis()
)
