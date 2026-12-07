package com.sruthistudio.manager.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ColumnInfo
import androidx.room.ForeignKey
import androidx.room.Index

@Entity(
    tableName = "bookings",
    foreignKeys = [
        ForeignKey(
            entity = Customer::class,
            parentColumns = ["id"],
            childColumns = ["customer_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("customer_id"), Index("event_id"), Index("team_id")]
)
data class Booking(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    @ColumnInfo(name = "customer_id")
    val customerId: Long,

    @ColumnInfo(name = "event_id")
    val eventId: Long?,

    @ColumnInfo(name = "team_id")
    val teamId: Int, // 1 or 2

    @ColumnInfo(name = "start_date")
    val startDate: Long,

    @ColumnInfo(name = "end_date")
    val endDate: Long?,

    @ColumnInfo(name = "start_time")
    val startTime: String?,

    @ColumnInfo(name = "end_time")
    val endTime: String?,

    @ColumnInfo(name = "is_all_day")
    val isAllDay: Boolean = false,

    @ColumnInfo(name = "status")
    val status: String, // CONFIRMED, PENDING, CANCELLED, COMPLETED

    @ColumnInfo(name = "deal_amount")
    val dealAmount: Long, // in paise

    @ColumnInfo(name = "advance_amount")
    val advanceAmount: Long = 0, // in paise

    @ColumnInfo(name = "notes")
    val notes: String?,

    @ColumnInfo(name = "created_at")
    val createdAt: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "updated_at")
    val updatedAt: Long = System.currentTimeMillis()
)
