package com.sruthistudio.manager.ui.screen.equipment

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.sruthistudio.manager.database.entity.Equipment
import com.sruthistudio.manager.repository.Repository
import com.sruthistudio.manager.repository.rememberRepository
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EquipmentScreen(
    onBack: () -> Unit = {},
    repository: Repository = rememberRepository()
) {
    var showAddDialog by remember { mutableStateOf(false) }
    var showCheckoutDialog by remember { mutableStateOf(false) }
    var showReturnDialog by remember { mutableStateOf(false) }
    var selectedEquipment by remember { mutableStateOf<Equipment?>(null) }

    // ✅ మల్టిపుల్ సెలెక్షన్ కోసం
    var isSelectionMode by remember { mutableStateOf(false) }
    var selectedIds by remember { mutableStateOf(setOf<Long>()) }
    val scope = rememberCoroutineScope()

    // ✅ డిజైన్ మరియు సార్టింగ్
    val rawEquipmentList by repository.equipmentDao.getAllEquipment().collectAsState(initial = emptyList())
    val equipmentList = rawEquipmentList.sortedWith(
        compareByDescending<Equipment> { it.checkedOutQuantity > 0 }.thenBy { it.name }
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    if (isSelectionMode) Text("${selectedIds.size} Selected", fontWeight = FontWeight.Bold)
                    else Text("Equipment", fontWeight = FontWeight.Bold) 
                },
                navigationIcon = {
                    if (isSelectionMode) {
                        IconButton(onClick = { isSelectionMode = false; selectedIds = emptySet() }) {
                            Icon(Icons.Default.Close, "Cancel Selection")
                        }
                    } else {
                        IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Back") }
                    }
                },
                actions = {
                    if (!isSelectionMode) {
                        IconButton(onClick = { isSelectionMode = true }) {
                            Icon(Icons.Default.Checklist, "Select Multiple")
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF0A0A0A), titleContentColor = Color(0xFFD4AF37), navigationIconContentColor = Color(0xFFD4AF37), actionIconContentColor = Color(0xFFD4AF37))
            )
        },
        containerColor = Color(0xFF0A0A0A),
        floatingActionButton = {
            if (!isSelectionMode) {
                FloatingActionButton(onClick = { showAddDialog = true }, containerColor = Color(0xFFD4AF37)) {
                    Icon(Icons.Default.Add, "Add Equipment", tint = Color.Black)
                }
            }
        },
        bottomBar = {
            if (isSelectionMode && selectedIds.isNotEmpty()) {
                BottomAppBar(containerColor = Color(0xFF1A1A1A)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                        Button(
                            onClick = {
                                scope.launch {
                                    val itemsToCheckout = rawEquipmentList.filter { selectedIds.contains(it.id) && it.availableQuantity > 0 }
                                    itemsToCheckout.forEach { item ->
                                        repository.equipmentDao.updateEquipment(
                                            item.copy(
                                                availableQuantity = item.availableQuantity - 1,
                                                checkedOutQuantity = item.checkedOutQuantity + 1
                                            )
                                        )
                                    }
                                    isSelectionMode = false
                                    selectedIds = emptySet()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD4AF37))
                        ) {
                            Icon(Icons.Default.ArrowForward, null, tint = Color.Black)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Checkout 1x", color = Color.Black, fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = {
                                scope.launch {
                                    val itemsToReturn = rawEquipmentList.filter { selectedIds.contains(it.id) && it.checkedOutQuantity > 0 }
                                    itemsToReturn.forEach { item ->
                                        repository.equipmentDao.updateEquipment(
                                            item.copy(
                                                availableQuantity = item.availableQuantity + 1,
                                                checkedOutQuantity = item.checkedOutQuantity - 1
                                            )
                                        )
                                    }
                                    isSelectionMode = false
                                    selectedIds = emptySet()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50))
                        ) {
                            Icon(Icons.Default.ArrowBack, null, tint = Color.White)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Return 1x", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            if (equipmentList.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No equipment found. Add some to get started.", color = Color.Gray)
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(equipmentList) { equipment ->
                        EquipmentRow(
                            equipment = equipment,
                            isSelectionMode = isSelectionMode,
                            isSelected = selectedIds.contains(equipment.id),
                            onSelectToggle = {
                                selectedIds = if (selectedIds.contains(equipment.id)) {
                                    selectedIds - equipment.id
                                } else {
                                    selectedIds + equipment.id
                                }
                            },
                            onCheckout = { selectedEquipment = equipment; showCheckoutDialog = true },
                            onReturn = { selectedEquipment = equipment; showReturnDialog = true }
                        )
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddEquipmentDialog(repository = repository, onDismiss = { showAddDialog = false })
    }
    if (showCheckoutDialog && selectedEquipment != null) {
        CheckoutDialog(equipment = selectedEquipment!!, repository = repository, onDismiss = { showCheckoutDialog = false; selectedEquipment = null })
    }
    if (showReturnDialog && selectedEquipment != null) {
        ReturnDialog(equipment = selectedEquipment!!, repository = repository, onDismiss = { showReturnDialog = false; selectedEquipment = null })
    }
}

@Composable
fun EquipmentRow(
    equipment: Equipment,
    isSelectionMode: Boolean,
    isSelected: Boolean,
    onSelectToggle: () -> Unit,
    onCheckout: () -> Unit,
    onReturn: () -> Unit
) {
    val isAvailable = equipment.availableQuantity > 0
    val isCheckedOut = equipment.checkedOutQuantity > 0

    Card(
        modifier = Modifier.fillMaxWidth().clickable { 
            if (isSelectionMode) onSelectToggle() 
        },
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(
            containerColor = when {
                isSelected -> Color(0xFFD4AF37).copy(alpha = 0.3f) // Selected Highlight
                isCheckedOut -> Color(0xFF2A1515) // Checked Out Highlight
                else -> Color(0xFF1A1A1A)
            }
        )
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (isSelectionMode) {
                Checkbox(
                    checked = isSelected,
                    onCheckedChange = { onSelectToggle() },
                    colors = CheckboxDefaults.colors(checkedColor = Color(0xFFD4AF37), uncheckedColor = Color.Gray)
                )
                Spacer(modifier = Modifier.width(4.dp))
            }
            
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = equipment.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "Category: ${equipment.category}",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.Gray
                )
                Row {
                    Text(
                        text = "Avail: ${equipment.availableQuantity} / ${equipment.quantity}",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isAvailable) Color(0xFF4CAF50) else Color(0xFFF44336)
                    )
                    if (isCheckedOut) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Out: ${equipment.checkedOutQuantity}",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFF44336),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
            
            if (!isSelectionMode) {
                Row {
                    IconButton(onClick = onCheckout, enabled = isAvailable) {
                        Icon(
                            imageVector = Icons.Default.ArrowForward,
                            contentDescription = "Checkout",
                            tint = if (isAvailable) Color(0xFFD4AF37) else Color.Gray
                        )
                    }
                    IconButton(onClick = onReturn, enabled = isCheckedOut) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Return",
                            tint = if (isCheckedOut) Color(0xFFD4AF37) else Color.Gray
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AddEquipmentDialog(
    repository: Repository,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("") }
    var quantity by remember { mutableStateOf("1") }
    var showError by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Equipment") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it; showError = false }, label = { Text("Name *") }, isError = showError && name.isBlank(), singleLine = true)
                OutlinedTextField(value = category, onValueChange = { category = it; showError = false }, label = { Text("Category *") }, isError = showError && category.isBlank(), singleLine = true)
                OutlinedTextField(value = quantity, onValueChange = { quantity = it }, label = { Text("Quantity") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
                if (showError) Text("Name and Category are required", color = MaterialTheme.colorScheme.error)
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (name.isBlank() || category.isBlank()) showError = true
                else {
                    scope.launch {
                        repository.equipmentDao.insertEquipment(
                            Equipment(name = name, category = category, quantity = quantity.toIntOrNull() ?: 1, availableQuantity = quantity.toIntOrNull() ?: 1, checkedOutQuantity = 0, damagedQuantity = 0, missingQuantity = 0, isSerialized = false, serialNumber = null, condition = "GOOD", notes = null)
                        )
                        onDismiss()
                    }
                }
            }) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
fun CheckoutDialog(
    equipment: Equipment,
    repository: Repository,
    onDismiss: () -> Unit
) {
    var quantity by remember { mutableStateOf("1") }
    val scope = rememberCoroutineScope()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Checkout Equipment") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Equipment: ${equipment.name}")
                Text("Available: ${equipment.availableQuantity}")
                OutlinedTextField(value = quantity, onValueChange = { quantity = it }, label = { Text("Quantity") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val qty = quantity.toIntOrNull() ?: 1
                if (qty > 0 && qty <= equipment.availableQuantity) {
                    scope.launch {
                        repository.equipmentDao.updateEquipment(
                            equipment.copy(availableQuantity = equipment.availableQuantity - qty, checkedOutQuantity = equipment.checkedOutQuantity + qty)
                        )
                        onDismiss()
                    }
                }
            }) { Text("Checkout") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
fun ReturnDialog(
    equipment: Equipment,
    repository: Repository,
    onDismiss: () -> Unit
) {
    var quantity by remember { mutableStateOf("1") }
    var isDamaged by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Return Equipment") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Equipment: ${equipment.name}")
                Text("Checked Out: ${equipment.checkedOutQuantity}")
                OutlinedTextField(value = quantity, onValueChange = { quantity = it }, label = { Text("Quantity") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = isDamaged, onCheckedChange = { isDamaged = it })
                    Text("Damaged?")
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val qty = quantity.toIntOrNull() ?: 1
                if (qty > 0 && qty <= equipment.checkedOutQuantity) {
                    scope.launch {
                        val newDamaged = if (isDamaged) equipment.damagedQuantity + qty else equipment.damagedQuantity
                        val newAvailable = if (isDamaged) equipment.availableQuantity else equipment.availableQuantity + qty
                        repository.equipmentDao.updateEquipment(
                            equipment.copy(checkedOutQuantity = equipment.checkedOutQuantity - qty, availableQuantity = newAvailable, damagedQuantity = newDamaged)
                        )
                        onDismiss()
                    }
                }
            }) { Text("Return") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
