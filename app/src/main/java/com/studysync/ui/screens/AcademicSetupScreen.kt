package com.studysync.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.studysync.data.*
import com.studysync.ui.components.ExploreCard

@Composable
fun AcademicSetupScreen(courses: List<Course>, tasks: List<Assignment>, store: StudyRecords, navigate: (String) -> Unit) {
    val steps = listOf(
        Triple("Courses", "Add subjects, codes and credit hours", courses.isNotEmpty()),
        Triple("Assignments", "Add coursework and deadlines", tasks.isNotEmpty()),
        Triple("Timetable", "Class days and times", store.items("Timetable").isNotEmpty()),
        Triple("University week", "Weekly activities and reminders", store.items("University week").isNotEmpty()),
        Triple("Examinations", "Exam and revision records", store.items("Examinations").isNotEmpty()),
        Triple("Attendance", "Use exact course names; present = 1, absent = 0", store.items("Attendance").isNotEmpty()),
        Triple("Grades", "Use exact course names; one grade from 0 to 4 per course", store.items("Grades").isNotEmpty()),
        Triple("Goals", "Set academic targets", store.items("Goals").isNotEmpty()),
        Triple("Study history", "Record study minutes by course", store.items("Study history").isNotEmpty()),
        Triple("Reminders", "Manage reminder records", store.items("Reminders").isNotEmpty()),
        Triple("Notes", "Create academic notes", store.items("Notes").isNotEmpty())
    )
    Text("Your academic workspace", style = MaterialTheme.typography.headlineMedium)
    Text("Add your real records in any order after creating courses. Return here from More at any time.")
    val completed = steps.count { it.third }
    Text("$completed of ${steps.size} sections populated")
    LinearProgressIndicator(progress = { completed.toFloat() / steps.size }, modifier = Modifier.fillMaxWidth())
    steps.chunked(2).forEach { pair ->
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            pair.forEach { (page, description, populated) ->
                ElevatedCard(onClick = { navigate(page) }, modifier = Modifier.weight(1f)) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        com.studysync.ui.components.SubjectIcon(page)
                        Text(page, style = MaterialTheme.typography.titleMedium)
                        Text(description, style = MaterialTheme.typography.bodySmall)
                        Text(if (populated) "Records added" else "Add data →", color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
            if (pair.size == 1) Spacer(Modifier.weight(1f))
        }
    }
    Button({ navigate("Analytics") }, Modifier.fillMaxWidth().heightIn(min = 52.dp)) { Text("View my analytics") }
    OutlinedButton({ navigate("Home") }, Modifier.fillMaxWidth()) { Text("Finish later") }
}
