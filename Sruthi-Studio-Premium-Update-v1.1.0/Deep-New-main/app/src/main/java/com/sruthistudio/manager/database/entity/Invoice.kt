package com.sruthistudio.manager.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ColumnInfo
import androidx.room.ForeignKey
import androidx.room.Index

@Entity(
    tableName = "invoices",
    foreignKeys = [
        ForeignKey(entity = Customer::class, parentColumns = ["id"], childColumns = ["customer_id"], onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = Event::class, parentColumns = ["id"], childColumns = ["event_id"], onDelete = ForeignKey.SET_NULL)
    ],
    indices = [Index("customer_id"), Index("event_id"), Index("invoice_number"), Index("invoice_date")]
)
data class Invoice(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "invoice_number") val invoiceNumber: String,
    @ColumnInfo(name = "customer_id") val customerId: Long,
    @ColumnInfo(name = "event_id") val eventId: Long?,
    @ColumnInfo(name = "invoice_date") val invoiceDate: Long,
    @ColumnInfo(name = "service_description") val serviceDescription: String,
    @ColumnInfo(name = "quantity") val quantity: Int,
    @ColumnInfo(name = "unit_price") val unitPrice: Long,
    @ColumnInfo(name = "total_amount") val totalAmount: Long,
    @ColumnInfo(name = "advance_paid") val advancePaid: Long = 0,
    @ColumnInfo(name = "previous_receipts") val previousReceipts: Long = 0,
    @ColumnInfo(name = "current_receipt") val currentReceipt: Long = 0,
    @ColumnInfo(name = "refunds_adjustments") val refundsAdjustments: Long = 0,
    @ColumnInfo(name = "remaining_balance") val remainingBalance: Long,
    @ColumnInfo(name = "snapshot_data") val snapshotData: String,
    @ColumnInfo(name = "created_at") val createdAt: Long = System.currentTimeMillis(),
    @ColumnInfo(name = "updated_at") val updatedAt: Long = System.currentTimeMillis(),
    @ColumnInfo(name = "service_type") val serviceType: String = "[]",
    @ColumnInfo(name = "extra_amount") val extraAmount: Long = 0L,
    @ColumnInfo(name = "event_dates_list") val eventDatesList: String? = null,
    @ColumnInfo(name = "is_photo_copied") val isPhotoCopied: Boolean = false,
    @ColumnInfo(name = "is_video_copied") val isVideoCopied: Boolean = false,
    @ColumnInfo(name = "is_stills_copied") val isStillsCopied: Boolean = false,
    @ColumnInfo(name = "copied_location") val copiedLocation: String? = null,
    // ✅ కొత్తది: అసైన్ చేసిన టీమ్ మెంబర్స్ IDలు
    @ColumnInfo(name = "assigned_team_ids") val assignedTeamIds: String? = null
)
