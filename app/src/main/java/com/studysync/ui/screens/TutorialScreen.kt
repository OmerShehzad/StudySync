package com.studysync.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun TutorialScreen(finish: () -> Unit) {
    val lessons = listOf(
        "Your academic dashboard" to "Home shows your GPA, attendance, upcoming classes and assignment progress. Tap a metric to explore its records.",
        "Your academic workspace" to "Open More → Set up my academic data. Add courses first, then enter attendance, grades and assignments. Your graphs update from your own records.",
        "Plan your university week" to "Open Planner or More → University week. Add classes, assignments, exams and personal study blocks with dates and times.",
        "Courses and deadlines" to "Create courses and assignments in Planner. Mark completed tasks and use the priority tab to identify urgent work.",
        "Focus and productivity" to "Use Focus to time study sessions. More contains notes, goals, study history and recommended study plans.",
        "Understand your performance" to "Analytics compares subjects using consistent colours. Attendance risk and GPA simulator help you plan future results.",
        "Reports and reminders" to "Share your academic PDF report and schedule week activities with notifications.",
        "Your data and reminders" to "Your records stay on this device. Enable notification permission for week-plan reminders. Use Backup and Reports to export supported records. Random demo data replaces academic records."
    )
    var step by remember { mutableIntStateOf(0) }
    Text("Welcome to StudySync", style = MaterialTheme.typography.headlineMedium)
    Text("Your personal academic companion")
    LinearProgressIndicator(progress = { (step + 1f) / lessons.size }, modifier = Modifier.fillMaxWidth())
    ElevatedCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            com.studysync.ui.components.SubjectIcon(lessons[step].first, 72)
            Text("STEP ${step + 1} OF ${lessons.size}", color = MaterialTheme.colorScheme.primary)
            Text(lessons[step].first, style = MaterialTheme.typography.headlineSmall)
            Text(lessons[step].second, style = MaterialTheme.typography.bodyLarge)
        }
    }
    Button(onClick = { if (step == lessons.lastIndex) finish() else step++ }, modifier = Modifier.fillMaxWidth()) {
        Text(if (step == lessons.lastIndex) "Set up my academic data" else "Continue")
    }
    Row {
        TextButton(onClick = { step-- }, enabled = step > 0) { Text("Previous") }
        Spacer(Modifier.weight(1f))
        TextButton(onClick = finish) { Text("Skip tour") }
    }
}
