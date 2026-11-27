package com.studysync.ui.screens

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import com.studysync.data.StudyRecords
import com.studysync.ui.components.RecordEditor

@Composable
fun SessionsScreen(store: StudyRecords) {
    Text("Study history", style = MaterialTheme.typography.headlineMedium)
    RecordEditor(
        category = "Study history",
        store = store,
        detailLabel = "Session date",
        valueLabel = "Minutes",
        maximum = 1440.0
    )
}
