package com.sruthistudio.manager.ui.screen.booking

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sruthistudio.manager.database.entity.Customer
import com.sruthistudio.manager.database.entity.Invoice
import com.sruthistudio.manager.repository.Repository
import com.sruthistudio.manager.repository.rememberRepository
import com.sruthistudio.manager.ui.screen.invoice.getStartOfDay
import com.sruthistudio.manager.ui.screen.invoice.parseDateList
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookingCalendarScreen(repository: Repository = rememberRepository()) {
    val invoices by repository.invoiceDao.getAllInvoices().collectAsState(initial = emptyList())
    val customers by repository.customerDao.getAllActiveCustomers().collectAsState(initial = emptyList())

    var currentMonth by remember { mutableStateOf(Calendar.getInstance()) }
    var selectedDay by remember { mutableStateOf<Long?>(null) }
    var eventsOnSelectedDay by remember { mutableStateOf<List<Invoice>>(emptyList()) }
    var showDayDialog by remember { mutableStateOf(false) }
    var selectedInvoiceForDetails by remember { mutableStateOf<Invoice?>(null) }
    var showAddEventDialog by remember { mutableStateOf(false) }

    val monthFormat = SimpleDateFormat("MMMM yyyy", Locale.getDefault())
    val now = System.currentTimeMillis()

    // Date -> List of Invoices Map (ఇన్‌వాయిస్ నుండి వచ్చిన డేటా)
    val eventsMap = remember(invoices) {
        val map = mutableMapOf<Long, MutableList<Invoice>>()
        invoices.forEach { inv ->
            val dates = parseDateList(inv.eventDatesList)
            dates.forEach { date ->
                val startOfDay = getStartOfDay(date)
                map.getOrPut(startOfDay) { mutableListOf() }.add(inv)
            }
        }
        map
    }

    // ✅ రాబోయే ఈవెంట్స్ లిస్ట్ (కస్టమర్ పేరుతో)
    val upcomingEvents = remember(invoices, customers) {
        invoices.filter { 
            val dates = parseDateList(it.eventDatesList)
            dates.isNotEmpty() && dates.maxOrNull()!! >= now
        }.sortedBy { 
            parseDateList(it.eventDatesList).firstOrNull() ?: Long.MAX_VALUE 
        }.take(5)
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Booking Calendar", fontWeight = FontWeight.Bold) }, colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF0A0A0A), titleContentColor = Color(0xFFD4AF37))) },
        containerColor = Color(0xFF0A0A0A),
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddEventDialog = true }, containerColor = Color(0xFFD4AF37)) {
                Icon(Icons.Default.Add, "Add Event", tint = Color.Black)
            }
        }
    ) { paddingValues ->
        Column(modifier = Modifier.fillMaxSize().padding(paddingValues).verticalScroll(rememberScrollState()).padding(16.dp)) {
            
            // ✅ Calendar Card
            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1A1A))) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { currentMonth = (currentMonth.clone() as Calendar).apply { add(Calendar.MONTH, -1) } }) {
                            Icon(Icons.Default.ChevronLeft, "Prev", tint = Color(0xFFD4AF37))
                        }
                        Text(monthFormat.format(currentMonth.time), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        IconButton(onClick = { currentMonth = (currentMonth.clone() as Calendar).apply { add(Calendar.MONTH, 1) } }) {
                            Icon(Icons.Default.ChevronRight, "Next", tint = Color(0xFFD4AF37))
                        }
                    }

                    Row(modifier = Modifier.fillMaxWidth()) {
                        listOf("S", "M", "T", "W", "T", "F", "S").forEach {
                            Text(it, color = Color.Gray, modifier = Modifier.weight(1f), fontWeight = FontWeight.Bold, fontSize = 11.sp, textAlign = TextAlign.Center)
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))

                    val cal = currentMonth.clone() as Calendar
                    cal.set(Calendar.DAY_OF_MONTH, 1)
                    val firstDayOfWeek = cal.get(Calendar.DAY_OF_WEEK) - 1
                    val daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
                    val paddedDays = List(firstDayOfWeek) { 0 } + (1..daysInMonth).toList()
                    val weeks = paddedDays.chunked(7)

                    weeks.forEach { week ->
                        Row(modifier = Modifier.fillMaxWidth()) {
                            week.forEach { day ->
                                Box(modifier = Modifier.weight(1f).aspectRatio(1f).padding(2.dp)) {
                                    if (day > 0) {
                                        val dayCal = (cal.clone() as Calendar).apply {
                                            set(Calendar.DAY_OF_MONTH, day)
                                            set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
                                        }
                                        val dayMillis = dayCal.timeInMillis
                                        val dayInvoices = eventsMap[dayMillis] ?: emptyList()
                                        val count = dayInvoices.size
                                        
                                        Box(
                                            modifier = Modifier.fillMaxSize()
                                                .background(if (count > 0) Color(0xFFF44336).copy(alpha = 0.25f) else Color(0xFF4CAF50).copy(alpha = 0.15f), RoundedCornerShape(6.dp))
                                                .clickable { 
                                                    if (count > 0) {
                                                        selectedDay = dayMillis
                                                        eventsOnSelectedDay = dayInvoices
                                                        showDayDialog = true 
                                                    }
                                                },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            if (count > 1) {
                                                Text("$day\n($count)", color = Color(0xFFF44336), fontWeight = FontWeight.Bold, fontSize = 10.sp, textAlign = TextAlign.Center)
                                            } else {
                                                Text("$day", color = if (count > 0) Color(0xFFF44336) else Color(0xFF4CAF50), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                            }
                                        }
                                    } else {
                                        Spacer(modifier = Modifier.fillMaxSize())
                                    }
                                }
                            }
                            repeat(7 - week.size) { Spacer(modifier = Modifier.weight(1f)) }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // ✅ Upcoming Events List (కస్టమర్ పేరుతో)
            Text("Upcoming Events", color = Color(0xFFD4AF37), fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Spacer(modifier = Modifier.height(8.dp))

            if (upcomingEvents.isEmpty()) {
                Text("No upcoming events. Add invoice with dates to see here.", color = Color.Gray, fontSize = 12.sp)
            } else {
                upcomingEvents.forEach { inv ->
                    val cust = customers.find { it.id == inv.customerId }
                    val dates = parseDateList(inv.eventDatesList)
                    val isNext = inv == upcomingEvents.first()
                    
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).clickable { selectedInvoiceForDetails = inv },
                        shape = RoundedCornerShape(8.dp), 
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1A1A))
                    ) {
                        Row(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(cust?.name ?: "Unknown", color = Color.White, fontWeight = FontWeight.Bold)
                                Text(inv.serviceDescription, color = Color.Gray, fontSize = 11.sp)
                                Text(
                                    text = dates.joinToString(", ") { repository.formatDate(it) },
                                    color = Color(0xFFD4AF37), fontSize = 11.sp
                                )
                            }
                            Box(modifier = Modifier.background(
                                color = if (isNext) Color(0xFFD4AF37).copy(alpha = 0.2f) else Color.Gray.copy(alpha = 0.2f),
                                shape = RoundedCornerShape(4.dp)
                            ).padding(horizontal = 8.dp, vertical = 4.dp)) {
                                Text(
                                    text = if (isNext) "NEXT" else "UPCOMING",
                                    color = if (isNext) Color(0xFFD4AF37) else Color.Gray,
                                    fontSize = 10.sp, fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Day Details Dialog
    if (showDayDialog && selectedDay != null) {
        AlertDialog(
            onDismissRequest = { showDayDialog = false },
            title = { Text(repository.formatDate(selectedDay!!), fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.verticalScroll(rememberScrollState())) {
                    eventsOnSelectedDay.forEach { inv ->
                        val cust = customers.find { it.id == inv.customerId }
                        Card(
                            modifier = Modifier.fillMaxWidth().clickable { 
                                showDayDialog = false
                                selectedInvoiceForDetails = inv 
                            }, 
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1A1A))
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(cust?.name ?: "Unknown", color = Color(0xFFD4AF37), fontWeight = FontWeight.Bold)
                                Text(inv.serviceDescription, color = Color.White, fontSize = 12.sp)
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showDayDialog = false }) { Text("Close") } }
        )
    }

    // Full Invoice Details Dialog
    if (selectedInvoiceForDetails != null) {
        val inv = selectedInvoiceForDetails!!
        val cust = customers.find { it.id == inv.customerId }
        val services = remember(inv.serviceType) { 
            try {
                val arr = org.json.JSONArray(inv.serviceType)
                val list = mutableListOf<Pair<String, Long>>()
                for(i in 0 until arr.length()) {
                    list.add(Pair(arr.getJSONObject(i).getString("name"), arr.getJSONObject(i).getLong("price")))
                }
                list
            } catch(e: Exception) { emptyList() }
        }
        val eventDates = remember(inv.eventDatesList) { parseDateList(inv.eventDatesList) }

        AlertDialog(
            onDismissRequest = { selectedInvoiceForDetails = null },
            title = { Text("Invoice Details - ${cust?.name}", color = Color(0xFFD4AF37), fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Event: ${inv.serviceDescription}")
                    Text("Dates: ${eventDates.joinToString(", ") { repository.formatDate(it) }}", color = Color.Red, fontWeight = FontWeight.Bold)
                    HorizontalDivider()
                    if (services.isEmpty()) Text("No amounts added yet. Edit in Invoices tab.")
                    services.forEach { (name, price) ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(name)
                            Text(repository.formatCurrency(price))
                        }
                    }
                    HorizontalDivider()
                    Text("Total: ${repository.formatCurrency(inv.totalAmount)}")
                    Text("Advance: ${repository.formatCurrency(inv.advancePaid)}")
                    Text("Balance: ${repository.formatCurrency(inv.remainingBalance)}", color = Color.Red, fontWeight = FontWeight.Bold)
                }
            },
            confirmButton = { TextButton(onClick = { selectedInvoiceForDetails = null }) { Text("Close") } }
        )
    }

    // Add Event Dialog
    if (showAddEventDialog) {
        AddEventDialog(customers, repository) { showAddEventDialog = false }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEventDialog(customers: List<Customer>, repository: Repository, onDismiss: () -> Unit) {
    var selectedCustomer by remember { mutableStateOf<Customer?>(null) }
    var eventName by remember { mutableStateOf("") }
    var expanded by remember { mutableStateOf(false) }
    var showError by remember { mutableStateOf(false) }
    var selectedDates by remember { mutableStateOf<List<Long>>(emptyList()) }
    var showDatePicker by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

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
        title = { Text("Add New Event / Booking") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.verticalScroll(rememberScrollState())) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick = { expanded = true }, modifier = Modifier.fillMaxWidth()) { 
                        Text(selectedCustomer?.name ?: "Select Customer *") 
                    }
                    DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                        customers.forEach { c -> 
                            DropdownMenuItem(text = { Text(c.name) }, onClick = { selectedCustomer = c; expanded = false }) 
                        }
                    }
                }
                OutlinedTextField(
                    value = eventName, 
                    onValueChange = { eventName = it; showError = false }, 
                    label = { Text("Event Name (e.g., Ramu Wedding) *") },
                    isError = showError && eventName.isBlank()
                )
                
                Button(onClick = { showDatePicker = true }, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD4AF37))) {
                    Icon(Icons.Default.DateRange, null, tint = Color.Black)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Add Event Date", color = Color.Black)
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
                if (showError) Text("Please fill all required fields", color = Color.Red, fontSize = 12.sp)
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (selectedCustomer == null || eventName.isBlank() || selectedDates.isEmpty()) {
                    showError = true
                } else {
                    scope.launch {
                        val datesJson = org.json.JSONArray()
                        selectedDates.forEach { datesJson.put(it) }
                        
                        repository.invoiceDao.insertInvoice(
                            Invoice(
                                invoiceNumber = "BK-${System.currentTimeMillis() / 1000}",
                                customerId = selectedCustomer!!.id,
                                eventId = null,
                                invoiceDate = System.currentTimeMillis(),
                                serviceDescription = eventName,
                                quantity = 1,
                                unitPrice = 0L,
                                totalAmount = 0L,
                                advancePaid = 0L,
                                previousReceipts = 0L,
                                currentReceipt = 0L,
                                refundsAdjustments = 0L,
                                remainingBalance = 0L,
                                snapshotData = "",
                                serviceType = "[]",
                                extraAmount = 0L,
                                eventDatesList = datesJson.toString()
                            )
                        )
                        onDismiss()
                    }
                }
            }) { Text("Save Event") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
