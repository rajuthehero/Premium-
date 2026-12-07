package com.sruthistudio.manager.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ColumnInfo

@Entity(tableName = "expenses")
data class Expense(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    @ColumnInfo(name = "category")
    val category: String, // STAFF, TRAVEL, EQUIPMENT, MAINTENANCE, OTHER

    @ColumnInfo(name = "amount")
    val amount: Long, // in paise

    @ColumnInfo(name = "description")
    val description: String,

    @ColumnInfo(name = "expense_date")
    val expenseDate: Long,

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
