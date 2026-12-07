package com.sruthistudio.manager.ui.screen.team

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack // ✅ బ్యాక్ ఐకాన్
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.sruthistudio.manager.repository.Repository
import com.sruthistudio.manager.repository.rememberRepository

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TeamAssignmentScreen(
    onBack: () -> Unit = {}, // ✅ ఇది యాడ్ చేయబడింది
    repository: Repository = rememberRepository()
) {
    val bookings by repository.bookingDao.getAllActiveBookings().collectAsState(initial = emptyList())
    val customers by repository.customerDao.getAllActiveCustomers().collectAsState(initial = emptyList())

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Team Assignments") },
                navigationIcon = {
                    IconButton(onClick = onBack) { // ✅ బ్యాక్ బటన్
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        LazyColumn(modifier = Modifier.fillMaxSize().padding(paddingValues).padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (bookings.isEmpty()) {
                item { Text("No bookings found.", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)) }
            } else {
                items(bookings) { booking ->
                    val customer = customers.find { it.id == booking.customerId }
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(customer?.name ?: "Unknown", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("Date: ${repository.formatDate(booking.startDate)}", style = MaterialTheme.typography.bodySmall)
                            Text("Assigned Team: ${booking.teamId}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }
    }
}
