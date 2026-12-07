package com.sruthistudio.manager.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ColumnInfo
import androidx.room.ForeignKey
import androidx.room.Index

@Entity(
    tableName = "events",
    foreignKeys = [
        ForeignKey(
            entity = Customer::class,
            parentColumns = ["id"],
            childColumns = ["customer_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("customer_id"), Index("booking_id")]
)
data class Event(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    @ColumnInfo(name = "customer_id")
    val customerId: Long,
    @ColumnInfo(name = "booking_id")
    val bookingId: Long?,
    @ColumnInfo(name = "event_type")
    val eventType: String,
    @ColumnInfo(name = "event_name")
    val eventName: String,
    @ColumnInfo(name = "start_date")
    val startDate: Long,
    @ColumnInfo(name = "end_date")
    val endDate: Long?,
    @ColumnInfo(name = "start_time")
    val startTime: String?,
    @ColumnInfo(name = "end_time")
    val endTime: String?,
    @ColumnInfo(name = "location")
    val location: String?,
    @ColumnInfo(name = "deal_amount")
    val dealAmount: Long,
    @ColumnInfo(name = "customer_confirmed")
    val customerConfirmed: Boolean = false,
    @ColumnInfo(name = "event_details_copied")
    val eventDetailsCopied: Boolean = false,
    @ColumnInfo(name = "event_data_copied")
    val eventDataCopied: Boolean = false,
    @ColumnInfo(name = "memory_card_backup")
    val memoryCardBackup: Boolean = false,
    @ColumnInfo(name = "sub_order_details")
    val subOrderDetails: String?,
    @ColumnInfo(name = "completion_status")
    val completionStatus: String = "PENDING",
    @ColumnInfo(name = "notes")
    val notes: String?,
    @ColumnInfo(name = "created_at")
    val createdAt: Long = System.currentTimeMillis(),
    @ColumnInfo(name = "updated_at")
    val updatedAt: Long = System.currentTimeMillis(),
    
    // ✅ కొత్త ఫీల్డ్: డేటా PC కి కాపీ అయ్యిందా అని చెక్ చేయడానికి
    @ColumnInfo(name = "is_data_copied")
    val isDataCopied: Boolean = false
)
