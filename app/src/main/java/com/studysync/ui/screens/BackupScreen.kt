package com.studysync.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import com.studysync.data.StudyRecords

/** Imports and exports supplementary records using Android's document picker. */
@Composable
fun BackupScreen(store: StudyRecords) {
    val context = LocalContext.current
    var message by remember { mutableStateOf("") }
    val save = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) {
            message = runCatching {
                context.contentResolver.openOutputStream(uri)?.use { stream ->
                    stream.write(store.export().toByteArray(Charsets.UTF_8))
                } ?: error("Cannot open document")
                "Backup saved"
            }.getOrElse { "Backup failed" }
        }
    }
    val restore = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            message = runCatching {
                val data = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                    ?: error("Cannot read document")
                store.restore(data)
                "Supplementary records restored"
            }.getOrElse { "Invalid backup; existing records retained" }
        }
    }
    Text("Backup and restore", style = MaterialTheme.typography.headlineMedium)
    Text("This backup covers supplementary academic records only, not courses or assignments. Restoring replaces those supplementary records.")
    Button(onClick = { save.launch("studysync-records.json") }) {
        Text("Export backup")
    }
    OutlinedButton(onClick = { restore.launch(arrayOf("application/json", "text/plain")) }) {
        Text("Restore backup")
    }
    Text(message)
}
