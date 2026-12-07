package com.sruthistudio.manager.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ColumnInfo

@Entity(tableName = "equipment")
data class Equipment(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    @ColumnInfo(name = "name")
    val name: String,

    @ColumnInfo(name = "category")
    val category: String, // CAMERA, LENS, BATTERY, MEMORY_CARD, FLASH, LIGHT_STAND, TRIPOD, VIDEO_LIGHT, CHARGER, OTHER

    @ColumnInfo(name = "serial_number")
    val serialNumber: String?,

    @ColumnInfo(name = "quantity")
    val quantity: Int,

    @ColumnInfo(name = "available_quantity")
    val availableQuantity: Int,

    @ColumnInfo(name = "checked_out_quantity")
    val checkedOutQuantity: Int = 0,

    @ColumnInfo(name = "damaged_quantity")
    val damagedQuantity: Int = 0,

    @ColumnInfo(name = "missing_quantity")
    val missingQuantity: Int = 0,

    @ColumnInfo(name = "condition")
    val condition: String, // GOOD, FAIR, POOR, DAMAGED

    @ColumnInfo(name = "notes")
    val notes: String?,

    @ColumnInfo(name = "is_serialized")
    val isSerialized: Boolean = false,

    @ColumnInfo(name = "created_at")
    val createdAt: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "updated_at")
    val updatedAt: Long = System.currentTimeMillis()
)
