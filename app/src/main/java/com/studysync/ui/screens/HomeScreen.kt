package com.studysync.ui.screens

import com.studysync.ui.components.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.studysync.data.*
import com.studysync.domain.GradeMetrics
import com.studysync.ui.theme.*
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun HomeScreen(
    name: String,
    courses: List<Course>,
    tasks: List<Assignment>,
    store: StudyRecords,
    navigate: (String) -> Unit
) {
    val attendance = store.items("Attendance")
    val grades = store.items("Grades").mapNotNull { grade ->
        courses.firstOrNull { it.name.equals(grade.title, true) }
            ?.let { grade.value to it.credits }
    }
    val gpa = GradeMetrics.weightedGpa(grades)
    val pending = tasks.filter { !it.done }.sortedBy { it.due }
    val completed = tasks.count { it.done }
    val today = LocalDate.now()
    val classes = store.items("Timetable").filter {
        it.detail.startsWith("Weekday ${today.dayOfWeek.value},")
    }
    Column(
        modifier = Modifier.fillMaxWidth()
            .background(
                Brush.linearGradient(listOf(AcademicBlue, Color(0xFF087D91))),
                RoundedCornerShape(20.dp)
            ).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StudentAvatar(name)
            Text("Welcome, ${name.substringBefore(' ')}!", color = Color.White, style = MaterialTheme.typography.headlineMedium)
        }
        Text(today.format(DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy")),
            color = Color.White)
        Text("Plan smarter. Study better.", color = Color.White)
    }
    AcademicOverview(courses, tasks, store)
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        DashboardTile("Today's classes", classes.size.toString(), AcademicBlue,
            Modifier.weight(1f)) { navigate("Timetable") }
        DashboardTile("Pending tasks", pending.size.toString(), Amber,
            Modifier.weight(1f)) { navigate("Planner") }
    }
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        DashboardTile("Exam records", store.items("Examinations").size.toString(), Indigo,
            Modifier.weight(1f)) { navigate("Examinations") }
        DashboardTile("Attendance", if (attendance.isEmpty()) "—" else
            "%.1f%%".format(attendance.map { it.value }.average() * 100), Emerald,
            Modifier.weight(1f)) { navigate("Attendance") }
    }
    DashboardTile("Current GPA / 4.00", gpa?.let { "%.2f".format(it) } ?: "—",
        Indigo, Modifier.fillMaxWidth()) { navigate("Grades") }
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Assignment progress", style = MaterialTheme.typography.titleMedium)
            Text("$completed of ${tasks.size} completed")
            LinearProgressIndicator(
                progress = { if (tasks.isEmpty()) 0f else completed.toFloat() / tasks.size },
                modifier = Modifier.fillMaxWidth(), color = Emerald
            )
        }
    }
    Text("Today's schedule", style = MaterialTheme.typography.titleLarge)
    if (classes.isEmpty()) Text("No classes recorded for today.")
    classes.forEach { entry ->
        DashboardTile(entry.title, entry.detail, courseColor(entry.title), Modifier.fillMaxWidth()) {
            navigate("Timetable")
        }
    }
    Text("Upcoming deadlines", style = MaterialTheme.typography.titleLarge)
    if (pending.isEmpty()) Text("No pending assignments.")
    pending.take(3).forEach { task ->
        DashboardTile(task.title, java.text.DateFormat.getDateInstance().format(java.util.Date(task.due)),
            Amber, Modifier.fillMaxWidth()) { navigate("Planner") }
    }
    Button(onClick = { navigate("Study plan") }, modifier = Modifier.fillMaxWidth()) {
        Text("Open study planner")
    }
}

@Composable
private fun DashboardTile(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier,
    onClick: () -> Unit
) {
    Card(onClick = onClick, modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Row(Modifier.padding(14.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(Modifier.width(4.dp).height(48.dp).background(accent, RoundedCornerShape(4.dp)))
            Column(Modifier.weight(1f)) {
                Text(label, style = MaterialTheme.typography.labelMedium)
                Text(value, style = MaterialTheme.typography.titleLarge)
            }
        }
    }
}
