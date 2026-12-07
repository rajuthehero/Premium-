package com.sruthistudio.manager.util

import android.content.Context
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.google.api.client.googleapis.extensions.android.gms.auth.GoogleAccountCredential
import com.google.api.client.http.ByteArrayContent
import com.google.api.client.http.javanet.NetHttpTransport
import com.google.api.client.json.gson.GsonFactory
import com.google.api.services.drive.Drive
import com.google.api.services.drive.DriveScopes
import com.google.api.services.drive.model.File as DriveFile
import com.sruthistudio.manager.database.SruthiStudioDatabase
import com.sruthistudio.manager.database.entity.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream

object BackupUtils {

    private const val DRIVE_FILE_NAME = "sruthi_backup.json"

    // ✅ లోకల్ బ్యాకప్ (ఫోన్ స్టోరేజ్ కి)
    suspend fun exportData(db: SruthiStudioDatabase): String = withContext(Dispatchers.IO) {
        val root = JSONObject()
        root.put("version", 1)
        root.put("timestamp", System.currentTimeMillis())

        // Customers
        val customersArr = JSONArray()
        db.customerDao().getAllActiveCustomers().first().forEach { c ->
            customersArr.put(JSONObject().apply {
                put("id", c.id); put("name", c.name); put("mobileNumber", c.mobileNumber)
                put("whatsappNumber", c.whatsappNumber ?: JSONObject.NULL); put("address", c.address ?: JSONObject.NULL)
                put("notes", c.notes ?: JSONObject.NULL); put("isArchived", c.isArchived)
                put("createdAt", c.createdAt); put("updatedAt", c.updatedAt)
            })
        }
        root.put("customers", customersArr)

        // Invoices
        val invoicesArr = JSONArray()
        db.invoiceDao().getAllInvoices().first().forEach { i ->
            invoicesArr.put(JSONObject().apply {
                put("id", i.id); put("invoiceNumber", i.invoiceNumber)
                put("customerId", i.customerId); put("eventId", i.eventId ?: JSONObject.NULL)
                put("invoiceDate", i.invoiceDate); put("serviceDescription", i.serviceDescription)
                put("quantity", i.quantity); put("unitPrice", i.unitPrice)
                put("totalAmount", i.totalAmount); put("advancePaid", i.advancePaid)
                put("previousReceipts", i.previousReceipts); put("currentReceipt", i.currentReceipt)
                put("refundsAdjustments", i.refundsAdjustments); put("remainingBalance", i.remainingBalance)
                put("snapshotData", i.snapshotData); put("createdAt", i.createdAt)
                put("updatedAt", i.updatedAt); put("serviceType", i.serviceType)
                put("extraAmount", i.extraAmount)
                put("eventDatesList", i.eventDatesList ?: JSONObject.NULL)
                put("isPhotoCopied", i.isPhotoCopied); put("isVideoCopied", i.isVideoCopied)
                put("isStillsCopied", i.isStillsCopied); put("copiedLocation", i.copiedLocation ?: JSONObject.NULL)
                put("assignedTeamIds", i.assignedTeamIds ?: JSONObject.NULL)
            })
        }
        root.put("invoices", invoicesArr)

        // Payments
        val paymentsArr = JSONArray()
        db.paymentDao().getAllPayments().first().forEach { p ->
            paymentsArr.put(JSONObject().apply {
                put("id", p.id); put("customerId", p.customerId)
                put("eventId", p.eventId ?: JSONObject.NULL); put("invoiceId", p.invoiceId ?: JSONObject.NULL)
                put("amount", p.amount); put("paymentDate", p.paymentDate)
                put("paymentMethod", p.paymentMethod); put("reference", p.reference ?: JSONObject.NULL)
                put("notes", p.notes ?: JSONObject.NULL); put("operationId", p.operationId)
                put("createdAt", p.createdAt); put("updatedAt", p.updatedAt)
            })
        }
        root.put("payments", paymentsArr)

        // Equipment
        val equipArr = JSONArray()
        db.equipmentDao().getAllEquipment().first().forEach { e ->
            equipArr.put(JSONObject().apply {
                put("id", e.id); put("name", e.name); put("category", e.category)
                put("quantity", e.quantity); put("availableQuantity", e.availableQuantity)
                put("checkedOutQuantity", e.checkedOutQuantity); put("damagedQuantity", e.damagedQuantity)
                put("missingQuantity", e.missingQuantity); put("isSerialized", e.isSerialized)
                put("serialNumber", e.serialNumber ?: JSONObject.NULL)
                put("condition", e.condition); put("notes", e.notes ?: JSONObject.NULL)
            })
        }
        root.put("equipment", equipArr)

        // Team Members
        val teamArr = JSONArray()
        db.teamMemberDao().getAllMembers().first().forEach { t ->
            teamArr.put(JSONObject().apply {
                put("id", t.id); put("name", t.name); put("role", t.role)
                put("phone", t.phone); put("isActive", t.isActive); put("createdAt", t.createdAt)
            })
        }
        root.put("teamMembers", teamArr)

        // Expenses
        val expenseArr = JSONArray()
        db.expenseDao().getAllExpenses().first().forEach { e ->
            expenseArr.put(JSONObject().apply {
                put("id", e.id); put("category", e.category); put("amount", e.amount)
                put("description", e.description); put("expenseDate", e.expenseDate)
                put("paymentMethod", e.paymentMethod); put("reference", e.reference ?: JSONObject.NULL)
                put("notes", e.notes ?: JSONObject.NULL); put("createdAt", e.createdAt); put("updatedAt", e.updatedAt)
            })
        }
        root.put("expenses", expenseArr)

        // Checklist Items
        val checkArr = JSONArray()
        db.checklistItemDao().getAllItems().first().forEach { c ->
            checkArr.put(JSONObject().apply {
                put("id", c.id); put("itemName", c.itemName)
                put("isCompleted", c.isCompleted); put("createdAt", c.createdAt)
            })
        }
        root.put("checklistItems", checkArr)

        root.toString(2)
    }

    // ✅ లోకల్ రీస్టోర్ (ఫైల్ నుండి)
    suspend fun importData(db: SruthiStudioDatabase, jsonString: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val root = JSONObject(jsonString)
            db.clearAllTables()

            // Customers
            root.optJSONArray("customers")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    db.customerDao().insertCustomer(Customer(
                        id = o.getLong("id"), name = o.getString("name"),
                        mobileNumber = o.getString("mobileNumber"),
                        whatsappNumber = if (o.isNull("whatsappNumber")) null else o.getString("whatsappNumber"),
                        address = if (o.isNull("address")) null else o.getString("address"),
                        notes = if (o.isNull("notes")) null else o.getString("notes"),
                        isArchived = o.optBoolean("isArchived", false),
                        createdAt = o.optLong("createdAt", System.currentTimeMillis()),
                        updatedAt = o.optLong("updatedAt", System.currentTimeMillis())
                    ))
                }
            }

            // Invoices
            root.optJSONArray("invoices")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    db.invoiceDao().insertInvoice(Invoice(
                        id = o.getLong("id"), invoiceNumber = o.getString("invoiceNumber"),
                        customerId = o.getLong("customerId"),
                        eventId = if (o.isNull("eventId")) null else o.getLong("eventId"),
                        invoiceDate = o.getLong("invoiceDate"),
                        serviceDescription = o.getString("serviceDescription"),
                        quantity = o.getInt("quantity"), unitPrice = o.getLong("unitPrice"),
                        totalAmount = o.getLong("totalAmount"), advancePaid = o.optLong("advancePaid", 0),
                        previousReceipts = o.optLong("previousReceipts", 0),
                        currentReceipt = o.optLong("currentReceipt", 0),
                        refundsAdjustments = o.optLong("refundsAdjustments", 0),
                        remainingBalance = o.getLong("remainingBalance"),
                        snapshotData = o.optString("snapshotData", ""),
                        createdAt = o.optLong("createdAt", System.currentTimeMillis()),
                        updatedAt = o.optLong("updatedAt", System.currentTimeMillis()),
                        serviceType = o.optString("serviceType", "[]"),
                        extraAmount = o.optLong("extraAmount", 0),
                        eventDatesList = if (o.isNull("eventDatesList")) null else o.getString("eventDatesList"),
                        isPhotoCopied = o.optBoolean("isPhotoCopied", false),
                        isVideoCopied = o.optBoolean("isVideoCopied", false),
                        isStillsCopied = o.optBoolean("isStillsCopied", false),
                        copiedLocation = if (o.isNull("copiedLocation")) null else o.getString("copiedLocation"),
                        assignedTeamIds = if (o.isNull("assignedTeamIds")) null else o.getString("assignedTeamIds")
                    ))
                }
            }

            // Payments
            root.optJSONArray("payments")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    db.paymentDao().insertPayment(Payment(
                        id = o.getLong("id"), customerId = o.getLong("customerId"),
                        eventId = if (o.isNull("eventId")) null else o.getLong("eventId"),
                        invoiceId = if (o.isNull("invoiceId")) null else o.getLong("invoiceId"),
                        amount = o.getLong("amount"), paymentDate = o.getLong("paymentDate"),
                        paymentMethod = o.getString("paymentMethod"),
                        reference = if (o.isNull("reference")) null else o.getString("reference"),
                        notes = if (o.isNull("notes")) null else o.getString("notes"),
                        operationId = o.getString("operationId"),
                        createdAt = o.optLong("createdAt", System.currentTimeMillis()),
                        updatedAt = o.optLong("updatedAt", System.currentTimeMillis())
                    ))
                }
            }

            // Equipment
            root.optJSONArray("equipment")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    db.equipmentDao().insertEquipment(Equipment(
                        id = o.getLong("id"), name = o.getString("name"),
                        category = o.getString("category"), quantity = o.getInt("quantity"),
                        availableQuantity = o.getInt("availableQuantity"),
                        checkedOutQuantity = o.optInt("checkedOutQuantity", 0),
                        damagedQuantity = o.optInt("damagedQuantity", 0),
                        missingQuantity = o.optInt("missingQuantity", 0),
                        isSerialized = o.optBoolean("isSerialized", false),
                        serialNumber = if (o.isNull("serialNumber")) null else o.getString("serialNumber"),
                        condition = o.optString("condition", "GOOD"),
                        notes = if (o.isNull("notes")) null else o.getString("notes")
                    ))
                }
            }

            // Team Members
            root.optJSONArray("teamMembers")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    db.teamMemberDao().insertMember(TeamMember(
                        id = o.getLong("id"), name = o.getString("name"),
                        role = o.getString("role"), phone = o.getString("phone"),
                        isActive = o.optBoolean("isActive", true),
                        createdAt = o.optLong("createdAt", System.currentTimeMillis())
                    ))
                }
            }

            // Expenses
            root.optJSONArray("expenses")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    db.expenseDao().insertExpense(Expense(
                        id = o.getLong("id"), category = o.getString("category"),
                        amount = o.getLong("amount"),
                        description = o.optString("description", ""),
                        expenseDate = o.getLong("expenseDate"),
                        paymentMethod = o.optString("paymentMethod", "CASH"),
                        reference = if (o.isNull("reference")) null else o.getString("reference"),
                        notes = if (o.isNull("notes")) null else o.getString("notes"),
                        createdAt = o.optLong("createdAt", System.currentTimeMillis()),
                        updatedAt = o.optLong("updatedAt", System.currentTimeMillis())
                    ))
                }
            }

            // Checklist Items
            root.optJSONArray("checklistItems")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    db.checklistItemDao().insertItem(ChecklistItem(
                        id = o.getLong("id"), itemName = o.getString("itemName"),
                        isCompleted = o.optBoolean("isCompleted", false),
                        createdAt = o.optLong("createdAt", System.currentTimeMillis())
                    ))
                }
            }

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ✅ Google Drive కి బ్యాకప్ అప్‌లోడ్ (ఉంటే అప్‌డేట్, లేకపోతే క్రియేట్)
    suspend fun uploadBackupToDrive(context: Context, account: GoogleSignInAccount, jsonData: String): Boolean = withContext(Dispatchers.IO) {
        try {
            val credential = GoogleAccountCredential.usingOAuth2(context, listOf(DriveScopes.DRIVE_FILE))
            credential.selectedAccount = account.account
            val driveService = Drive.Builder(NetHttpTransport(), GsonFactory.getDefaultInstance(), credential)
                .setApplicationName("Sruthi Studio").build()

            val existing = driveService.files().list()
                .setQ("name = '$DRIVE_FILE_NAME' and trashed = false")
                .setSpaces("drive").execute().files

            val content = ByteArrayContent("application/json", jsonData.toByteArray())
            if (existing.isNotEmpty()) {
                // ఉన్న ఫైల్ ని అప్‌డేట్ చేయడం
                driveService.files().update(existing[0].id, null, content).execute()
            } else {
                // కొత్త ఫైల్ క్రియేట్ చేయడం
                val meta = DriveFile().apply { name = DRIVE_FILE_NAME; mimeType = "application/json" }
                driveService.files().create(meta, content).execute()
            }
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    // ✅ Google Drive నుండి బ్యాకప్ డౌన్‌లోడ్
    suspend fun downloadBackupFromDrive(context: Context, account: GoogleSignInAccount): String? = withContext(Dispatchers.IO) {
        try {
            val credential = GoogleAccountCredential.usingOAuth2(context, listOf(DriveScopes.DRIVE_FILE))
            credential.selectedAccount = account.account
            val driveService = Drive.Builder(NetHttpTransport(), GsonFactory.getDefaultInstance(), credential)
                .setApplicationName("Sruthi Studio").build()

            val files = driveService.files().list()
                .setQ("name = '$DRIVE_FILE_NAME' and trashed = false")
                .setSpaces("drive").execute().files
            if (files.isEmpty()) return@withContext null

            val output = ByteArrayOutputStream()
            driveService.files().get(files[0].id).executeMediaAndDownloadTo(output)
            output.toString("UTF-8")
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}
