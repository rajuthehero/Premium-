package com.sruthistudio.manager.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.sruthistudio.manager.database.dao.*
import com.sruthistudio.manager.database.entity.*

@Database(
    entities = [
        Customer::class, Booking::class, Event::class, SubOrder::class,
        ProviderPayment::class, Equipment::class, EquipmentCheckout::class,
        EquipmentReturn::class, Expense::class, Invoice::class, Receipt::class,
        ChecklistTemplate::class, ChecklistItem::class, Payment::class,
        PaymentReversal::class, AppSetting::class, TeamAssignment::class,
        TeamMember::class // ✅ కొత్తది
    ],
    version = 7, // ✅ వెర్షన్ 5 → 6
    exportSchema = false
)
abstract class SruthiStudioDatabase : RoomDatabase() {
    abstract fun customerDao(): CustomerDao
    abstract fun bookingDao(): BookingDao
    abstract fun eventDao(): EventDao
    abstract fun subOrderDao(): SubOrderDao
    abstract fun providerPaymentDao(): ProviderPaymentDao
    abstract fun equipmentDao(): EquipmentDao
    abstract fun equipmentCheckoutDao(): EquipmentCheckoutDao
    abstract fun equipmentReturnDao(): EquipmentReturnDao
    abstract fun expenseDao(): ExpenseDao
    abstract fun invoiceDao(): InvoiceDao
    abstract fun receiptDao(): ReceiptDao
    abstract fun checklistTemplateDao(): ChecklistTemplateDao
    abstract fun checklistItemDao(): ChecklistItemDao
    abstract fun paymentDao(): PaymentDao
    abstract fun paymentReversalDao(): PaymentReversalDao
    abstract fun appSettingDao(): AppSettingDao
    abstract fun teamAssignmentDao(): TeamAssignmentDao
    abstract fun teamMemberDao(): TeamMemberDao // ✅ కొత్తది

    companion object {
        @Volatile private var INSTANCE: SruthiStudioDatabase? = null
        fun getInstance(context: Context): SruthiStudioDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    SruthiStudioDatabase::class.java,
                    "sruthi_studio.db"
                ).fallbackToDestructiveMigration().build()
                INSTANCE = instance
                instance
            }
        }
    }
}
