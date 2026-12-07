package com.sruthistudio.manager.ui.screen.invoice

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.drawToBitmap
import com.sruthistudio.manager.database.entity.Customer
import com.sruthistudio.manager.database.entity.Invoice
import com.sruthistudio.manager.repository.Repository
import com.sruthistudio.manager.repository.rememberRepository
import com.sruthistudio.manager.util.InvoiceShareHelper
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.util.Calendar

data class ServiceItem(val name: String, var price: Long)

// ✅ తేదీలను పార్స్ చేయడానికి మరియు స్టార్ట్ ఆఫ్ డే తీసుకోవడానికి హెల్పర్స్
fun parseDateList(json: String?): List<Long> {
    if (json == null) return emptyList()
    return try {
        val array = JSONArray(json)
        val list = mutableListOf<Long>()
        for (i in 0 until array.length()) list.add(array.getLong(i))
        list
    } catch (e: Exception) { emptyList() }
}

fun getStartOfDay(timeInMillis: Long): Long {
    val cal = Calendar.getInstance()
    cal.timeInMillis = timeInMillis
    cal.set(Calendar.HOUR_OF_DAY, 0); cal.set(Calendar.MINUTE, 0); cal.set(Calendar.SECOND, 0); cal.set(Calendar.MILLISECOND, 0)
    return cal.timeInMillis
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InvoiceScreen(repository: Repository = rememberRepository()) {
    var showAddDialog by remember { mutableStateOf(false) }
    var invoiceToEdit by remember { mutableStateOf<Invoice?>(null) }
    var invoiceToDelete by remember { mutableStateOf<Invoice?>(null) } // ✅ కొత్తది
    val customers by repository.customerDao.getAllActiveCustomers().collectAsState(initial = emptyList())
    val invoices by repository.invoiceDao.getAllInvoices().collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = { TopAppBar(title = { Text("Invoices", fontWeight = FontWeight.Bold) }) },
        floatingActionButton = {
            FloatingActionButton(onClick = { invoiceToEdit = null; showAddDialog = true }, containerColor = Color(0xFFD4AF37)) {
                Icon(Icons.Default.Add, "Add", tint = Color.Black)
            }
        }
    ) { paddingValues ->
        LazyColumn(modifier = Modifier.fillMaxSize().padding(paddingValues).padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            items(invoices) { invoice ->
                val customer = customers.find { it.id == invoice.customerId }
                val paid by repository.paymentDao.getTotalPaymentsByCustomer(invoice.customerId).collectAsState(initial = 0L)
                val liveBalance = invoice.totalAmount + invoice.extraAmount - invoice.advancePaid - (paid ?: 0L)
                InvoiceCard(
                    customer = customer, 
                    invoice = invoice, 
                    balance = liveBalance, 
                    repository = repository, 
                    onEdit = { invoiceToEdit = invoice; showAddDialog = true },
                    onDelete = { invoiceToDelete = invoice } // ✅ Delete ట్రిగ్గర్
                )
            }
        }
    }
    
    if (showAddDialog) {
        AddInvoiceDialog(customers, invoiceToEdit, repository) { showAddDialog = false }
    }

    // ✅ Delete Confirm Dialog
    if (invoiceToDelete != null) {
        AlertDialog(
            onDismissRequest = { invoiceToDelete = null },
            title = { Text("Delete Invoice?") },
            text = { Text("Are you sure you want to delete this invoice? This action cannot be undone.") },
            confirmButton = {
                TextButton(onClick = {
                    scope.launch {
                        repository.invoiceDao.deleteInvoice(invoiceToDelete!!)
                        invoiceToDelete = null
                    }
                }) { Text("Delete", color = Color.Red, fontWeight = FontWeight.Bold) }
            },
            dismissButton = { TextButton(onClick = { invoiceToDelete = null }) { Text("Cancel") } }
        )
    }
}

@Composable
fun InvoiceCard(
    customer: Customer?, 
    invoice: Invoice, 
    balance: Long, 
    repository: Repository, 
    onEdit: () -> Unit,
    onDelete: () -> Unit // ✅ కొత్త పరామితి
) {
    val context = LocalContext.current
    val view = LocalView.current
    val services = remember(invoice.serviceType) { parseServices(invoice.serviceType) }
    val eventDates = remember(invoice.eventDatesList) { parseDateList(invoice.eventDatesList) }

    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), elevation = CardDefaults.cardElevation(8.dp)) {
        Column(modifier = Modifier.background(Brush.verticalGradient(listOf(Color(0xFF1A1A1A), Color(0xFF0A0A0A))))) {
            Row(modifier = Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("Sruthi Photo Studio", color = Color(0xFFD4AF37), fontWeight = FontWeight.Bold, fontSize = 20.sp)
                    Text("Guntakal | 9542666448", color = Color.White, fontSize = 10.sp)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onEdit) { Icon(Icons.Default.Edit, "Edit", tint = Color(0xFFD4AF37)) }
                    IconButton(onClick = onDelete) { Icon(Icons.Default.Delete, "Delete", tint = Color.Red) } // ✅ Delete ఐకాన్
                    Text("INVOICE", color = Color(0xFFD4AF37), fontWeight = FontWeight.Bold, fontSize = 24.sp)
                }
            }
            HorizontalDivider(color = Color(0xFFD4AF37))
            Row(modifier = Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text("BILL TO", color = Color(0xFFD4AF37), fontSize = 10.sp)
                    Text(customer?.name ?: "Unknown", color = Color.White, fontWeight = FontWeight.Bold)
                    Text(customer?.mobileNumber ?: "", color = Color.White, fontSize = 12.sp)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("INV NO: ${invoice.invoiceNumber}", color = Color.White, fontSize = 12.sp)
                    Text("DATE: ${repository.formatDate(invoice.invoiceDate)}", color = Color.White, fontSize = 12.sp)
                    if (eventDates.isNotEmpty()) {
                        val dateStr = eventDates.joinToString(", ") { repository.formatDate(it) }
                        Text("EVENT DATES: $dateStr", color = Color(0xFFF44336), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
            Row(modifier = Modifier.fillMaxWidth().background(Color(0xFFD4AF37)).padding(8.dp)) {
                Text("SERVICE", color = Color.Black, modifier = Modifier.weight(2f), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                Text("PRICE", color = Color.Black, modifier = Modifier.weight(1f), fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
            services.forEach { service ->
                Row(modifier = Modifier.fillMaxWidth().padding(8.dp)) {
                    Text(service.name, color = Color.White, modifier = Modifier.weight(2f), fontSize = 12.sp)
                    Text(repository.formatCurrency(service.price), color = Color.White, modifier = Modifier.weight(1f), fontSize = 12.sp)
                }
            }
            HorizontalDivider(color = Color(0xFFD4AF37))
            Column(modifier = Modifier.fillMaxWidth().padding(16.dp), horizontalAlignment = Alignment.End) {
                Text("Subtotal: ${repository.formatCurrency(invoice.totalAmount)}", color = Color.White, fontSize = 12.sp)
                if (invoice.extraAmount > 0) Text("Extra: ${repository.formatCurrency(invoice.extraAmount)}", color = Color.White, fontSize = 12.sp)
                Text("Advance: ${repository.formatCurrency(invoice.advancePaid)}", color = Color.White, fontSize = 12.sp)
                Text("Balance Due: ${repository.formatCurrency(balance)}", color = Color(0xFFD4AF37), fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
            Button(
                onClick = { try { InvoiceShareHelper.shareInvoiceImage(context, view.drawToBitmap(), invoice.invoiceNumber) } catch (e: Exception) { } },
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD4AF37))
            ) {
                Icon(Icons.Default.Share, "Share", tint = Color.Black)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Share Invoice", color = Color.Black, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddInvoiceDialog(customers: List<Customer>, invoiceToEdit: Invoice?, repository: Repository, onDismiss: () -> Unit) {
    var selectedCustomer by remember { mutableStateOf<Customer?>(null) }
    var description by remember { mutableStateOf(invoiceToEdit?.serviceDescription ?: "") }
    var advanceStr by remember { mutableStateOf((invoiceToEdit?.advancePaid?.div(100) ?: 0).toString()) }
    var extraStr by remember { mutableStateOf((invoiceToEdit?.extraAmount?.div(100) ?: 0).toString()) }
    var expanded by remember { mutableStateOf(false) }
    var showError by remember { mutableStateOf(false) }
    var serviceItems by remember { mutableStateOf(parseServices(invoiceToEdit?.serviceType ?: "[]")) }
    var newServiceName by remember { mutableStateOf("") }
    var newServicePrice by remember { mutableStateOf("") }

    // ✅ మల్టిపుల్ డేట్స్
    var selectedDates by remember { mutableStateOf<List<Long>>(emptyList()) }
    var showDatePicker by remember { mutableStateOf(false) }
    
    val scope = rememberCoroutineScope()

    LaunchedEffect(customers, invoiceToEdit) {
        if (invoiceToEdit != null) {
            selectedCustomer = customers.find { it.id == invoiceToEdit.customerId }
            selectedDates = parseDateList(invoiceToEdit.eventDatesList)
        }
    }

    if (showDatePicker) {
        val state = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    val picked = state.selectedDateMillis
                    if (picked != null) {
                        val startOfDay = getStartOfDay(picked)
                        if (!selectedDates.contains(startOfDay)) {
                            selectedDates = (selectedDates + startOfDay).sorted()
                        }
                    }
                    showDatePicker = false
                }) { Text("Add Date", color = Color(0xFFD4AF37)) }
            },
            dismissButton = { TextButton(onClick = { showDatePicker = false }) { Text("Cancel") } }
        ) { DatePicker(state = state) }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (invoiceToEdit == null) "Generate Invoice" else "Edit Invoice") },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick = { expanded = true }, modifier = Modifier.fillMaxWidth()) { Text(selectedCustomer?.name ?: "Select Customer *") }
                    DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                        customers.forEach { c -> DropdownMenuItem(text = { Text(c.name) }, onClick = { selectedCustomer = c; expanded = false }) }
                    }
                }
                OutlinedTextField(value = description, onValueChange = { description = it; showError = false }, label = { Text("Description *") }, isError = showError && description.isBlank())

                // ✅ Event Dates Picker (Multi-Date)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Button(onClick = { showDatePicker = true }, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD4AF37))) {
                        Icon(Icons.Default.DateRange, null, tint = Color.Black)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Add Event Date", color = Color.Black)
                    }
                }
                if (selectedDates.isNotEmpty()) {
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        selectedDates.forEach { date ->
                            InputChip(
                                selected = false,
                                onClick = { selectedDates = selectedDates - date },
                                label = { Text(repository.formatDate(date), fontSize = 10.sp, color = Color.Red) },
                                trailingIcon = { Icon(Icons.Default.Close, "Remove", modifier = Modifier.size(16.dp), tint = Color.Red) }
                            )
                        }
                    }
                } else {
                    Text("No dates selected", color = Color.Gray, fontSize = 12.sp)
                }

                Text("Services & Amounts:", style = MaterialTheme.typography.labelMedium)
                serviceItems.forEachIndexed { index, item ->
                    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(value = item.name, onValueChange = { nn -> val l = serviceItems.toMutableList(); l[index] = item.copy(name = nn); serviceItems = l }, label = { Text("Name") }, modifier = Modifier.weight(2f))
                        OutlinedTextField(value = (item.price / 100).toString(), onValueChange = { np -> val l = serviceItems.toMutableList(); l[index] = item.copy(price = (np.toLongOrNull() ?: 0L) * 100); serviceItems = l }, label = { Text("₹") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                        IconButton(onClick = { serviceItems = serviceItems.toMutableList().also { it.removeAt(index) } }) { Icon(Icons.Default.Delete, "Remove", tint = Color.Red) }
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(value = newServiceName, onValueChange = { newServiceName = it }, label = { Text("Service") }, modifier = Modifier.weight(1.5f))
                    OutlinedTextField(value = newServicePrice, onValueChange = { newServicePrice = it }, label = { Text("₹") }, modifier = Modifier.weight(1f), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                    IconButton(onClick = {
                        if (newServiceName.isNotBlank() && newServicePrice.isNotBlank()) {
                            serviceItems = serviceItems + ServiceItem(newServiceName, (newServicePrice.toLongOrNull() ?: 0L) * 100)
                            newServiceName = ""; newServicePrice = ""
                        }
                    }) { Icon(Icons.Default.Add, "Add", tint = Color(0xFFD4AF37)) }
                }

                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    listOf("Photo", "Video", "Drone", "LED Wall", "Candid Photo", "Candid Video").forEach { name ->
                        AssistChip(onClick = { serviceItems = serviceItems + ServiceItem(name, 0L) }, label = { Text(name, fontSize = 10.sp) })
                    }
                }

                OutlinedTextField(value = advanceStr, onValueChange = { advanceStr = it }, label = { Text("Advance (₹)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                OutlinedTextField(value = extraStr, onValueChange = { extraStr = it }, label = { Text("Extra Amount (₹)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (selectedCustomer == null || description.isBlank()) showError = true
                else {
                    scope.launch {
                        val total = serviceItems.sumOf { it.price }
                        val advance = (advanceStr.toLongOrNull() ?: 0L) * 100
                        val extra = (extraStr.toLongOrNull() ?: 0L) * 100
                        val jsonArray = JSONArray()
                        serviceItems.forEach { jsonArray.put(JSONObject().put("name", it.name).put("price", it.price)) }

                        val datesJson = JSONArray()
                        selectedDates.forEach { datesJson.put(it) }

                        if (invoiceToEdit == null) {
                            repository.invoiceDao.insertInvoice(
                                Invoice(invoiceNumber = "${System.currentTimeMillis() / 1000}", customerId = selectedCustomer!!.id, eventId = null, invoiceDate = System.currentTimeMillis(), serviceDescription = description, quantity = 1, unitPrice = total, totalAmount = total, advancePaid = advance, previousReceipts = 0, currentReceipt = 0, refundsAdjustments = 0, remainingBalance = total + extra - advance, snapshotData = "", serviceType = jsonArray.toString(), extraAmount = extra, eventDatesList = datesJson.toString())
                            )
                        } else {
                            repository.invoiceDao.updateInvoice(invoiceToEdit.copy(customerId = selectedCustomer!!.id, serviceDescription = description, totalAmount = total, advancePaid = advance, extraAmount = extra, remainingBalance = total + extra - advance, serviceType = jsonArray.toString(), updatedAt = System.currentTimeMillis(), eventDatesList = datesJson.toString()))
                        }
                        onDismiss()
                    }
                }
            }) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

fun parseServices(json: String): List<ServiceItem> {
    return try {
        val array = JSONArray(json)
        val list = mutableListOf<ServiceItem>()
        for (i in 0 until array.length()) {
            val obj = array.getJSONObject(i)
            list.add(ServiceItem(obj.getString("name"), obj.getLong("price")))
        }
        list
    } catch (e: Exception) { emptyList() }
}
