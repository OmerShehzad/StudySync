package com.studysync.ui.screens

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import com.studysync.data.StudyRecords
import com.studysync.ui.components.RecordEditor

@Composable
fun GoalsScreen(store: StudyRecords) {
    Text("Goals", style = MaterialTheme.typography.headlineMedium)
    RecordEditor(
        category = "Goals",
        store = store,
        detailLabel = "Target and deadline",
        valueLabel = "Progress (%)",
        maximum = 100.0
    )
}
