package com.sruthistudio.manager.ui.screen.reports

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.sruthistudio.manager.repository.Repository
import com.sruthistudio.manager.repository.rememberRepository
import com.sruthistudio.manager.util.DateUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportsScreen(repository: Repository = rememberRepository()) {
    var dateFilter by remember { mutableStateOf("This Month") }
    
    val invoices by repository.invoiceDao.getAllInvoices().collectAsState(initial = emptyList())
    val expenses by repository.expenseDao.getAllExpenses().collectAsState(initial = emptyList())

    // ✅ తేదీల వారీగా ఫిల్టర్ చేయడం
    val filteredInvoices = invoices.filter { 
        val start = when(dateFilter) {
            "Today" -> DateUtils.getStartOfDay(System.currentTimeMillis())
            "This Month" -> DateUtils.getStartOfMonth(System.currentTimeMillis())
            else -> 0L
        }
        it.invoiceDate >= start 
    }

    val filteredExpenses = expenses.filter {
        val start = when(dateFilter) {
            "Today" -> DateUtils.getStartOfDay(System.currentTimeMillis())
            "This Month" -> DateUtils.getStartOfMonth(System.currentTimeMillis())
            else -> 0L
        }
        it.expenseDate >= start
    }

    val totalIncome = filteredInvoices.sumOf { it.totalAmount }
    val totalExpenseAmount = filteredExpenses.sumOf { it.amount }
    val netProfit = totalIncome - totalExpenseAmount

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Financial Reports",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold
        )

        // Date Filter Buttons
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Today", "This Month", "All Time").forEach { filter ->
                FilterChip(
                    selected = dateFilter == filter,
                    onClick = { dateFilter = filter },
                    label = { Text(filter) }
                )
            }
        }

        ReportCard("Total Income", repository.formatCurrency(totalIncome), Icons.Default.TrendingUp, MaterialTheme.colorScheme.primaryContainer)
        ReportCard("Total Expenses", repository.formatCurrency(totalExpenseAmount), Icons.Default.TrendingDown, MaterialTheme.colorScheme.errorContainer)
        ReportCard("Net Profit / Loss", repository.formatCurrency(netProfit), Icons.Default.AccountBalance, if (netProfit >= 0) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.errorContainer)

        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

        Text("Invoices ($dateFilter)", style = MaterialTheme.typography.titleLarge)
        if (filteredInvoices.isEmpty()) {
            Text("No invoices found for this period.", color = Color.Gray)
        } else {
            filteredInvoices.forEach { invoice ->
                Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(invoice.serviceDescription, style = MaterialTheme.typography.titleMedium)
                        Text("Total: ${repository.formatCurrency(invoice.totalAmount)} | Balance: ${repository.formatCurrency(invoice.remainingBalance)}", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}

@Composable
fun ReportCard(title: String, value: String, icon: ImageVector, color: Color) {
    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = color)) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(32.dp))
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(title, style = MaterialTheme.typography.labelMedium)
                Text(value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            }
        }
    }
}
