package com.sruthistudio.manager.ui.screen.event

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sruthistudio.manager.database.entity.Invoice
import com.sruthistudio.manager.database.entity.TeamMember
import com.sruthistudio.manager.repository.Repository
import com.sruthistudio.manager.repository.rememberRepository
import com.sruthistudio.manager.ui.screen.invoice.parseDateList
import kotlinx.coroutines.launch
import org.json.JSONArray

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EventListScreen(onBack: () -> Unit = {}, repository: Repository = rememberRepository()) {
    val invoices by repository.invoiceDao.getAllInvoices().collectAsState(initial = emptyList())
    val customers by repository.customerDao.getAllActiveCustomers().collectAsState(initial = emptyList())
    val teamMembers by repository.teamMemberDao.getAllMembers().collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()
    var selectedInvoice by remember { mutableStateOf<Invoice?>(null) }

    val events = invoices.filter { !it.eventDatesList.isNullOrBlank() }
        .sortedByDescending { parseDateList(it.eventDatesList).firstOrNull() ?: 0L }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Events & Reminders", fontWeight = FontWeight.Bold) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Back") } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF0A0A0A), titleContentColor = Color(0xFFD4AF37), navigationIconContentColor = Color(0xFFD4AF37))
            )
        },
        containerColor = Color(0xFF0A0A0A)
    ) { paddingValues ->
        LazyColumn(modifier = Modifier.fillMaxSize().padding(paddingValues).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (events.isEmpty()) {
                item { Text("No events yet. Add invoice with dates.", color = Color.Gray) }
            } else {
                items(events) { inv ->
                    val customer = customers.find { it.id == inv.customerId }
                    val dates = parseDateList(inv.eventDatesList)
                    val isFullyCopied = inv.isPhotoCopied && inv.isVideoCopied && inv.isStillsCopied
                    val assignedIds = parseTeamIds(inv.assignedTeamIds)
                    val assignedNames = teamMembers.filter { assignedIds.contains(it.id) }.map { it.name }

                    Card(
                        modifier = Modifier.fillMaxWidth().clickable { selectedInvoice = inv },
                        shape = RoundedCornerShape(10.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1A1A))
                    ) {
                        Column(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text(customer?.name ?: "Unknown", color = Color(0xFFD4AF37), fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                Icon(Icons.Default.ChevronRight, null, tint = Color.Gray)
                            }
                            Text(dates.joinToString(", ") { repository.formatDate(it) }, color = Color.White, fontSize = 12.sp)

                            // ✅ అసైన్ అయిన టీమ్ మెంబర్స్
                            if (assignedNames.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("👥 Team: ${assignedNames.joinToString(", ")}", color = Color(0xFF4CAF50), fontSize = 11.sp, fontWeight = FontWeight.Medium)
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            if (!isFullyCopied) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().background(Color(0xFFF44336).copy(alpha = 0.15f), RoundedCornerShape(6.dp)).padding(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.Warning, null, tint = Color(0xFFF44336), modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("⚠️ Data కాపీ చేయాలి (Photo/Video/Stills)", color = Color(0xFFF44336), fontSize = 11.sp, modifier = Modifier.weight(1f))
                                }
                            } else {
                                Row(
                                    modifier = Modifier.fillMaxWidth().background(Color(0xFF4CAF50).copy(alpha = 0.15f), RoundedCornerShape(6.dp)).padding(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.CheckCircle, null, tint = Color(0xFF4CAF50), modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("✅ Data Copied", color = Color(0xFF4CAF50), fontSize = 11.sp, modifier = Modifier.weight(1f))
                                }
                            }
                            if (!inv.copiedLocation.isNullOrBlank()) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("📁 ${inv.copiedLocation}", color = Color.Gray, fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        }
    }

    // ✅ Details Dialog (Team Assignment + Data Copy)
    if (selectedInvoice != null) {
        val inv = selectedInvoice!!
        val customer = customers.find { it.id == inv.customerId }
        val dates = parseDateList(inv.eventDatesList)

        var tempPhotoCopied by remember(inv.id) { mutableStateOf(inv.isPhotoCopied) }
        var tempVideoCopied by remember(inv.id) { mutableStateOf(inv.isVideoCopied) }
        var tempStillsCopied by remember(inv.id) { mutableStateOf(inv.isStillsCopied) }
        var tempLocation by remember(inv.id) { mutableStateOf(inv.copiedLocation ?: "") }
        var tempAssignedIds by remember(inv.id) { mutableStateOf(parseTeamIds(inv.assignedTeamIds).toSet()) } // ✅ Team Selection

        AlertDialog(
            onDismissRequest = { selectedInvoice = null },
            title = { Text("${customer?.name ?: "Event"} - Details", color = Color(0xFFD4AF37), fontWeight = FontWeight.Bold) },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Dates: ${dates.joinToString(", ") { repository.formatDate(it) }}", color = Color(0xFFD4AF37), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    HorizontalDivider(color = Color(0xFFD4AF37).copy(alpha = 0.3f))

                    // ✅ Team Assignment Section
                    Text("👥 Assign Team:", color = Color.White, fontWeight = FontWeight.Bold)
                    if (teamMembers.isEmpty()) {
                        Text("No team members. Add them in Team Members screen.", color = Color.Gray, fontSize = 11.sp)
                    } else {
                        teamMembers.forEach { member ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(
                                    checked = tempAssignedIds.contains(member.id),
                                    onCheckedChange = { checked ->
                                        tempAssignedIds = if (checked) tempAssignedIds + member.id else tempAssignedIds - member.id
                                    },
                                    colors = CheckboxDefaults.colors(checkedColor = Color(0xFF4CAF50))
                                )
                                Text("${member.name} (${member.role})", color = Color.White, fontSize = 12.sp)
                            }
                        }
                    }

                    HorizontalDivider(color = Color(0xFFD4AF37).copy(alpha = 0.3f))

                    // Data Copy Section
                    Text("📸 Copy Status:", color = Color.White, fontWeight = FontWeight.Bold)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = tempPhotoCopied, onCheckedChange = { tempPhotoCopied = it }, colors = CheckboxDefaults.colors(checkedColor = Color(0xFF4CAF50)))
                        Text("Photo", color = Color.White)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = tempVideoCopied, onCheckedChange = { tempVideoCopied = it }, colors = CheckboxDefaults.colors(checkedColor = Color(0xFF4CAF50)))
                        Text("Video", color = Color.White)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = tempStillsCopied, onCheckedChange = { tempStillsCopied = it }, colors = CheckboxDefaults.colors(checkedColor = Color(0xFF4CAF50)))
                        Text("Stills", color = Color.White)
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    OutlinedTextField(
                        value = tempLocation,
                        onValueChange = { tempLocation = it },
                        label = { Text("Where copied? (e.g., PC - D Drive)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = false,
                        maxLines = 2
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    scope.launch {
                        // Team IDs ని JSON గా మార్చడం
                        val teamJson = JSONArray()
                        tempAssignedIds.forEach { teamJson.put(it) }

                        repository.invoiceDao.updateInvoice(
                            inv.copy(
                                isPhotoCopied = tempPhotoCopied,
                                isVideoCopied = tempVideoCopied,
                                isStillsCopied = tempStillsCopied,
                                copiedLocation = tempLocation.ifBlank { null },
                                assignedTeamIds = teamJson.toString(), // ✅ సేవ్
                                updatedAt = System.currentTimeMillis()
                            )
                        )
                        selectedInvoice = null
                    }
                }) { Text("Save", color = Color(0xFFD4AF37), fontWeight = FontWeight.Bold) }
            },
            dismissButton = { TextButton(onClick = { selectedInvoice = null }) { Text("Cancel") } }
        )
    }
}

// ✅ Team IDs JSON పార్సింగ్
fun parseTeamIds(json: String?): List<Long> {
    if (json == null) return emptyList()
    return try {
        val array = JSONArray(json)
        val list = mutableListOf<Long>()
        for (i in 0 until array.length()) list.add(array.getLong(i))
        list
    } catch (e: Exception) { emptyList() }
}
