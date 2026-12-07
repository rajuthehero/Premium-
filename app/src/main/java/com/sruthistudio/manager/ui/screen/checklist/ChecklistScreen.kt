package com.sruthistudio.manager.ui.screen.checklist

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.sruthistudio.manager.database.entity.ChecklistItem
import com.sruthistudio.manager.repository.Repository
import com.sruthistudio.manager.repository.rememberRepository
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChecklistScreen(
    onBack: () -> Unit = {},
    repository: Repository = rememberRepository()
) {
    val items by repository.checklistItemDao.getAllItems().collectAsState(initial = emptyList())
    var showAddDialog by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Pre-Shoot Checklist", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Back") }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddDialog = true }, containerColor = Color(0xFFD4AF37)) {
                Icon(Icons.Default.Add, "Add Item", tint = Color.Black)
            }
        }
    ) { paddingValues ->
        Column(modifier = Modifier.fillMaxSize().padding(paddingValues).padding(16.dp)) {
            Text("Tick items as you pack for the shoot", color = Color.Gray, modifier = Modifier.padding(bottom = 16.dp))
            
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (items.isEmpty()) {
                    item { Text("No checklist items. Add one to start!", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)) }
                } else {
                    items(items) { item ->
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Row(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(
                                    checked = item.isCompleted, 
                                    onCheckedChange = { isChecked ->
                                        scope.launch { repository.checklistItemDao.updateItem(item.copy(isCompleted = isChecked)) }
                                    },
                                    colors = CheckboxDefaults.colors(checkedColor = Color(0xFFD4AF37))
                                )
                                Text(item.itemName, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        var itemName by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Add Checklist Item") },
            text = { OutlinedTextField(value = itemName, onValueChange = { itemName = it }, label = { Text("Item Name (e.g., Camera)") }) },
            confirmButton = {
                TextButton(onClick = {
                    if (itemName.isNotBlank()) {
                        scope.launch {
                            repository.checklistItemDao.insertItem(ChecklistItem(itemName = itemName))
                            showAddDialog = false
                        }
                    }
                }) { Text("Add", color = Color(0xFFD4AF37)) }
            },
            dismissButton = { TextButton(onClick = { showAddDialog = false }) { Text("Cancel") } }
        )
    }
}
