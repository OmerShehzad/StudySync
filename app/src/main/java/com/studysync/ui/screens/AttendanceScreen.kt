package com.studysync.ui.screens

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import com.studysync.data.StudyRecords
import com.studysync.ui.components.RecordEditor

@Composable
fun AttendanceScreen(store: StudyRecords) {
    Text("Attendance", style = MaterialTheme.typography.headlineMedium)
    val entries = store.items("Attendance")
    val percent = if (entries.isEmpty()) 0.0 else entries.map { it.value }.average() * 100
    Text("Attendance: %.1f%%".format(percent))
    RecordEditor(
        category = "Attendance",
        store = store,
        detailLabel = "Class date",
        valueLabel = "Present (1) or absent (0)",
        maximum = 1.0
    )
}
