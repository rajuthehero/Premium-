package com.sruthistudio.manager.ui.screen.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sruthistudio.manager.repository.Repository
import com.sruthistudio.manager.repository.rememberRepository
import com.sruthistudio.manager.ui.screen.invoice.parseDateList

private val Gold = Color(0xFFD4AF37)
private val MutedGreen = Color(0xFF66C995)
private val MutedRed = Color(0xFFFF7B72)

@Composable
fun DashboardScreen(
    repository: Repository = rememberRepository(),
    onOpenBookings: () -> Unit = {},
    onOpenCustomers: () -> Unit = {},
    onOpenPayments: () -> Unit = {},
    onOpenExpenses: () -> Unit = {},
    onOpenEvents: () -> Unit = {},
    onOpenReports: () -> Unit = {}
) {
    val invoices by repository.invoiceDao.getAllInvoices().collectAsState(initial = emptyList())
    val payments by repository.paymentDao.getAllPayments().collectAsState(initial = emptyList())
    val customers by repository.customerDao.getAllActiveCustomers().collectAsState(initial = emptyList())

    val totalRevenue = invoices.sumOf { it.totalAmount + it.extraAmount }
    val totalReceived = invoices.sumOf { it.advancePaid } + payments.sumOf { it.amount }
    val totalUnreceived = (totalRevenue - totalReceived).coerceAtLeast(0.0)
    val now = System.currentTimeMillis()
    val upcomingEvents = invoices
        .filter { inv -> parseDateList(inv.eventDatesList).any { it >= now - 86_400_000L } }
        .sortedBy { inv -> parseDateList(inv.eventDatesList).filter { it >= now }.minOrNull() ?: Long.MAX_VALUE }
        .take(4)

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Good to see you", color = MaterialTheme.colorScheme.onSurface.copy(alpha = .62f), style = MaterialTheme.typography.bodyMedium)
                Text("Studio Overview", color = MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold)
                Text("Your business at a glance", color = MaterialTheme.colorScheme.onSurface.copy(alpha = .48f), style = MaterialTheme.typography.bodySmall)
            }
        }
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.Transparent)
            ) {
                Box(
                    modifier = Modifier.background(
                        Brush.linearGradient(listOf(Color(0xFF3A3020), Color(0xFF211D17), Color(0xFF171717)))
                    ).padding(20.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.AccountBalanceWallet, null, tint = Gold)
                            Spacer(Modifier.width(8.dp))
                            Text("TOTAL BUSINESS VALUE", color = Color(0xFFE9D99F), fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.3.sp)
                            Spacer(Modifier.weight(1f))
                            Icon(Icons.Default.AutoGraph, null, tint = Gold.copy(alpha = .8f))
                        }
                        Text(repository.formatCurrency(totalRevenue), color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.ExtraBold)
                        HorizontalDivider(color = Color.White.copy(alpha = .15f))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column {
                                Text("Received", color = Color.White.copy(alpha = .6f), fontSize = 11.sp)
                                Text(repository.formatCurrency(totalReceived), color = MutedGreen, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("Balance due", color = Color.White.copy(alpha = .6f), fontSize = 11.sp)
                                Text(repository.formatCurrency(totalUnreceived), color = Color(0xFFFFC36B), fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            }
                        }
                    }
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SummaryTile("Customers", customers.size.toString(), Icons.Default.PeopleAlt, Modifier.weight(1f), onOpenCustomers)
                SummaryTile("Invoices", invoices.size.toString(), Icons.Default.ReceiptLong, Modifier.weight(1f), onOpenPayments)
                SummaryTile("Events", upcomingEvents.size.toString(), Icons.Default.EventAvailable, Modifier.weight(1f), onOpenEvents)
            }
        }
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Quick actions", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                Spacer(Modifier.weight(1f))
                Text("SHORTCUTS", color = Gold, fontSize = 9.sp, letterSpacing = 1.2.sp, fontWeight = FontWeight.Bold)
            }
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ActionTile("New booking", Icons.Default.CalendarMonth, Modifier.weight(1f), onOpenBookings)
                    ActionTile("Add customer", Icons.Default.PersonAddAlt1, Modifier.weight(1f), onOpenCustomers)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ActionTile("Payments", Icons.Default.Payments, Modifier.weight(1f), onOpenPayments)
                    ActionTile("Expenses", Icons.Default.Receipt, Modifier.weight(1f), onOpenExpenses)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ActionTile("Events", Icons.Default.Event, Modifier.weight(1f), onOpenEvents)
                    ActionTile("Reports", Icons.Default.Insights, Modifier.weight(1f), onOpenReports)
                }
            }
        }
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Upcoming events", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                Spacer(Modifier.weight(1f))
                TextButton(onClick = onOpenEvents) { Text("View all", color = Gold) }
            }
        }
        if (upcomingEvents.isEmpty()) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), shape = RoundedCornerShape(18.dp)) {
                    Row(Modifier.fillMaxWidth().padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.EventNote, null, tint = Gold, modifier = Modifier.size(30.dp))
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text("No upcoming events", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.SemiBold)
                            Text("Your scheduled studio events will appear here.", color = MaterialTheme.colorScheme.onSurface.copy(alpha = .55f), fontSize = 12.sp)
                        }
                    }
                }
            }
        } else {
            items(upcomingEvents) { inv ->
                val customer = customers.find { it.id == inv.customerId }
                val nextDate = parseDateList(inv.eventDatesList).filter { it >= now }.minOrNull()
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(Modifier.padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier.size(44.dp).background(Color(0xFFD4AF37).copy(alpha = .13f), RoundedCornerShape(14.dp)),
                            contentAlignment = Alignment.Center
                        ) { Icon(Icons.Default.CameraAlt, null, tint = Gold) }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(customer?.name ?: "Customer", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                            Text(inv.serviceDescription, color = MaterialTheme.colorScheme.onSurface.copy(alpha = .58f), fontSize = 12.sp, maxLines = 1)
                            if (nextDate != null) Text(repository.formatDate(nextDate), color = Gold, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                        }
                        Icon(Icons.Default.ChevronRight, null, tint = MaterialTheme.colorScheme.onSurface.copy(alpha = .4f))
                    }
                }
            }
        }
        item {
            Text("SRUTHI STUDIO  •  Made for memorable moments", modifier = Modifier.fillMaxWidth().padding(top = 8.dp), color = MaterialTheme.colorScheme.onSurface.copy(alpha = .35f), fontSize = 10.sp)
        }
    }
}

@Composable
private fun SummaryTile(title: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = modifier, shape = RoundedCornerShape(17.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Icon(icon, null, tint = Gold, modifier = Modifier.size(20.dp))
            Text(value, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
            Text(title, color = MaterialTheme.colorScheme.onSurface.copy(alpha = .58f), fontSize = 10.sp, maxLines = 1)
        }
    }
}

@Composable
private fun ActionTile(title: String, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier, onClick: () -> Unit) {
    OutlinedCard(onClick = onClick, modifier = modifier, shape = RoundedCornerShape(16.dp), border = BorderStroke(1.dp, Brush.linearGradient(listOf(Gold.copy(alpha = .5f), MaterialTheme.colorScheme.outline.copy(alpha = .25f)))), colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 13.dp, vertical = 15.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = Gold, modifier = Modifier.size(21.dp))
            Spacer(Modifier.width(9.dp))
            Text(title, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
        }
    }
}
