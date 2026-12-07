
package com.sruthistudio.manager

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.ui.graphics.Brush
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.common.api.Scope
import com.google.api.services.drive.DriveScopes
import com.sruthistudio.manager.database.SruthiStudioDatabase
import com.sruthistudio.manager.ui.screen.booking.BookingCalendarScreen
import com.sruthistudio.manager.ui.screen.checklist.ChecklistScreen
import com.sruthistudio.manager.ui.screen.customer.CustomerListScreen
import com.sruthistudio.manager.ui.screen.dashboard.DashboardScreen
import com.sruthistudio.manager.ui.screen.equipment.EquipmentScreen
import com.sruthistudio.manager.ui.screen.event.EventListScreen
import com.sruthistudio.manager.ui.screen.expense.ExpenseScreen
import com.sruthistudio.manager.ui.screen.invoice.InvoiceScreen
import com.sruthistudio.manager.ui.screen.payment.PaymentScreen
import com.sruthistudio.manager.ui.screen.reports.ReportsScreen
import com.sruthistudio.manager.ui.screen.settings.SettingsScreen
import com.sruthistudio.manager.ui.screen.team.TeamScreen
import com.sruthistudio.manager.ui.theme.SruthiStudio
import com.sruthistudio.manager.util.BackupUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private lateinit var googleSignInClient: GoogleSignInClient
    private val RC_SIGN_IN = 9001

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Google Sign-In Setup
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestEmail()
            .requestScopes(Scope(DriveScopes.DRIVE_FILE))
            .build()

        googleSignInClient = GoogleSignIn.getClient(this, gso)

        setContent {
            SruthiStudio {
                var showSplash by remember { mutableStateOf(true) }

                LaunchedEffect(Unit) {
                    delay(2000)
                    showSplash = false
                }

                if (showSplash) {
                    SplashScreen()
                } else {
                    MainAppScreen()
                }
            }
        }
    }

    // Automatic Backup when app goes to background
    override fun onStop() {
        super.onStop()

        val account = GoogleSignIn.getLastSignedInAccount(this)

        if (account != null) {
            val db = SruthiStudioDatabase.getInstance(this)

            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val json = BackupUtils.exportData(db)
                    BackupUtils.uploadBackupToDrive(
                        this@MainActivity,
                        account,
                        json
                    )
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
    }
}

@Composable
fun SplashScreen() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0A0A0A)),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Image(
                painter = painterResource(id = R.drawable.ic_launcher_studio),
                contentDescription = "Logo",
                modifier = Modifier.size(120.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                "Sruthi Photo Studio",
                color = Color(0xFFD4AF37),
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                "Capturing Memories...",
                color = Color.White.copy(alpha = 0.7f),
                fontSize = 14.sp
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppScreen() {
    var selectedTab by remember { mutableIntStateOf(0) }
    var activeScreen by remember { mutableStateOf("main") }
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    BackHandler(enabled = activeScreen != "main") { activeScreen = "main" }

    when (activeScreen) {
        "expenses" -> { ExpenseScreen(onBack = { activeScreen = "main" }); return }
        "events" -> { EventListScreen(); return }
        "reports" -> { ReportsScreen(); return }
        "settings" -> { SettingsScreen(); return }
        "checklist" -> { ChecklistScreen(onBack = { activeScreen = "main" }); return }
        "team" -> { TeamScreen(onBack = { activeScreen = "main" }); return }
        "equipment" -> { EquipmentScreen(onBack = { activeScreen = "main" }); return }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = MaterialTheme.colorScheme.surface,
                modifier = Modifier.width(304.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth()
                        .background(Brush.verticalGradient(listOf(Color(0xFF292319), Color(0xFF151515))))
                        .padding(22.dp)
                ) {
                    Box(
                        modifier = Modifier.size(58.dp).background(Color(0xFFD4AF37), RoundedCornerShape(18.dp)),
                        contentAlignment = Alignment.Center
                    ) { Icon(Icons.Default.CameraAlt, null, tint = Color(0xFF17130A), modifier = Modifier.size(34.dp)) }
                    Spacer(Modifier.height(14.dp))
                    Text("SRUTHI STUDIO", color = Color(0xFFF1D78A), fontWeight = FontWeight.ExtraBold, letterSpacing = 2.sp)
                    Text("Studio management suite", color = Color.White.copy(alpha = .65f), style = MaterialTheme.typography.bodySmall)
                }
                Spacer(Modifier.height(8.dp))
                Text("WORKSPACE", modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp), color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelSmall, letterSpacing = 1.5.sp)
                DrawerItem("Equipment", Icons.Default.CameraAlt) { activeScreen = "equipment"; scope.launch { drawerState.close() } }
                DrawerItem("Expenses", Icons.Default.TrendingDown) { activeScreen = "expenses"; scope.launch { drawerState.close() } }
                DrawerItem("Events & Reminders", Icons.Default.Event) { activeScreen = "events"; scope.launch { drawerState.close() } }
                DrawerItem("Reports & Analytics", Icons.Default.Insights) { activeScreen = "reports"; scope.launch { drawerState.close() } }
                DrawerItem("Equipment Checklist", Icons.Default.Checklist) { activeScreen = "checklist"; scope.launch { drawerState.close() } }
                DrawerItem("Team Members", Icons.Default.Groups) { activeScreen = "team"; scope.launch { drawerState.close() } }
                HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp, horizontal = 16.dp), color = MaterialTheme.colorScheme.outline.copy(alpha = .25f))
                DrawerItem("Settings & Backup", Icons.Default.Settings) { activeScreen = "settings"; scope.launch { drawerState.close() } }
                Spacer(Modifier.height(18.dp))
                Text("Offline-first • Your studio data stays on this device", modifier = Modifier.padding(horizontal = 20.dp), color = MaterialTheme.colorScheme.onSurface.copy(alpha = .48f), style = MaterialTheme.typography.labelSmall)
            }
        }
    ) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                CenterAlignedTopAppBar(
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Box(
                                modifier = Modifier.size(34.dp).background(Color(0xFFD4AF37), RoundedCornerShape(11.dp)),
                                contentAlignment = Alignment.Center
                            ) { Icon(Icons.Default.CameraAlt, null, tint = Color(0xFF17130A), modifier = Modifier.size(21.dp)) }
                            Column {
                                Text("SRUTHI STUDIO", fontWeight = FontWeight.ExtraBold, letterSpacing = 1.2.sp, fontSize = 15.sp)
                                Text("PHOTO • EVENTS • MANAGEMENT", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = .55f), fontSize = 8.sp, letterSpacing = 1.sp)
                            }
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(Icons.Default.Menu, "Open menu", tint = MaterialTheme.colorScheme.primary)
                        }
                    },
                    actions = {
                        IconButton(onClick = { activeScreen = "settings" }) {
                            Icon(Icons.Default.Settings, "Settings", tint = MaterialTheme.colorScheme.onSurface.copy(alpha = .8f))
                        }
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = MaterialTheme.colorScheme.background)
                )
            },
            bottomBar = {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    tonalElevation = 8.dp
                ) {
                    val tabs = listOf(
                        Triple("Home", Icons.Default.SpaceDashboard, 0),
                        Triple("Clients", Icons.Default.PeopleAlt, 1),
                        Triple("Bookings", Icons.Default.CalendarMonth, 2),
                        Triple("Payments", Icons.Default.Payments, 3),
                        Triple("Invoices", Icons.Default.ReceiptLong, 4)
                    )
                    tabs.forEach { (label, icon, index) ->
                        NavigationBarItem(
                            selected = selectedTab == index,
                            onClick = { selectedTab = index },
                            icon = { Icon(icon, contentDescription = label) },
                            label = { Text(label, maxLines = 1, fontSize = 10.sp) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Color(0xFF17130A),
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.primary,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurface.copy(alpha = .55f),
                                unselectedTextColor = MaterialTheme.colorScheme.onSurface.copy(alpha = .55f)
                            )
                        )
                    }
                }
            }
        ) { paddingValues ->
            Box(modifier = Modifier.fillMaxSize().padding(paddingValues)) {
                when (selectedTab) {
                    0 -> DashboardScreen(
                        onOpenBookings = { selectedTab = 2 },
                        onOpenCustomers = { selectedTab = 1 },
                        onOpenPayments = { selectedTab = 3 },
                        onOpenExpenses = { activeScreen = "expenses" },
                        onOpenEvents = { activeScreen = "events" },
                        onOpenReports = { activeScreen = "reports" }
                    )
                    1 -> CustomerListScreen()
                    2 -> BookingCalendarScreen()
                    3 -> PaymentScreen()
                    4 -> InvoiceScreen()
                }
            }
        }
    }
}

@Composable
fun DrawerItem(label: String, icon: ImageVector, onClick: () -> Unit) {
    NavigationDrawerItem(
        icon = { Icon(icon, null) },
        label = { Text(label, fontWeight = FontWeight.Medium) },
        selected = false,
        onClick = onClick,
        modifier = Modifier.padding(horizontal = 12.dp, vertical = 3.dp),
        colors = NavigationDrawerItemDefaults.colors(
            unselectedContainerColor = Color.Transparent,
            unselectedIconColor = MaterialTheme.colorScheme.primary,
            unselectedTextColor = MaterialTheme.colorScheme.onSurface
        )
    )
}
