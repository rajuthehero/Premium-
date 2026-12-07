package com.sruthistudio.manager.ui.screen.expense

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.sruthistudio.manager.database.entity.Expense
import com.sruthistudio.manager.repository.Repository
import com.sruthistudio.manager.repository.rememberRepository
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpenseScreen(
    onBack: () -> Unit = {},
    repository: Repository = rememberRepository()
) {
    var showAddDialog by remember { mutableStateOf(false) }
    val expenses by repository.expenseDao.getAllExpenses().collectAsState(initial = emptyList())
    val total by repository.expenseDao.getTotalExpenses().collectAsState(initial = 0L)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Expenses", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Back") }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddDialog = true }, containerColor = Color(0xFFD4AF37)) {
                Icon(Icons.Default.Add, "Add", tint = Color.Black)
            }
        }
    ) { paddingValues ->
        Column(modifier = Modifier.fillMaxSize().padding(paddingValues).padding(16.dp)) {
            Card(
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.Transparent)
            ) {
                Box(modifier = Modifier.fillMaxWidth().background(Brush.horizontalGradient(listOf(Color(0xFF1A1A1A), Color(0xFF2A2A2A)))).padding(20.dp)) {
                    Column {
                        Text("Total Expenses", color = Color(0xFFD4AF37), style = MaterialTheme.typography.labelMedium)
                        Text(repository.formatCurrency(total ?: 0L), color = Color.White, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                    }
                }
            }

            if (expenses.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No expenses yet. Add one!", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(expenses) { expense ->
                        Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), elevation = CardDefaults.cardElevation(4.dp)) {
                            Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(expense.category, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                                    Text(expense.description, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                                    Text(repository.formatDate(expense.expenseDate), style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                                }
                                Text(repository.formatCurrency(expense.amount), style = MaterialTheme.typography.titleMedium, color = Color(0xFFD4AF37), fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddExpenseDialog(repository) { showAddDialog = false }
    }
}

@Composable
fun AddExpenseDialog(repository: Repository, onDismiss: () -> Unit) {
    var category by remember { mutableStateOf("OTHER") }
    var amount by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var showError by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Expense") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Category", style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("STAFF", "TRAVEL", "MAINTENANCE", "OTHER").forEach { cat ->
                        FilterChip(selected = category == cat, onClick = { category = cat }, label = { Text(cat, style = MaterialTheme.typography.labelSmall) })
                    }
                }
                OutlinedTextField(value = amount, onValueChange = { amount = it; showError = false }, label = { Text("Amount (₹) *") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), isError = showError && amount.isBlank())
                OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Description") })
                if (showError) Text("Amount required", color = MaterialTheme.colorScheme.error)
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (amount.isBlank()) showError = true
                else {
                    scope.launch {
                        repository.expenseDao.insertExpense(
                            Expense(
                                category = category,
                                amount = (amount.toLongOrNull() ?: 0L) * 100,
                                description = description, // ✅ null కాకుండా ఖాళీ స్ట్రింగ్ పంపుతున్నాం
                                expenseDate = System.currentTimeMillis(),
                                paymentMethod = "CASH", // ✅ యాడ్ చేశాం
                                reference = null,       // ✅ యాడ్ చేశాం
                                notes = null            // ✅ యాడ్ చేశాం
                            )
                        )
                        onDismiss()
                    }
                }
            }) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
