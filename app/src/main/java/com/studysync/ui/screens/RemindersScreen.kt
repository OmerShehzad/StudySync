package com.studysync.ui.screens

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import com.studysync.data.StudyRecords
import com.studysync.ui.components.RecordEditor

@Composable
fun RemindersScreen(store: StudyRecords) {
    Text("Reminders", style = MaterialTheme.typography.headlineMedium)
    RecordEditor(
        category = "Reminders",
        store = store,
        detailLabel = "Due date and time (manual list)",
        valueLabel = "Priority (1–3)",
        maximum = 3.0
    )
}
