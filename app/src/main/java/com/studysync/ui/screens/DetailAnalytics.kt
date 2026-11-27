package com.studysync.ui.screens

import com.studysync.ui.components.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.studysync.data.*

/** Live course-level charts derived from the same records used by the editors. */
@Composable
fun DetailAnalytics(section: String, courses: List<Course>, tasks: List<Assignment>, store: StudyRecords) {
    val rows = courses.mapNotNull { course ->
        val entries = store.items(if (section == "Classes") "Timetable" else section).filter { it.title == course.name }
        val assignments = tasks.filter { it.courseId == course.id }
        val value = when (section) {
            "Assignments" -> if (assignments.isEmpty()) null else assignments.count { it.done } * 100.0 / assignments.size
            "Attendance" -> if (entries.isEmpty()) null else entries.map { it.value }.average() * 100
            "Grades" -> if (entries.isEmpty()) null else entries.map { it.value }.average()
            "Classes", "Examinations" -> entries.size.toDouble()
            "Study history" -> entries.sumOf { it.value } / 60
            else -> null
        }
        value?.let { course.name to it }
    }
    val unit = when (section) {
        "Attendance", "Assignments" -> "%"
        "Grades" -> " / 4"
        "Study history" -> " h"
        else -> ""
    }
    val scale = when (section) {
        "Attendance", "Assignments" -> 100.0
        "Grades" -> 4.0
        else -> (rows.maxOfOrNull { it.second } ?: 1.0).coerceAtLeast(1.0)
    }
    ElevatedCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("$section overview", style = MaterialTheme.typography.titleLarge)
            Text("Course comparison", style = MaterialTheme.typography.labelLarge)
            if (rows.isEmpty()) Text("No matching course records yet.")
            rows.forEach { (name, value) ->
                Row(Modifier.fillMaxWidth()) {
                    SubjectIcon(name, 36)
                    Text(name, Modifier.weight(1f).padding(start = 10.dp), style = MaterialTheme.typography.bodyMedium)
                    Text("%.1f".format(value) + unit)
                }
                LinearProgressIndicator(progress = { (value / scale).toFloat().coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth().height(9.dp), color = courseColor(name))
            }
        }
    }
}
