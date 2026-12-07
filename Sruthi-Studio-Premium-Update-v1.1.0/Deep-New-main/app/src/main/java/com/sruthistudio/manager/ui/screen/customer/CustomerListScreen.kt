package com.sruthistudio.manager.ui.screen.customer

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.sruthistudio.manager.database.entity.Customer
import com.sruthistudio.manager.repository.Repository
import com.sruthistudio.manager.repository.rememberRepository
import kotlinx.coroutines.launch

@Composable
fun CustomerListScreen(repository: Repository = rememberRepository()) {
    var searchText by remember { mutableStateOf("") }
    var showAddScreen by remember { mutableStateOf(false) }
    var customerToEdit by remember { mutableStateOf<Customer?>(null) }
    var selectedCustomer by remember { mutableStateOf<Customer?>(null) }
    var showDeleteConfirm by remember { mutableStateOf<Customer?>(null) }

    BackHandler(enabled = showAddScreen || customerToEdit != null || selectedCustomer != null) {
        showAddScreen = false; customerToEdit = null; selectedCustomer = null
    }

    if (showAddScreen) {
        CustomerAddEditScreen(customer = null, repository = repository, onSave = { showAddScreen = false }, onBack = { showAddScreen = false })
        return
    }
    if (customerToEdit != null) {
        CustomerAddEditScreen(customer = customerToEdit, repository = repository, onSave = { customerToEdit = null }, onBack = { customerToEdit = null })
        return
    }
    if (selectedCustomer != null) {
        CustomerDetailScreen(customer = selectedCustomer!!, onBack = { selectedCustomer = null }, repository = repository)
        return
    }

    val customers by repository.customerDao.getAllActiveCustomers().collectAsState(initial = emptyList())
    val filtered = if (searchText.isNotEmpty()) customers.filter { it.name.lowercase().contains(searchText.lowercase()) || it.mobileNumber.contains(searchText) } else customers

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddScreen = true }, containerColor = Color(0xFFD4AF37)) {
                Icon(Icons.Default.Add, "Add", tint = Color.Black)
            }
        }
    ) { paddingValues ->
        Column(modifier = Modifier.fillMaxSize().padding(paddingValues).padding(16.dp)) {
            Text("Customers", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = Color(0xFFD4AF37), modifier = Modifier.padding(bottom = 16.dp))
            OutlinedTextField(
                value = searchText, onValueChange = { searchText = it },
                placeholder = { Text("Search...") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                singleLine = true,
                trailingIcon = { if (searchText.isNotEmpty()) IconButton(onClick = { searchText = "" }) { Icon(Icons.Default.Close, "Clear") } }
            )
            Spacer(modifier = Modifier.height(16.dp))
            if (filtered.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text("No customers found", color = Color.Gray) }
            } else {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    filtered.forEach { customer ->
                        CustomerRow(
                            repository = repository,
                            customer = customer,
                            onClick = { selectedCustomer = customer },
                            onEdit = { customerToEdit = customer },
                            onDelete = { showDeleteConfirm = customer }
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
            }
        }
    }

    // Delete Confirm
    if (showDeleteConfirm != null) {
        val cust = showDeleteConfirm!!
        val scope = rememberCoroutineScope()
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = null },
            title = { Text("Delete Customer?") },
            text = { Text("${cust.name} ని తొలగించాలా? ఇది వెనక్కి తీసుకోలేరు.") },
            confirmButton = {
                TextButton(onClick = {
                    scope.launch {
                        repository.customerDao.deleteCustomer(cust)
                        showDeleteConfirm = null
                    }
                }) { Text("Delete", color = Color.Red) }
            },
            dismissButton = { TextButton(onClick = { showDeleteConfirm = null }) { Text("Cancel") } }
        )
    }
}

@Composable
fun CustomerRow(repository: Repository, customer: Customer, onClick: () -> Unit, onEdit: () -> Unit, onDelete: () -> Unit) {
    val context = LocalContext.current
    val invoiceTotal by repository.invoiceDao.getTotalInvoiceAmountByCustomer(customer.id).collectAsState(initial = 0L)
    val totalAmount = invoiceTotal ?: 0L

    Card(
        modifier = Modifier.fillMaxWidth().clickable { onClick() },
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(customer.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(customer.mobileNumber, style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("Amount", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                    Text(repository.formatCurrency(totalAmount), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color(0xFFD4AF37))
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            // ✅ Call, SMS, Edit, Delete బటన్స్
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                IconButton(onClick = {
                    val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${customer.mobileNumber}"))
                    context.startActivity(intent)
                }) { Icon(Icons.Default.Call, "Call", tint = Color(0xFF4CAF50)) }

                IconButton(onClick = {
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("sms:${customer.mobileNumber}"))
                    context.startActivity(intent)
                }) { Icon(Icons.Default.Message, "SMS", tint = Color(0xFF2196F3)) }

                IconButton(onClick = onEdit) { Icon(Icons.Default.Edit, "Edit", tint = Color(0xFFD4AF37)) }

                IconButton(onClick = onDelete) { Icon(Icons.Default.Delete, "Delete", tint = Color.Red) }
            }
        }
    }
}
