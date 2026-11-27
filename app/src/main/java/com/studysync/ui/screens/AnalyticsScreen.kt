package com.studysync.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.studysync.data.*
import com.studysync.domain.GradeMetrics

@Composable
fun AcademicOverview(courses: List<Course>, tasks: List<Assignment>, store: StudyRecords) {
    val attendance = store.items("Attendance")
    val gpa = GradeMetrics.weightedGpa(store.items("Grades").mapNotNull { grade ->
        courses.firstOrNull { it.name == grade.title }?.let { grade.value to it.credits }
    })
    val metrics = listOf("GPA" to (gpa?.div(4)), "Attendance" to attendance.takeIf { it.isNotEmpty() }?.map { it.value }?.average(), "Assignments" to tasks.takeIf { it.isNotEmpty() }?.let { it.count { task -> task.done }.toDouble() / it.size })
    ElevatedCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Academic snapshot", style = MaterialTheme.typography.titleLarge)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                metrics.forEachIndexed { index, (label, value) ->
                    Column(Modifier.weight(1f), horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally) {
                        val color = listOf(androidx.compose.ui.graphics.Color(0xFF7C3AED), androidx.compose.ui.graphics.Color(0xFF0D9488), androidx.compose.ui.graphics.Color(0xFF2563EB))[index]
                        Box(contentAlignment = androidx.compose.ui.Alignment.Center) {
                            CircularProgressIndicator(progress = { (value ?: 0.0).toFloat().coerceIn(0f, 1f) }, modifier = Modifier.size(76.dp), color = color, strokeWidth = 7.dp)
                            Text(if (value == null) "—" else if (index == 0) "%.2f".format(value * 4) else "%.0f%%".format(value * 100), style = MaterialTheme.typography.labelLarge)
                        }
                        Text(label, style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
    }
}

@Composable
fun AnalyticsScreen(courses: List<Course>, tasks: List<Assignment>, store: StudyRecords) {
    Text("Performance overview", style = MaterialTheme.typography.headlineMedium)
    AcademicOverview(courses, tasks, store)
    listOf("Study history", "Attendance", "Grades", "Assignments", "Classes", "Examinations").forEach { section ->
        DetailAnalytics(section, courses, tasks, store)
    }
}
