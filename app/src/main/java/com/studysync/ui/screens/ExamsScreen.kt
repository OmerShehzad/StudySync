package com.studysync.ui.screens

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import com.studysync.data.StudyRecords
import com.studysync.ui.components.RecordEditor

@Composable
fun ExamsScreen(store: StudyRecords) {
    Text("Examinations", style = MaterialTheme.typography.headlineMedium)
    RecordEditor(
        category = "Examinations",
        store = store,
        detailLabel = "Date and room",
        valueLabel = "Revision minutes",
        maximum = 10000.0
    )
}
