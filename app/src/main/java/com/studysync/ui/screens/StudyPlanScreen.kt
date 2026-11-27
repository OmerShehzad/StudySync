package com.studysync.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.studysync.data.Assignment
import com.studysync.data.StudyRecords
import com.studysync.ui.components.RecordEditor

@Composable
fun StudyPlanScreen(store: StudyRecords, tasks: List<Assignment>) {
    var budget by remember { mutableStateOf(120) }
    Text("Recommended plan", style = MaterialTheme.typography.headlineSmall)
    Text("Available study time: $budget minutes")
    Slider(value = budget.toFloat(), onValueChange = { budget = it.toInt() }, valueRange = 30f..240f)
    val ranked = tasks.filterNot { it.done }.sortedWith(compareBy<Assignment> { it.due }.thenByDescending { it.priority })
    var remaining = budget
    ranked.forEach { task ->
        val allocated = minOf(remaining, task.minutes)
        if (allocated > 0) {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Text(task.title, style = MaterialTheme.typography.titleMedium)
                    Text("$allocated minutes · Priority ${task.priority}")
                }
            }
            remaining -= allocated
        }
    }
    Text("Ordered by deadline, then priority. Longer tasks may receive a partial study block.")
    RecordEditor(category = "Study plan", store = store, detailLabel = "Scheduled date", valueLabel = "Minutes", maximum = 1440.0)
}
