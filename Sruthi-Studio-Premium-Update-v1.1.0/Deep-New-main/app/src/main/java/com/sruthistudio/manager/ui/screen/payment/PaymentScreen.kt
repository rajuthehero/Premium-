package com.sruthistudio.manager.ui.screen.payment

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight // ✅ ఇది యాడ్ చేయబడింది
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.sruthistudio.manager.database.entity.Customer
import com.sruthistudio.manager.database.entity.Payment
import com.sruthistudio.manager.repository.Repository
import com.sruthistudio.manager.repository.rememberRepository
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaymentScreen(repository: Repository = rememberRepository()) {
    var showAddDialog by remember { mutableStateOf(false) }
    var paymentToEdit by remember { mutableStateOf<Payment?>(null) }
    val customers by repository.customerDao.getAllActiveCustomers().collectAsState(initial = emptyList())
    val payments by repository.paymentDao.getAllPayments().collectAsState(initial = emptyList())

    Scaffold(
        topBar = { TopAppBar(title = { Text("Payments", fontWeight = FontWeight.Bold) }) },
        floatingActionButton = {
            FloatingActionButton(onClick = { paymentToEdit = null; showAddDialog = true }, containerColor = Color(0xFFD4AF37)) {
                Icon(Icons.Default.Add, "Add", tint = Color.Black)
            }
        }
    ) { paddingValues ->
        LazyColumn(modifier = Modifier.fillMaxSize().padding(paddingValues).padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (payments.isEmpty()) item { Text("No payments found.") }
            else items(payments) { payment ->
                val customer = customers.find { it.id == payment.customerId }
                Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(8.dp)) {
                    Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(customer?.name ?: "Unknown", fontWeight = FontWeight.Bold)
                            Text("${payment.paymentMethod} | ${repository.formatDate(payment.paymentDate)}", style = MaterialTheme.typography.labelSmall)
                        }
                        Text(repository.formatCurrency(payment.amount), fontWeight = FontWeight.Bold, color = Color(0xFFD4AF37))
                        IconButton(onClick = { paymentToEdit = payment; showAddDialog = true }) {
                            Icon(Icons.Default.Edit, "Edit", tint = Color.Gray)
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddPaymentDialog(customers, repository, paymentToEdit) { showAddDialog = false; paymentToEdit = null }
    }
}

@Composable
fun AddPaymentDialog(customers: List<Customer>, repository: Repository, paymentToEdit: Payment?, onDismiss: () -> Unit) {
    var selectedCustomer by remember { mutableStateOf<Customer?>(null) }
    var amount by remember { mutableStateOf("") }
    var paymentMethod by remember { mutableStateOf("CASH") }
    var showError by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    var expanded by remember { mutableStateOf(false) }

    LaunchedEffect(paymentToEdit) {
        if (paymentToEdit != null) {
            selectedCustomer = customers.find { it.id == paymentToEdit.customerId }
            amount = (paymentToEdit.amount / 100).toString()
            paymentMethod = paymentToEdit.paymentMethod
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (paymentToEdit == null) "Add Payment" else "Edit Payment") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick = { expanded = true }, modifier = Modifier.fillMaxWidth()) { Text(selectedCustomer?.name ?: "Select Customer *") }
                    DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                        customers.forEach { c -> DropdownMenuItem(text = { Text(c.name) }, onClick = { selectedCustomer = c; expanded = false }) }
                    }
                }
                OutlinedTextField(value = amount, onValueChange = { amount = it; showError = false }, label = { Text("Amount (₹) *") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), isError = showError && amount.isBlank())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("CASH", "UPI", "BANK").forEach { method ->
                        FilterChip(selected = paymentMethod == method, onClick = { paymentMethod = method }, label = { Text(method) })
                    }
                }
                if (showError) Text("Customer and Amount are required", color = MaterialTheme.colorScheme.error)
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (selectedCustomer == null || amount.isBlank()) showError = true
                else {
                    scope.launch {
                        val amountInPaise = (amount.toLongOrNull() ?: 0L) * 100
                        if (paymentToEdit == null) {
                            repository.paymentDao.insertPayment(
                                Payment(customerId = selectedCustomer!!.id, eventId = null, invoiceId = null, amount = amountInPaise, paymentDate = System.currentTimeMillis(), paymentMethod = paymentMethod, reference = null, notes = null, operationId = repository.generateOperationId())
                            )
                        } else {
                            repository.paymentDao.updatePayment(paymentToEdit.copy(customerId = selectedCustomer!!.id, amount = amountInPaise, paymentMethod = paymentMethod))
                        }
                        onDismiss()
                    }
                }
            }) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
