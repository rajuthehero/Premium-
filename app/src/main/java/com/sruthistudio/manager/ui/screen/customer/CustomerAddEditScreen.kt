package com.sruthistudio.manager.ui.screen.customer

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.sruthistudio.manager.database.entity.Customer
import com.sruthistudio.manager.repository.Repository
import com.sruthistudio.manager.repository.rememberRepository
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomerAddEditScreen(
    customer: Customer? = null,
    repository: Repository = rememberRepository(),
    onSave: () -> Unit,
    onBack: () -> Unit
) {
    var name by remember { mutableStateOf(customer?.name ?: "") }
    var mobile by remember { mutableStateOf(customer?.mobileNumber ?: "") }
    var whatsapp by remember { mutableStateOf(customer?.whatsappNumber ?: "") }
    var address by remember { mutableStateOf(customer?.address ?: "") }
    var notes by remember { mutableStateOf(customer?.notes ?: "") }
    var showError by remember { mutableStateOf(false) }
    
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (customer == null) "Add Customer" else "Edit Customer") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it; showError = false },
                label = { Text("Name *") },
                modifier = Modifier.fillMaxWidth(),
                isError = showError && name.isBlank(),
                singleLine = true
            )
            if (showError && name.isBlank()) {
                Text("Name is required", color = MaterialTheme.colorScheme.error)
            }

            OutlinedTextField(
                value = mobile,
                onValueChange = { mobile = it; showError = false },
                label = { Text("Mobile Number *") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                isError = showError && mobile.isBlank(),
                singleLine = true
            )
            if (showError && mobile.isBlank()) {
                Text("Mobile number is required", color = MaterialTheme.colorScheme.error)
            }

            OutlinedTextField(
                value = whatsapp,
                onValueChange = { whatsapp = it },
                label = { Text("WhatsApp Number") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true
            )

            OutlinedTextField(
                value = address,
                onValueChange = { address = it },
                label = { Text("Address") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Notes") },
                modifier = Modifier.fillMaxWidth(),
                maxLines = 3
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    if (name.isBlank() || mobile.isBlank()) {
                        showError = true
                    } else {
                        scope.launch {
                            val newCustomer = customer?.copy(
                                name = name,
                                mobileNumber = mobile,
                                whatsappNumber = whatsapp.ifBlank { null },
                                address = address.ifBlank { null },
                                notes = notes.ifBlank { null }
                            ) ?: Customer(
                                name = name,
                                mobileNumber = mobile,
                                whatsappNumber = whatsapp.ifBlank { null },
                                address = address.ifBlank { null },
                                notes = notes.ifBlank { null }
                            )
                            
                            if (customer == null) {
                                repository.customerDao.insertCustomer(newCustomer)
                            } else {
                                repository.customerDao.updateCustomer(newCustomer)
                            }
                            onSave()
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (customer == null) "Save Customer" else "Update Customer")
            }
        }
    }
}
