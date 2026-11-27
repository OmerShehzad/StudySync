package com.studysync.ui.screens

import com.studysync.ui.components.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.studysync.data.StudyRecords
import com.studysync.ui.components.RecordEditor
import java.time.LocalDate

@Composable
fun TimetableScreen(store: StudyRecords) {
    val days = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
    var selectedDay by remember { mutableIntStateOf(LocalDate.now().dayOfWeek.value) }
    var showEditor by remember { mutableStateOf(false) }
    val entries = store.items("Timetable")
    val dailyEntries = entries.filter { it.detail.startsWith("Weekday $selectedDay,") }
        .sortedBy { it.detail.substringAfter(',').trim() }

    Text("Weekly timetable", style = MaterialTheme.typography.headlineMedium)
    Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        days.forEachIndexed { index, day ->
            FilterChip(
                selected = selectedDay == index + 1,
                onClick = { selectedDay = index + 1 },
                label = { Text(day, style = MaterialTheme.typography.labelSmall) }
            )
        }
    }
    Text("${dailyEntries.size} scheduled classes", style = MaterialTheme.typography.titleMedium)
    if (dailyEntries.isEmpty()) {
        Text("No classes scheduled for this day.")
    }
    dailyEntries.forEach { entry ->
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(entry.detail.substringAfter(',').trim(), color = MaterialTheme.colorScheme.primary)
                Text(entry.title, style = MaterialTheme.typography.titleLarge, color = courseColor(entry.title))
                Text("${entry.value.toInt()} minutes")
            }
        }
    }
    Button(
        onClick = { showEditor = !showEditor },
        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
    ) {
        Text(if (showEditor) "Hide schedule editor" else "Manage schedule")
    }
    if (showEditor) {
        Text("Use Weekday 1, 10:00 for Monday at 10 AM; days range from 1 to 7.")
        RecordEditor("Timetable", store, "Day and time", "Duration (minutes)", 1440.0)
    }
}
