package com.studysync.ui.components

import com.studysync.ui.components.*
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp

/** Groups academic destinations into accessible, full-width navigation cards. */
@Composable
fun ToolsMenu(name: String, navigate: (String) -> Unit) {
    val groups = linkedMapOf(
        
        "Academic planning" to listOf("University week", "Timetable", "Examinations", "Study plan", "Reminders"),
        "Performance" to listOf("Attendance", "Risk calculator", "Grades", "GPA simulator"),
        "Productivity" to listOf("Notes", "Goals", "Study history"),
        "Data management" to listOf("Reports", "Backup", "Tutorial")
    )

    ElevatedCard(onClick = { navigate("Profile") }, modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            StudentAvatar(name, 64)
            Column(Modifier.weight(1f)) {
                Text(name, style = MaterialTheme.typography.titleLarge)
                Text(androidx.compose.ui.platform.LocalContext.current.getSharedPreferences("profile", 0).getString("programme", "Student") ?: "Student")
                Text("Manage student profile", style = MaterialTheme.typography.labelMedium)
            }
            Icon(Icons.Default.KeyboardArrowRight, null)
        }
    }
    ElevatedCard(onClick = { navigate("Academic setup") }, modifier = Modifier.fillMaxWidth(), colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.primary)) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Icon(Icons.Default.List, null, tint = MaterialTheme.colorScheme.onPrimary)
            Text("Set Up My Academic Records", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onPrimary)
            Text("Add, edit and manage your personal academic information.", color = MaterialTheme.colorScheme.onPrimary)
            Text("Open academic workspace →", color = MaterialTheme.colorScheme.onPrimary)
        }
    }
    Text("Academic tools", style = MaterialTheme.typography.headlineMedium)
    Text("Manage your studies in one place.")

    groups.forEach { (heading, destinations) ->
        Text(heading, style = MaterialTheme.typography.titleMedium)
        OutlinedCard(modifier = Modifier.fillMaxWidth()) {
            destinations.forEachIndexed { index, destination ->
                TextButton(
                    onClick = { navigate(destination) },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp), color = courseColor(destination).copy(alpha = 0.14f)) {
                            Icon(when (destination) {
                                "Profile" -> Icons.Default.Person
                                "Academic setup" -> Icons.Default.List
                                "University week", "Timetable" -> Icons.Default.DateRange
                                "Examinations" -> Icons.Default.Edit
                                "Study plan" -> Icons.Default.List
                                "Reminders" -> Icons.Default.Notifications
                                "Attendance" -> Icons.Default.CheckCircle
                                "Risk calculator" -> Icons.Default.Warning
                                "Grades" -> Icons.Default.Star
                                "GPA simulator" -> Icons.Default.AddCircle
                                "Notes" -> Icons.Default.Create
                                "Goals" -> Icons.Default.Favorite
                                "Study history" -> Icons.Default.Refresh
                                "Reports" -> Icons.Default.Share
                                "Backup" -> Icons.Default.Settings
                                else -> Icons.Default.Info
                            }, contentDescription = null, modifier = Modifier.padding(10.dp).size(24.dp), tint = courseColor(destination))
                        }
                        Text(destination, modifier = Modifier.weight(1f))
                        Icon(Icons.Default.KeyboardArrowRight, contentDescription = null)
                    }
                }
                if (index < destinations.lastIndex) {
                    HorizontalDivider()
                }
            }
        }
    }
}
