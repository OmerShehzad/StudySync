package com.studysync.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.studysync.data.StudyRecords
import com.studysync.domain.PlanningMetrics

@Composable
fun RiskScreen(store: StudyRecords) {
    val records = store.items("Attendance")
    val subjects = records.map { it.title }.distinct()
    var subject by remember { mutableStateOf(subjects.firstOrNull().orEmpty()) }
    var target by remember { mutableStateOf(75) }
    Text("Attendance risk calculator", style = MaterialTheme.typography.headlineSmall)
    subjects.forEach { name ->
        FilterChip(
            selected = subject == name,
            onClick = { subject = name },
            label = { Text(name) }
        )
    }
    val classes = records.filter { it.title == subject }
    val present = classes.count { it.value == 1.0 }
    Text("Target attendance: $target%")
    Slider(value = target.toFloat(), onValueChange = { target = it.toInt() }, valueRange = 50f..100f)
    if (classes.isNotEmpty()) {
        val current = present.toDouble() / classes.size
        val allowed = PlanningMetrics.allowableAbsences(present, classes.size, target / 100.0)
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Current attendance: %.1f%%".format(current * 100))
                Text(if (current < target / 100.0) "Below target — attend upcoming classes." else "You can miss $allowed more classes and maintain your target.")
            }
        }
    } else {
        Text("Add attendance records first.")
    }
}
