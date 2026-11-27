package com.studysync.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.studysync.data.StudyRecord
import com.studysync.data.StudyRecords
import com.studysync.ui.components.courseColor
import com.studysync.data.WeekReminder
import java.time.*
import java.time.format.DateTimeFormatter

@Composable
fun UniversityWeekScreen(store: StudyRecords) {
    val context = LocalContext.current
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
    var week by remember { mutableStateOf(LocalDate.now().with(DayOfWeek.MONDAY)) }
    var day by remember { mutableIntStateOf(LocalDate.now().dayOfWeek.value - 1) }
    var title by remember { mutableStateOf("") }
    var type by remember { mutableStateOf("Class") }
    var time by remember { mutableStateOf("09:00") }
    var location by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var remind by remember { mutableStateOf(true) }
    val date = week.plusDays(day.toLong())
    val records = store.items("University week")
    Text("University week", style = MaterialTheme.typography.headlineMedium)
    Text("Plan classes, coursework and study time in one place.")
    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
        TextButton(onClick = { week = week.minusWeeks(1) }) { Text("Previous") }
        TextButton(onClick = { week = LocalDate.now().with(DayOfWeek.MONDAY) }) { Text("This week") }
        TextButton(onClick = { week = week.plusWeeks(1) }) { Text("Next") }
    }
    Text("${week} – ${week.plusDays(6)}")
    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        (0..6).forEach { index ->
            FilterChip(selected = day == index, onClick = { day = index }, label = { Text("${DayOfWeek.of(index + 1).name.take(3)} ${week.plusDays(index.toLong()).dayOfMonth}") })
        }
    }
    val daily = records.filter { Instant.ofEpochMilli(it.value.toLong()).atZone(ZoneId.systemDefault()).toLocalDate() == date }.sortedBy { it.value }
    if (daily.isEmpty()) Text("Nothing planned for this day.")
    daily.forEach { record ->
        val stamp = Instant.ofEpochMilli(record.value.toLong()).atZone(ZoneId.systemDefault())
        ElevatedCard(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp)) {
                Text(stamp.format(DateTimeFormatter.ofPattern("HH:mm")), color = courseColor(record.detail))
                Text(record.title, style = MaterialTheme.typography.titleLarge)
                Text(record.detail)
                TextButton(onClick = { WeekReminder.cancel(context, record); store.remove("University week", record) }) { Text("Remove") }
            }
        }
    }
    Text("Add to ${date.dayOfWeek.name.lowercase()}", style = MaterialTheme.typography.titleLarge)
    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        listOf("Class", "Assignment", "Exam", "Study", "Other").forEach { option ->
            FilterChip(selected = type == option, onClick = { type = option }, label = { Text(option) })
        }
    }
    OutlinedTextField(title, { title = it }, label = { Text("Activity or subject") }, modifier = Modifier.fillMaxWidth())
    OutlinedTextField(time, { time = it }, label = { Text("Time (HH:mm)") }, modifier = Modifier.fillMaxWidth())
    OutlinedTextField(location, { location = it }, label = { Text("Location or notes") }, modifier = Modifier.fillMaxWidth())
    Row { Checkbox(remind, { remind = it }); Text("Reminder 30 minutes before", Modifier.padding(top = 12.dp)) }
    if (Build.VERSION.SDK_INT >= 33) TextButton(onClick = { permission.launch(Manifest.permission.POST_NOTIFICATIONS) }) { Text("Enable notifications") }
    Button(onClick = {
        val parsed = runCatching { LocalTime.parse(time) }.getOrNull()
        if (parsed == null || title.isBlank()) { message = "Enter a title and valid 24-hour time." }
        else {
            val stamp = date.atTime(parsed).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
            val record = StudyRecord(title.trim(), "$type · $location", stamp.toDouble())
            store.add("University week", record)
            message = if (remind) WeekReminder.schedule(context, record) else "Activity saved."
            title = ""
            location = ""
        }
    }, modifier = Modifier.fillMaxWidth()) { Text("Save activity") }
    if (message.isNotBlank()) Text(message)
}
