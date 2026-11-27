package com.studysync.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.studysync.data.StudyRecord
import com.studysync.data.StudyRecords

val LocalCourseNames = staticCompositionLocalOf<List<String>> { emptyList() }

/** Shared editor for small academic record collections. */
@Composable
fun RecordEditor(category: String, store: StudyRecords, detailLabel: String, valueLabel: String, maximum: Double = 100000.0) {
    var title by remember { mutableStateOf("") }
    var detail by remember { mutableStateOf("") }
    var value by remember { mutableStateOf("0") }
    var editing by remember { mutableStateOf<StudyRecord?>(null) }
    var deleting by remember { mutableStateOf<StudyRecord?>(null) }
    val number = value.toDoubleOrNull()
    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(if (editing == null) "New $category record" else "Edit record", style = MaterialTheme.typography.titleMedium)
    val names = LocalCourseNames.current
    val linked = category in listOf("Grades", "Attendance", "Timetable", "Examinations", "Study history")
    if (linked && names.isNotEmpty()) {
        var expanded by remember { mutableStateOf(false) }
        Box {
            OutlinedButton(onClick = { expanded = true }, modifier = Modifier.fillMaxWidth()) {
                Text(title.ifBlank { "Select course" })
            }
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                names.forEach { name -> DropdownMenuItem(text = { Text(name) }, onClick = { title = name; expanded = false }) }
            }
        }
    } else {
        OutlinedTextField(title, { title = it }, label = { Text(if (linked) "Course name" else "Title") }, modifier = Modifier.fillMaxWidth())
    }
    OutlinedTextField(detail, { detail = it }, label = { Text(detailLabel) }, modifier = Modifier.fillMaxWidth())
    OutlinedTextField(value, { value = it }, label = { Text(valueLabel) }, modifier = Modifier.fillMaxWidth())
    Button(
        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
        enabled = title.isNotBlank() && (!linked || title in names) && number != null && number.isFinite() && number in 0.0..maximum,
        onClick = {
            val record = StudyRecord(title.trim(), detail.trim(), number ?: 0.0)
            val previous = editing
            if (previous == null) {
                val existingGrade = if (category == "Grades") store.items(category).firstOrNull { it.title == title } else null
                if (existingGrade != null) store.update(category, existingGrade, record) else store.add(category, record)
            } else {
                store.update(category, previous, record)
            }
            editing = null
            title = ""
            detail = ""
            value = "0"
        }
    ) {
        Text(if (editing == null) "Add record" else "Save changes")
    }
        }
    }
    Text("Saved records (${store.items(category).size})", style = MaterialTheme.typography.titleLarge)
    store.items(category).forEach { record ->
        OutlinedCard(modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.fillMaxWidth().padding(16.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                    SubjectIcon(record.title)
                    Column(Modifier.weight(1f)) {
                        Text(record.title, style = MaterialTheme.typography.titleMedium)
                        Text(record.detail, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Spacer(Modifier.height(10.dp))
                Surface(color = courseColor(record.title).copy(alpha = 0.12f), shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp)) {
                    Text("$valueLabel: ${if (record.value % 1.0 == 0.0) record.value.toLong().toString() else "%.2f".format(record.value)}", Modifier.padding(12.dp), color = MaterialTheme.colorScheme.onSurface)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = {
                    editing = record
                    title = record.title
                    detail = record.detail
                    value = record.value.toString()
                }) {
                    Text("Edit")
                }
                TextButton(onClick = { deleting = record }, colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)) {
                    Text("Delete")
                }
                }
            }
        }
    }
    deleting?.let { record ->
        AlertDialog(
            onDismissRequest = { deleting = null },
            title = { Text("Delete record?") },
            text = { Text(record.title) },
            confirmButton = {
                TextButton(onClick = {
                    store.remove(category, record)
                    if (editing == record) {
                        editing = null
                        title = ""
                        detail = ""
                        value = "0"
                    }
                    deleting = null
                }) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { deleting = null }) { Text("Cancel") }
            }
        )
    }
}
