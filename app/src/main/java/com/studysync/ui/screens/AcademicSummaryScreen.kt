package com.studysync.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.studysync.data.StudyRecords
import com.studysync.ui.components.Metric

/** Displays metrics calculated from the locally saved academic records. */
@Composable
fun AcademicSummaryScreen(store: StudyRecords) {
    val attendance = store.items("Attendance")
    val grades = store.items("Grades")
    val sessions = store.items("Study history")

    if (attendance.isNotEmpty()) {
        val percent = attendance.map { it.value }.average() * 100
        Metric("Attendance", "%.1f%%".format(percent))
    }

    if (grades.isNotEmpty()) {
        Metric("Unweighted GPA", "%.2f".format(grades.map { it.value }.average()))
    }

    Metric("Study minutes", sessions.sumOf { it.value }.toInt().toString())
    Text("Recent study sessions", style = MaterialTheme.typography.titleLarge)

    val recent = sessions.takeLast(7)
    val maximum = recent.maxOfOrNull { it.value }?.coerceAtLeast(1.0) ?: 1.0
    recent.forEach { session ->
        Text("${session.title}: ${session.value.toInt()} min")
        LinearProgressIndicator(
            progress = { (session.value / maximum).toFloat() },
            modifier = Modifier.fillMaxWidth().height(8.dp)
        )
    }
}
