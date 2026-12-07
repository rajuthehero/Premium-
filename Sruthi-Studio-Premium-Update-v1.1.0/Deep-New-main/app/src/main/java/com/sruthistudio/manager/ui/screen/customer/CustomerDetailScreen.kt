package com.sruthistudio.manager.ui.screen.customer

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sruthistudio.manager.database.entity.Customer
import com.sruthistudio.manager.repository.Repository
import com.sruthistudio.manager.repository.rememberRepository

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomerDetailScreen(
    customer: Customer,
    onBack: () -> Unit,
    repository: Repository = rememberRepository()
) {
    val invoices by repository.invoiceDao.getInvoicesByCustomer(customer.id).collectAsState(initial = emptyList())
    val payments by repository.paymentDao.getPaymentsByCustomer(customer.id).collectAsState(initial = emptyList())

    val totalInvoiceAmount = invoices.sumOf { it.totalAmount + it.extraAmount }
    val totalPaid = payments.sumOf { it.amount } + invoices.sumOf { it.advancePaid }
    val balance = totalInvoiceAmount - totalPaid

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(customer.name, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Back") }
                }
            )
        }
    ) { paddingValues ->
        LazyColumn(modifier = Modifier.fillMaxSize().padding(paddingValues).padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            // Customer Info Card
            item {
                Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Mobile: ${customer.mobileNumber}", fontWeight = FontWeight.Medium)
                        if (!customer.whatsappNumber.isNullOrBlank()) Text("WhatsApp: ${customer.whatsappNumber}")
                        if (!customer.address.isNullOrBlank()) Text("Address: ${customer.address}")
                    }
                }
            }

            // Summary Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.Transparent)
                ) {
                    Box(modifier = Modifier.background(Brush.horizontalGradient(listOf(Color(0xFF1A1A1A), Color(0xFF2A2A2A)))).padding(20.dp)) {
                        Column {
                            Text("Total Business: ${repository.formatCurrency(totalInvoiceAmount)}", color = Color.White)
                            Text("Total Paid: ${repository.formatCurrency(totalPaid)}", color = Color(0xFF4CAF50))
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Balance: ${repository.formatCurrency(balance)}", color = Color(0xFFD4AF37), fontWeight = FontWeight.Bold, fontSize = 20.sp)
                        }
                    }
                }
            }

            // Invoices Section
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Receipt, null, tint = Color(0xFFD4AF37))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Invoices", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                }
            }

            if (invoices.isEmpty()) {
                item { Text("No invoices yet.", color = Color.Gray) }
            } else {
                items(invoices) { invoice ->
                    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(8.dp)) {
                        Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column {
                                Text("INV-${invoice.invoiceNumber}", fontWeight = FontWeight.Bold)
                                Text(invoice.serviceDescription, style = MaterialTheme.typography.bodySmall)
                            }
                            Text(repository.formatCurrency(invoice.totalAmount), color = Color(0xFFD4AF37), fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Payments Section
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.AttachMoney, null, tint = Color(0xFF4CAF50))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Payments", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                }
            }

            if (payments.isEmpty()) {
                item { Text("No payments yet.", color = Color.Gray) }
            } else {
                items(payments) { payment ->
                    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(8.dp)) {
                        Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column {
                                Text(payment.paymentMethod, fontWeight = FontWeight.Bold)
                                Text(repository.formatDate(payment.paymentDate), style = MaterialTheme.typography.bodySmall)
                            }
                            Text(repository.formatCurrency(payment.amount), color = Color(0xFF4CAF50), fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
