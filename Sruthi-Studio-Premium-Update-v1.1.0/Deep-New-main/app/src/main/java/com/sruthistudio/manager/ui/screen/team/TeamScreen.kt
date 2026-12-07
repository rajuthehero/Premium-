package com.sruthistudio.manager.ui.screen.team

import android.content.Intent
import android.net.Uri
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.sruthistudio.manager.database.entity.TeamMember
import com.sruthistudio.manager.repository.Repository
import com.sruthistudio.manager.repository.rememberRepository
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TeamScreen(onBack: () -> Unit = {}, repository: Repository = rememberRepository()) {
    val members by repository.teamMemberDao.getAllMembers().collectAsState(initial = emptyList())
    var showAddDialog by remember { mutableStateOf(false) }
    var memberToEdit by remember { mutableStateOf<TeamMember?>(null) }
    var memberToDelete by remember { mutableStateOf<TeamMember?>(null) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Team Members", fontWeight = FontWeight.Bold) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Back") } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF0A0A0A), titleContentColor = Color(0xFFD4AF37), navigationIconContentColor = Color(0xFFD4AF37))
            )
        },
        containerColor = Color(0xFF0A0A0A),
        floatingActionButton = {
            FloatingActionButton(onClick = { memberToEdit = null; showAddDialog = true }, containerColor = Color(0xFFD4AF37)) {
                Icon(Icons.Default.Add, "Add", tint = Color.Black)
            }
        }
    ) { paddingValues ->
        LazyColumn(modifier = Modifier.fillMaxSize().padding(paddingValues).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (members.isEmpty()) {
                item { Text("No team members. Add one!", color = Color.Gray) }
            } else {
                items(members) { member ->
                    Card(shape = RoundedCornerShape(10.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1A1A))) {
                        Column(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
                            Text(member.name, color = Color(0xFFD4AF37), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                            Text(member.role, color = Color.White, style = MaterialTheme.typography.bodySmall)
                            Text(member.phone, color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                                IconButton(onClick = {
                                    val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${member.phone}"))
                                    context.startActivity(intent)
                                }) { Icon(Icons.Default.Call, "Call", tint = Color(0xFF4CAF50)) }

                                IconButton(onClick = {
                                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("sms:${member.phone}"))
                                    context.startActivity(intent)
                                }) { Icon(Icons.Default.Message, "SMS", tint = Color(0xFF2196F3)) }

                                IconButton(onClick = { memberToEdit = member; showAddDialog = true }) {
                                    Icon(Icons.Default.Edit, "Edit", tint = Color(0xFFD4AF37))
                                }
                                IconButton(onClick = { memberToDelete = member }) {
                                    Icon(Icons.Default.Delete, "Delete", tint = Color.Red)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddTeamMemberDialog(repository, memberToEdit) { showAddDialog = false; memberToEdit = null }
    }

    if (memberToDelete != null) {
        AlertDialog(
            onDismissRequest = { memberToDelete = null },
            title = { Text("Delete?") },
            text = { Text("${memberToDelete!!.name} ని తొలగించాలా?") },
            confirmButton = {
                TextButton(onClick = {
                    scope.launch { repository.teamMemberDao.deleteMember(memberToDelete!!); memberToDelete = null }
                }) { Text("Delete", color = Color.Red) }
            },
            dismissButton = { TextButton(onClick = { memberToDelete = null }) { Text("Cancel") } }
        )
    }
}

@Composable
fun AddTeamMemberDialog(repository: Repository, memberToEdit: TeamMember?, onDismiss: () -> Unit) {
    var name by remember { mutableStateOf(memberToEdit?.name ?: "") }
    var role by remember { mutableStateOf(memberToEdit?.role ?: "Photographer") }
    var phone by remember { mutableStateOf(memberToEdit?.phone ?: "") }
    var showError by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (memberToEdit == null) "Add Team Member" else "Edit Team Member") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it; showError = false }, label = { Text("Name *") }, isError = showError && name.isBlank())
                Text("Role:", style = MaterialTheme.typography.labelSmall)
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    listOf("Photographer", "Videographer", "Drone", "Helper").forEach { r ->
                        FilterChip(selected = role == r, onClick = { role = r }, label = { Text(r, style = MaterialTheme.typography.labelSmall) })
                    }
                }
                OutlinedTextField(value = phone, onValueChange = { phone = it; showError = false }, label = { Text("Phone *") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), isError = showError && phone.isBlank())
                if (showError) Text("Fill all fields", color = Color.Red, style = MaterialTheme.typography.labelSmall)
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (name.isBlank() || phone.isBlank()) showError = true
                else {
                    scope.launch {
                        if (memberToEdit == null) {
                            repository.teamMemberDao.insertMember(TeamMember(name = name, role = role, phone = phone))
                        } else {
                            repository.teamMemberDao.updateMember(memberToEdit.copy(name = name, role = role, phone = phone))
                        }
                        onDismiss()
                    }
                }
            }) { Text("Save", color = Color(0xFFD4AF37)) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
