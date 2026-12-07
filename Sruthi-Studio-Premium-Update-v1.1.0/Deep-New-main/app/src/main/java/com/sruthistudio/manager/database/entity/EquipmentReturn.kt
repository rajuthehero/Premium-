package com.sruthistudio.manager.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ColumnInfo
import androidx.room.ForeignKey
import androidx.room.Index

@Entity(
    tableName = "equipment_returns",
    foreignKeys = [
        ForeignKey(
            entity = EquipmentCheckout::class,
            parentColumns = ["id"],
            childColumns = ["checkout_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("checkout_id"), Index("return_date")]
)
data class EquipmentReturn(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    @ColumnInfo(name = "checkout_id")
    val checkoutId: Long,

    @ColumnInfo(name = "return_date")
    val returnDate: Long,

    @ColumnInfo(name = "returned_quantity")
    val returnedQuantity: Int,

    @ColumnInfo(name = "damaged_quantity")
    val damagedQuantity: Int = 0,

    @ColumnInfo(name = "missing_quantity")
    val missingQuantity: Int = 0,

    @ColumnInfo(name = "condition_after")
    val conditionAfter: String, // GOOD, FAIR, POOR, DAMAGED

    @ColumnInfo(name = "notes")
    val notes: String?,

    @ColumnInfo(name = "created_at")
    val createdAt: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "updated_at")
    val updatedAt: Long = System.currentTimeMillis()
)
