package com.sruthistudio.manager.repository

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.sruthistudio.manager.database.SruthiStudioDatabase
import com.sruthistudio.manager.util.DateUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.UUID

open class Repository(private val db: SruthiStudioDatabase) {

    companion object {
        @Volatile private var INSTANCE: Repository? = null
        fun getInstance(db: SruthiStudioDatabase): Repository {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Repository(db).also { INSTANCE = it }
            }
        }
    }

    // DAO accessors
    val customerDao = db.customerDao()
    val bookingDao = db.bookingDao()
    val eventDao = db.eventDao()
    val subOrderDao = db.subOrderDao()
    val providerPaymentDao = db.providerPaymentDao()
    val equipmentDao = db.equipmentDao()
    val equipmentCheckoutDao = db.equipmentCheckoutDao()
    val equipmentReturnDao = db.equipmentReturnDao()
    val expenseDao = db.expenseDao()
    val invoiceDao = db.invoiceDao()
    val receiptDao = db.receiptDao()
    val checklistTemplateDao = db.checklistTemplateDao()
    val checklistItemDao = db.checklistItemDao()
    val paymentDao = db.paymentDao()
    val paymentReversalDao = db.paymentReversalDao()
    val appSettingDao = db.appSettingDao()
    val teamAssignmentDao = db.teamAssignmentDao()
    val teamMemberDao = db.teamMemberDao()
    
    // Generate unique operation ID
    fun generateOperationId(): String = UUID.randomUUID().toString()

    // Format INR currency from paise
    fun formatCurrency(paise: Long): String {
        val rupees = paise / 100
        val paiseRemainder = paise % 100
        return "₹${formatNumber(rupees)}.${String.format("%02d", paiseRemainder)}"
    }

    private fun formatNumber(number: Long): String {
        return String.format(Locale.getDefault(), "%,d", number)
    }

    // Parse INR string to paise
    fun parseCurrency(input: String): Long {
        val cleaned = input.replace("₹", "").replace(",", "").trim()
        val parts = cleaned.split(".")
        val rupees = parts[0].toLongOrNull() ?: 0L
        val paise = if (parts.size > 1) {
            val p = parts[1].padEnd(2, '0').take(2)
            p.toLongOrNull() ?: 0L
        } else 0L
        return rupees * 100 + paise
    }

    // Date formatting (using DateUtils)
    fun formatDate(millis: Long): String = DateUtils.formatDate(millis)
    fun formatTime(millis: Long): String = DateUtils.formatTime(millis)
    fun formatDateTime(millis: Long): String = DateUtils.formatDateTime(millis)

    // Phone normalization
    fun normalizePhone(phone: String): String {
        var cleaned = phone.replace("\\s|-|\\(|\\)".toRegex(), "")
        if (cleaned.startsWith("+91")) {
            cleaned = cleaned.substring(3)
        } else if (cleaned.startsWith("91") && cleaned.length == 12) {
            cleaned = cleaned.substring(2)
        } else if (cleaned.startsWith("0") && cleaned.length == 11) {
            cleaned = cleaned.substring(1)
        }
        if (cleaned.length == 10) {
            return "+91 $cleaned"
        }
        return phone
    }

    // Default checklist items
    fun getDefaultChecklistItems(): List<String> = listOf(
        "Customer confirmed",
        "Event details copied",
        "Camera checked",
        "Batteries charged",
        "Memory cards ready",
        "Lenses checked",
        "Lighting checked",
        "Team assigned",
        "Advance verified",
        "Equipment ready",
        "Sub-order confirmed"
    )

    // Calculate customer balance
    suspend fun calculateCustomerBalance(customerId: Long): Long = withContext(Dispatchers.IO) {
        val totalDeal = invoiceDao.getTotalInvoiceAmountByCustomer(customerId).first() ?: 0L
        val totalPaid = paymentDao.getTotalPaymentsByCustomer(customerId).first() ?: 0L
        totalDeal - totalPaid
    }

    // Dashboard metrics
    suspend fun getDashboardMetrics(): DashboardMetrics = withContext(Dispatchers.IO) {
        DashboardMetrics(
            todayBookings = 0,
            upcomingEvents = 0,
            availableTeams = 2,
            totalCashReceived = 0L,
            pendingCustomerPayments = 0L,
            monthlyIncome = 0L,
            monthlyExpenses = 0L,
            outstandingBalances = 0L,
            equipmentCurrentlyOut = 0,
            upcomingReminders = 0,
            incompleteImportantTasks = 0
        )
    }
}

data class DashboardMetrics(
    val todayBookings: Int,
    val upcomingEvents: Int,
    val availableTeams: Int,
    val totalCashReceived: Long,
    val pendingCustomerPayments: Long,
    val monthlyIncome: Long,
    val monthlyExpenses: Long,
    val outstandingBalances: Long,
    val equipmentCurrentlyOut: Int,
    val upcomingReminders: Int,
    val incompleteImportantTasks: Int
)

@Composable
fun rememberRepository(): Repository {
    val context = LocalContext.current
    val db = SruthiStudioDatabase.getInstance(context)
    return remember { Repository.getInstance(db) }
}
