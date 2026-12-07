package com.sruthistudio.manager.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ColumnInfo
import androidx.room.ForeignKey
import androidx.room.Index

@Entity(
    tableName = "equipment_checkouts",
    foreignKeys = [
        ForeignKey(
            entity = Equipment::class,
            parentColumns = ["id"],
            childColumns = ["equipment_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = Event::class,
            parentColumns = ["id"],
            childColumns = ["event_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("equipment_id"), Index("event_id"), Index("checkout_date")]
)
data class EquipmentCheckout(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    @ColumnInfo(name = "equipment_id")
    val equipmentId: Long,

    @ColumnInfo(name = "event_id")
    val eventId: Long,

    @ColumnInfo(name = "team_id")
    val teamId: Int, // 1 or 2

    @ColumnInfo(name = "quantity")
    val quantity: Int,

    @ColumnInfo(name = "checkout_date")
    val checkoutDate: Long,

    @ColumnInfo(name = "expected_return_date")
    val expectedReturnDate: Long?,

    @ColumnInfo(name = "condition_before")
    val conditionBefore: String, // GOOD, FAIR, POOR, DAMAGED

    @ColumnInfo(name = "notes")
    val notes: String?,

    @ColumnInfo(name = "created_at")
    val createdAt: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "updated_at")
    val updatedAt: Long = System.currentTimeMillis()
)
