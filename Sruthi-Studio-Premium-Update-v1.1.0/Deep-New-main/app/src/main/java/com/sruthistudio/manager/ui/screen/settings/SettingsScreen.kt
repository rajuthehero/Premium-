
package com.sruthistudio.manager.ui.screen.settings

import android.content.Context
import android.net.Uri
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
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
import com.sruthistudio.manager.util.BackupScheduler
import com.sruthistudio.manager.util.BackupUtils
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen() {

    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val db = remember {
        SruthiStudioDatabase.getInstance(context)
    }

    val backupPrefs = remember {
        context.getSharedPreferences(
            "backup_status",
            Context.MODE_PRIVATE
        )
    }

    var isProcessing by remember {
        mutableStateOf(false)
    }

    var showRestoreConfirm by remember {
        mutableStateOf(false)
    }

    var pendingRestoreUri by remember {
        mutableStateOf<Uri?>(null)
    }

    var currentAccount by remember {
        mutableStateOf<GoogleSignInAccount?>(null)
    }

    var googleSignInClient by remember {
        mutableStateOf<GoogleSignInClient?>(null)
    }

    // Google Login Debug Status
    var loginDebugMessage by remember {
        mutableStateOf("Google Login is ready.")
    }

    var lastBackupTime by remember {
        mutableLongStateOf(
            backupPrefs.getLong("last_backup_time", 0L)
        )
    }

    var backupSuccess by remember {
        mutableStateOf(
            backupPrefs.getBoolean("last_backup_success", false)
        )
    }

    val dateFormat = remember {
        SimpleDateFormat(
            "dd MMM yyyy, hh:mm a",
            Locale.getDefault()
        )
    }

    // ------------------------------------------
    // REFRESH BACKUP STATUS
    // ------------------------------------------

    fun refreshBackupStatus() {

        lastBackupTime = backupPrefs.getLong(
            "last_backup_time",
            0L
        )

        backupSuccess = backupPrefs.getBoolean(
            "last_backup_success",
            false
        )
    }

    // ------------------------------------------
    // GOOGLE SIGN-IN SETUP
    // ------------------------------------------

    LaunchedEffect(Unit) {

        try {

            val gso = GoogleSignInOptions.Builder(
                GoogleSignInOptions.DEFAULT_SIGN_IN
            )
                .requestEmail()
                .requestScopes(
                    Scope(DriveScopes.DRIVE_FILE)
                )
                .build()

            googleSignInClient =
                GoogleSignIn.getClient(context, gso)

            currentAccount =
                GoogleSignIn.getLastSignedInAccount(context)

            if (currentAccount != null) {

                loginDebugMessage =
                    "Previously connected: ${currentAccount?.email}"

                BackupScheduler.schedule(context)

            } else {

                loginDebugMessage =
                    "Google Login is ready."
            }

            refreshBackupStatus()

        } catch (e: Exception) {

            loginDebugMessage =
                "Google Setup Error: ${e.message}"

            Log.e(
                "SruthiStudioLogin",
                "Google Sign-In Setup Failed",
                e
            )

            Toast.makeText(
                context,
                loginDebugMessage,
                Toast.LENGTH_LONG
            ).show()
        }
    }

    // ------------------------------------------
    // GOOGLE SIGN-IN RESULT HANDLER
    // ------------------------------------------

    val signInLauncher =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.StartActivityForResult()
        ) { result ->

            loginDebugMessage =
                "Google response received. Result: ${result.resultCode}"

            Log.d(
                "SruthiStudioLogin",
                "Google result code: ${result.resultCode}"
            )

            val resultData = result.data

            if (resultData == null) {

                loginDebugMessage =
                    "No Google response received. Result: ${result.resultCode}"

                Log.e(
                    "SruthiStudioLogin",
                    loginDebugMessage
                )

                Toast.makeText(
                    context,
                    loginDebugMessage,
                    Toast.LENGTH_LONG
                ).show()

            } else {

                try {

                    val task =
                        GoogleSignIn.getSignedInAccountFromIntent(
                            resultData
                        )

                    val account =
                        task.getResult(ApiException::class.java)

                    currentAccount = account

                    loginDebugMessage =
                        "LOGIN SUCCESS: ${account.email}"

                    Log.d(
                        "SruthiStudioLogin",
                        loginDebugMessage
                    )

                    BackupScheduler.schedule(context)
                    BackupScheduler.backupNow(context)

                    Toast.makeText(
                        context,
                        "Google Account Connected: ${account.email}",
                        Toast.LENGTH_LONG
                    ).show()

                    refreshBackupStatus()

                } catch (e: ApiException) {

                    val errorMessage = when (e.statusCode) {

                        10 -> {
                            "DEVELOPER_ERROR: Check OAuth SHA-1 and Package Name."
                        }

                        12500 -> {
                            "SIGN_IN_FAILED: Check Google OAuth configuration."
                        }

                        12501 -> {
                            "SIGN_IN_CANCELLED: Login was cancelled."
                        }

                        12502 -> {
                            "SIGN_IN_IN_PROGRESS: Login already running."
                        }

                        else -> {
                            "Google Login Failed. Error Code: ${e.statusCode}. ${e.message}"
                        }
                    }

                    loginDebugMessage =
                        "LOGIN FAILED\n$errorMessage"

                    Log.e(
                        "SruthiStudioLogin",
                        errorMessage,
                        e
                    )

                    Toast.makeText(
                        context,
                        errorMessage,
                        Toast.LENGTH_LONG
                    ).show()

                } catch (e: Exception) {

                    loginDebugMessage =
                        "LOGIN ERROR: ${e.message}"

                    Log.e(
                        "SruthiStudioLogin",
                        "Google Login Error",
                        e
                    )

                    Toast.makeText(
                        context,
                        loginDebugMessage,
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }

    // ------------------------------------------
    // LOCAL BACKUP EXPORT
    // ------------------------------------------

    val saveLauncher =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.CreateDocument(
                "application/json"
            )
        ) { uri: Uri? ->

            if (uri != null) {

                scope.launch {

                    isProcessing = true

                    try {

                        val json = BackupUtils.exportData(db)

                        val output =
                            context.contentResolver.openOutputStream(uri)

                        checkNotNull(output) {
                            "Unable to open backup file"
                        }.use {

                            it.write(
                                json.toByteArray(Charsets.UTF_8)
                            )
                        }

                        Toast.makeText(
                            context,
                            "Local backup saved successfully!",
                            Toast.LENGTH_LONG
                        ).show()

                    } catch (e: Exception) {

                        Toast.makeText(
                            context,
                            "Export failed: ${e.message}",
                            Toast.LENGTH_LONG
                        ).show()

                    } finally {

                        isProcessing = false
                    }
                }
            }
        }

    // ------------------------------------------
    // LOCAL BACKUP RESTORE
    // ------------------------------------------

    val openLauncher =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.OpenDocument()
        ) { uri: Uri? ->

            if (uri != null) {

                pendingRestoreUri = uri
                showRestoreConfirm = true
            }
        }

    // ------------------------------------------
    // SETTINGS SCREEN UI
    // ------------------------------------------

    Scaffold(

        topBar = {

            TopAppBar(

                title = {

                    Text(
                        "Settings",
                        fontWeight = FontWeight.Bold
                    )
                },

                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF0A0A0A),
                    titleContentColor = Color(0xFFD4AF37)
                )
            )
        },

        containerColor = Color(0xFF0A0A0A)

    ) { paddingValues ->

        Column(

            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),

            verticalArrangement = Arrangement.spacedBy(16.dp)

        ) {

            // ======================================
            // GOOGLE DRIVE BACKUP
            // ======================================

            Text(
                "☁️ Google Drive Backup",
                style = MaterialTheme.typography.headlineSmall,
                color = Color(0xFFD4AF37),
                fontWeight = FontWeight.Bold
            )

            Card(

                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFF1A1A1A)
                ),

                shape = RoundedCornerShape(12.dp)

            ) {

                Column(
                    modifier = Modifier.padding(16.dp)
                ) {

                    // ----------------------------------
                    // NOT CONNECTED
                    // ----------------------------------

                    if (currentAccount == null) {

                        Icon(
                            Icons.Default.CloudQueue,
                            contentDescription = null,
                            tint = Color(0xFFD4AF37),
                            modifier = Modifier.size(36.dp)
                        )

                        Spacer(Modifier.height(8.dp))

                        Text(
                            "Google Drive Backup",
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            "Sign in to enable automatic cloud backup.",
                            color = Color.Gray,
                            fontSize = 12.sp
                        )

                        Spacer(Modifier.height(12.dp))

                        Button(

                            onClick = {

                                val client = googleSignInClient

                                if (client != null) {

                                    loginDebugMessage =
                                        "Opening Google Account chooser..."

                                    signInLauncher.launch(
                                        client.signInIntent
                                    )

                                } else {

                                    loginDebugMessage =
                                        "Google Sign-In is still initializing."

                                    Toast.makeText(
                                        context,
                                        loginDebugMessage,
                                        Toast.LENGTH_LONG
                                    ).show()
                                }
                            },

                            modifier = Modifier.fillMaxWidth(),

                            enabled = googleSignInClient != null &&
                                    !isProcessing,

                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFFD4AF37)
                            )

                        ) {

                            Icon(
                                Icons.Default.Login,
                                contentDescription = null,
                                tint = Color.Black
                            )

                            Spacer(Modifier.width(8.dp))

                            Text(
                                "Sign in with Google",
                                color = Color.Black,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        // GOOGLE LOGIN DEBUG MESSAGE

                        Spacer(Modifier.height(12.dp))

                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = Color(0xFF252525)
                            ),
                            shape = RoundedCornerShape(8.dp)
                        ) {

                            Text(
                                text = loginDebugMessage,
                                color = Color(0xFFFFD54F),
                                fontSize = 12.sp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp)
                            )
                        }

                    } else {

                        // ----------------------------------
                        // ACCOUNT CONNECTED
                        // ----------------------------------

                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {

                            Icon(
                                Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = Color(0xFF4CAF50),
                                modifier = Modifier.size(30.dp)
                            )

                            Spacer(Modifier.width(12.dp))

                            Column(
                                modifier = Modifier.weight(1f)
                            ) {

                                Text(
                                    "Google Account Connected",
                                    color = Color(0xFF4CAF50),
                                    fontWeight = FontWeight.Bold
                                )

                                Text(
                                    currentAccount?.email ?: "",
                                    color = Color.White,
                                    fontSize = 11.sp
                                )
                            }
                        }

                        Spacer(Modifier.height(16.dp))

                        // ----------------------------------
                        // AUTOMATIC BACKUP STATUS
                        // ----------------------------------

                        Card(

                            colors = CardDefaults.cardColors(
                                containerColor = Color(0xFF252525)
                            ),

                            shape = RoundedCornerShape(8.dp)

                        ) {

                            Column(

                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp)

                            ) {

                                Row(
                                    verticalAlignment = Alignment.CenterVertically
                                ) {

                                    Icon(
                                        Icons.Default.CloudSync,
                                        contentDescription = null,
                                        tint = Color(0xFF4CAF50)
                                    )

                                    Spacer(Modifier.width(8.dp))

                                    Text(
                                        "Automatic Backup Enabled",
                                        color = Color(0xFF4CAF50),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp
                                    )
                                }

                                Spacer(Modifier.height(8.dp))

                                Text(
                                    "• Backup when app moves to background",
                                    color = Color.LightGray,
                                    fontSize = 11.sp
                                )

                                Text(
                                    "• Scheduled backup every 12 hours",
                                    color = Color.LightGray,
                                    fontSize = 11.sp
                                )

                                Text(
                                    "• Requires internet connection",
                                    color = Color.LightGray,
                                    fontSize = 11.sp
                                )

                                Spacer(Modifier.height(10.dp))

                                HorizontalDivider(
                                    color = Color.DarkGray
                                )

                                Spacer(Modifier.height(10.dp))

                                Text(
                                    "Last Successful Backup",
                                    color = Color.Gray,
                                    fontSize = 11.sp
                                )

                                Spacer(Modifier.height(4.dp))

                                Text(

                                    text = if (lastBackupTime > 0L) {

                                        dateFormat.format(
                                            Date(lastBackupTime)
                                        )

                                    } else {

                                        "No successful backup yet"
                                    },

                                    color = if (backupSuccess) {
                                        Color(0xFF4CAF50)
                                    } else {
                                        Color.White
                                    },

                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                            }
                        }

                        Spacer(Modifier.height(12.dp))

                        // ----------------------------------
                        // MANUAL UPLOAD AND RESTORE
                        // ----------------------------------

                        Row(

                            horizontalArrangement =
                                Arrangement.spacedBy(8.dp)

                        ) {

                            // UPLOAD BUTTON

                            Button(

                                onClick = {

                                    scope.launch {

                                        isProcessing = true

                                        try {

                                            val account =
                                                currentAccount
                                                    ?: error("Sign in again")

                                            val json =
                                                BackupUtils.exportData(db)

                                            val success =
                                                BackupUtils.uploadBackupToDrive(
                                                    context,
                                                    account,
                                                    json
                                                )

                                            if (success) {

                                                backupPrefs.edit()
                                                    .putLong(
                                                        "last_backup_time",
                                                        System.currentTimeMillis()
                                                    )
                                                    .putBoolean(
                                                        "last_backup_success",
                                                        true
                                                    )
                                                    .apply()

                                                refreshBackupStatus()
                                            }

                                            Toast.makeText(

                                                context,

                                                if (success) {

                                                    "Backup uploaded successfully!"

                                                } else {

                                                    "Upload failed. Check internet and Google permissions."
                                                },

                                                Toast.LENGTH_LONG

                                            ).show()

                                        } catch (e: Exception) {

                                            Toast.makeText(
                                                context,
                                                "Upload error: ${e.message}",
                                                Toast.LENGTH_LONG
                                            ).show()

                                        } finally {

                                            isProcessing = false
                                        }
                                    }
                                },

                                modifier = Modifier.weight(1f),

                                enabled = !isProcessing,

                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFF4CAF50)
                                )

                            ) {

                                Icon(
                                    Icons.Default.CloudUpload,
                                    contentDescription = null
                                )

                                Spacer(Modifier.width(4.dp))

                                Text(
                                    "Upload",
                                    fontSize = 12.sp
                                )
                            }

                            // RESTORE BUTTON

                            Button(

                                onClick = {

                                    scope.launch {

                                        isProcessing = true

                                        try {

                                            val account =
                                                currentAccount
                                                    ?: error("Sign in again")

                                            val json =
                                                BackupUtils.downloadBackupFromDrive(
                                                    context,
                                                    account
                                                )

                                            if (json != null) {

                                                val result =
                                                    BackupUtils.importData(
                                                        db,
                                                        json
                                                    )

                                                if (result.isSuccess) {

                                                    Toast.makeText(
                                                        context,
                                                        "Restore successful! Restart app.",
                                                        Toast.LENGTH_LONG
                                                    ).show()

                                                } else {

                                                    Toast.makeText(
                                                        context,
                                                        "Restore failed: ${result.exceptionOrNull()?.message}",
                                                        Toast.LENGTH_LONG
                                                    ).show()
                                                }

                                            } else {

                                                Toast.makeText(
                                                    context,
                                                    "No backup found in Drive",
                                                    Toast.LENGTH_LONG
                                                ).show()
                                            }

                                        } catch (e: Exception) {

                                            Toast.makeText(
                                                context,
                                                "Restore error: ${e.message}",
                                                Toast.LENGTH_LONG
                                            ).show()

                                        } finally {

                                            isProcessing = false
                                        }
                                    }
                                },

                                modifier = Modifier.weight(1f),

                                enabled = !isProcessing,

                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFF2196F3)
                                )

                            ) {

                                Icon(
                                    Icons.Default.CloudDownload,
                                    contentDescription = null
                                )

                                Spacer(Modifier.width(4.dp))

                                Text(
                                    "Restore",
                                    fontSize = 12.sp
                                )
                            }
                        }

                        // ----------------------------------
                        // SIGN OUT
                        // ----------------------------------

                        TextButton(

                            onClick = {

                                BackupScheduler.cancel(context)

                                googleSignInClient
                                    ?.signOut()
                                    ?.addOnCompleteListener {

                                        currentAccount = null

                                        loginDebugMessage =
                                            "Signed out from Google."

                                        Toast.makeText(
                                            context,
                                            "Signed out. Auto-Backup stopped.",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                            },

                            enabled = !isProcessing

                        ) {

                            Icon(
                                Icons.Default.Logout,
                                contentDescription = null,
                                tint = Color.Gray
                            )

                            Spacer(Modifier.width(6.dp))

                            Text(
                                "Sign Out",
                                color = Color.Gray,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }

            // ======================================
            // LOCAL BACKUP SECTION
            // ======================================

            Text(
                "📁 Local Backup (File)",
                style = MaterialTheme.typography.headlineSmall,
                color = Color(0xFFD4AF37),
                fontWeight = FontWeight.Bold
            )

            Text(
                "Save your studio data to phone storage or PC",
                color = Color.Gray,
                fontSize = 12.sp
            )

            // --------------------------------------
            // EXPORT TO FILE
            // --------------------------------------

            Card(

                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFF1A1A1A)
                ),

                shape = RoundedCornerShape(12.dp)

            ) {

                Column(
                    modifier = Modifier.padding(16.dp)
                ) {

                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        Icon(
                            Icons.Default.Save,
                            contentDescription = null,
                            tint = Color(0xFF4CAF50),
                            modifier = Modifier.size(28.dp)
                        )

                        Spacer(Modifier.width(12.dp))

                        Column {

                            Text(
                                "Export to File",
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                "Save all data to a JSON file",
                                color = Color.Gray,
                                fontSize = 11.sp
                            )
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    Button(

                        onClick = {

                            saveLauncher.launch(
                                "sruthi_backup_${
                                    SimpleDateFormat(
                                        "ddMMMyyyy_HHmm",
                                        Locale.getDefault()
                                    ).format(Date())
                                }.json"
                            )
                        },

                        modifier = Modifier.fillMaxWidth(),

                        enabled = !isProcessing,

                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF4CAF50)
                        )

                    ) {

                        Icon(
                            Icons.Default.Save,
                            contentDescription = null
                        )

                        Spacer(Modifier.width(8.dp))

                        Text("Export Data")
                    }
                }
            }

            // --------------------------------------
            // RESTORE FROM FILE
            // --------------------------------------

            Card(

                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFF1A1A1A)
                ),

                shape = RoundedCornerShape(12.dp)

            ) {

                Column(
                    modifier = Modifier.padding(16.dp)
                ) {

                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        Icon(
                            Icons.Default.Restore,
                            contentDescription = null,
                            tint = Color(0xFFF44336),
                            modifier = Modifier.size(28.dp)
                        )

                        Spacer(Modifier.width(12.dp))

                        Column {

                            Text(
                                "Restore from File",
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                "Load data from a JSON backup file",
                                color = Color.Gray,
                                fontSize = 11.sp
                            )
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    Button(

                        onClick = {

                            openLauncher.launch(
                                arrayOf(
                                    "application/json",
                                    "text/plain",
                                    "*/*"
                                )
                            )
                        },

                        modifier = Modifier.fillMaxWidth(),

                        enabled = !isProcessing,

                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFF44336)
                        )

                    ) {

                        Icon(
                            Icons.Default.Restore,
                            contentDescription = null
                        )

                        Spacer(Modifier.width(8.dp))

                        Text("Restore Data")
                    }
                }
            }

            // ======================================
            // BACKUP INFORMATION
            // ======================================

            Card(

                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFF1A1A1A)
                ),

                shape = RoundedCornerShape(8.dp)

            ) {

                Column(
                    modifier = Modifier.padding(12.dp)
                ) {

                    Text(
                        "📌 Backup Information",
                        color = Color(0xFFD4AF37),
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )

                    Spacer(Modifier.height(6.dp))

                    Text(
                        "• Google Drive backup runs in the background.",
                        color = Color.Gray,
                        fontSize = 11.sp
                    )

                    Text(
                        "• Scheduled backup interval: 12 hours.",
                        color = Color.Gray,
                        fontSize = 11.sp
                    )

                    Text(
                        "• Internet connection is required.",
                        color = Color.Gray,
                        fontSize = 11.sp
                    )

                    Text(
                        "• Local backup can be saved to phone or PC.",
                        color = Color.Gray,
                        fontSize = 11.sp
                    )

                    Text(
                        "• Restore replaces existing database data.",
                        color = Color(0xFFF44336),
                        fontSize = 11.sp
                    )
                }
            }

            // --------------------------------------
            // PROCESSING INDICATOR
            // --------------------------------------

            if (isProcessing) {

                Row(

                    modifier = Modifier.fillMaxWidth(),

                    horizontalArrangement = Arrangement.Center

                ) {

                    CircularProgressIndicator(
                        color = Color(0xFFD4AF37)
                    )
                }
            }

            Spacer(Modifier.height(24.dp))

            Text(
                "Sruthi Studio | App Version 1.0.0",
                style = MaterialTheme.typography.bodySmall,
                color = Color.Gray
            )
        }
    }

    // ==========================================
    // RESTORE CONFIRMATION DIALOG
    // ==========================================

    if (showRestoreConfirm && pendingRestoreUri != null) {

        AlertDialog(

            onDismissRequest = {

                showRestoreConfirm = false
                pendingRestoreUri = null
            },

            title = {
                Text("⚠️ Confirm Restore")
            },

            text = {

                Text(
                    "This will DELETE all current data and replace it with the backup file. Continue?"
                )
            },

            confirmButton = {

                TextButton(

                    onClick = {

                        val uri =
                            pendingRestoreUri ?: return@TextButton

                        showRestoreConfirm = false

                        scope.launch {

                            isProcessing = true

                            try {

                                val json =
                                    context.contentResolver
                                        .openInputStream(uri)
                                        ?.bufferedReader()
                                        ?.use { it.readText() }
                                        ?: error(
                                            "Unable to read backup file"
                                        )

                                val result =
                                    BackupUtils.importData(db, json)

                                if (result.isSuccess) {

                                    Toast.makeText(
                                        context,
                                        "Restore successful! Restart app.",
                                        Toast.LENGTH_LONG
                                    ).show()

                                } else {

                                    Toast.makeText(
                                        context,
                                        "Restore failed: ${result.exceptionOrNull()?.message}",
                                        Toast.LENGTH_LONG
                                    ).show()
                                }

                            } catch (e: Exception) {

                                Toast.makeText(
                                    context,
                                    "Restore error: ${e.message}",
                                    Toast.LENGTH_LONG
                                ).show()

                            } finally {

                                isProcessing = false
                                pendingRestoreUri = null
                            }
                        }
                    }

                ) {

                    Text(
                        "Yes, Restore",
                        color = Color(0xFFF44336),
                        fontWeight = FontWeight.Bold
                    )
                }
            },

            dismissButton = {

                TextButton(

                    onClick = {

                        showRestoreConfirm = false
                        pendingRestoreUri = null
                    }

                ) {

                    Text("Cancel")
                }
            }
        )
    }
}
