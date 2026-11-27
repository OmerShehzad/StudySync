package com.studysync.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.studysync.data.Course
import com.studysync.data.StudyRecords
import com.studysync.domain.PlanningMetrics

@Composable
fun GpaSimulatorScreen(store: StudyRecords, courses: List<Course>) {
    var grade by remember { mutableStateOf(3.75f) }
    var credits by remember { mutableStateOf(3) }
    val existing = store.items("Grades").mapNotNull { record ->
        courses.firstOrNull { it.name.equals(record.title, true) }?.let { record.value to it.credits }
    }
    Text("GPA simulator", style = MaterialTheme.typography.headlineSmall)
    Text("Explore the effect of an additional course without changing your grades.")
    Text("Expected grade points: %.2f".format(grade))
    Slider(value = grade, onValueChange = { grade = it }, valueRange = 0f..4f, steps = 15)
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        (1..4).forEach { count ->
            FilterChip(selected = credits == count, onClick = { credits = count }, label = { Text("$count cr") })
        }
    }
    val projected = PlanningMetrics.projectedGpa(existing, grade.toDouble(), credits)
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(24.dp)) {
            Text("Projected GPA")
            Text(projected?.let { "%.2f".format(it) } ?: "—", style = MaterialTheme.typography.displayMedium)
        }
    }
}
