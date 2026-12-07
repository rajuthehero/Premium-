package com.sruthistudio.manager.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ColumnInfo
import androidx.room.ForeignKey
import androidx.room.Index

@Entity(
    tableName = "sub_orders",
    foreignKeys = [
        ForeignKey(
            entity = Event::class,
            parentColumns = ["id"],
            childColumns = ["event_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("event_id"), Index("provider_name")]
)
data class SubOrder(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    @ColumnInfo(name = "event_id")
    val eventId: Long,

    @ColumnInfo(name = "provider_name")
    val providerName: String,

    @ColumnInfo(name = "provider_phone")
    val providerPhone: String,

    @ColumnInfo(name = "assigned_work")
    val assignedWork: String,

    @ColumnInfo(name = "agreed_amount")
    val agreedAmount: Long, // in paise

    @ColumnInfo(name = "advance_paid")
    val advancePaid: Long = 0, // in paise

    @ColumnInfo(name = "partial_payments")
    val partialPayments: String?, // JSON array of payments

    @ColumnInfo(name = "remaining_payable")
    val remainingPayable: Long, // in paise

    @ColumnInfo(name = "payment_history")
    val paymentHistory: String?, // JSON array of payment records

    @ColumnInfo(name = "completion_status")
    val completionStatus: String = "PENDING", // PENDING, IN_PROGRESS, COMPLETED

    @ColumnInfo(name = "created_at")
    val createdAt: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "updated_at")
    val updatedAt: Long = System.currentTimeMillis()
)
