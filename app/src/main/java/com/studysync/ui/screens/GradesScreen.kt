package com.studysync.ui.screens

import androidx.compose.material3.*
import androidx.compose.foundation.layout.*
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.Composable
import com.studysync.data.StudyRecords
import com.studysync.data.Course
import com.studysync.domain.GradeMetrics
import com.studysync.ui.components.RecordEditor

@Composable
fun GradesScreen(store: StudyRecords, courses: List<Course>) {
    Text("Grades", style = MaterialTheme.typography.headlineMedium)
    val entries = store.items("Grades")
    val average = if (entries.isEmpty()) 0.0 else entries.map { it.value }.average()
    Text("Unweighted GPA: %.2f".format(average))
    val matched = entries.mapNotNull { grade ->
        courses.firstOrNull { it.name.equals(grade.title, ignoreCase = true) }
            ?.let { course -> grade.value to course.credits }
    }
    val weighted = GradeMetrics.weightedGpa(matched)
    ElevatedCard(modifier = androidx.compose.ui.Modifier.fillMaxWidth()) {
        Column(androidx.compose.ui.Modifier.padding(20.dp)) {
            Text("Credit-weighted GPA", style = MaterialTheme.typography.titleMedium)
            Text(weighted?.let { "%.2f".format(it) } ?: "—", style = MaterialTheme.typography.displayLarge, color = MaterialTheme.colorScheme.primary)
            LinearProgressIndicator(progress = { ((weighted ?: 0.0) / 4.0).toFloat().coerceIn(0f, 1f) }, modifier = androidx.compose.ui.Modifier.fillMaxWidth())
        }
    }
    Text("Matched ${matched.size} of ${entries.size} records. Use the exact course name and one final grade per course.")
    RecordEditor(
        category = "Grades",
        store = store,
        detailLabel = "Assessment or course",
        valueLabel = "Grade points (0–4)",
        maximum = 4.0
    )
}
