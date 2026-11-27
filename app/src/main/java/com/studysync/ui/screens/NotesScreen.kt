package com.studysync.ui.screens

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import com.studysync.data.StudyRecords
import com.studysync.ui.components.RecordEditor

@Composable
fun NotesScreen(store: StudyRecords) {
    Text("Notes", style = MaterialTheme.typography.headlineMedium)
    RecordEditor(
        category = "Notes",
        store = store,
        detailLabel = "Note text",
        valueLabel = "Importance (0–5)",
        maximum = 5.0
    )
}
