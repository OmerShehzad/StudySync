package com.studysync.ui.screens
import androidx.compose.foundation.*
import androidx.compose.material.icons.filled.Star
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.studysync.data.*
import com.studysync.ui.*
import com.studysync.ui.components.*
import com.studysync.domain.AcademicRules
@Composable
fun PlannerScreen(courses: List<Course>, tasks: List<Assignment>, vm: AcademicViewModel, initialSection: Int = 0) {
    var section by remember {
        mutableStateOf(initialSection)
    }
    var form by remember {
        mutableStateOf("")
    }
    var deletion by remember {
        mutableStateOf<Course?>(null)
    }
    Text("Academic planner", style = MaterialTheme.typography.headlineMedium)
    TabRow(selectedTabIndex = section) {
        listOf("Courses","Assignments","Priorities").forEachIndexed {
            i, label -> Tab(selected = section==i, onClick = {
                section = i
            }, text = {
                Text(label)
            })
        }
    }
    when (section) {
        0 -> {
            Button(onClick = {
                form = "Course"
            }) {
                Text("Add course")
            }
            if (courses.isEmpty())Text("Add your first course.")
            courses.forEach {
                c -> Card {
                    Column(Modifier.fillMaxWidth().padding(16.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                            SubjectIcon(c.name, 60)
                            Column(Modifier.weight(1f)) {
                                Text(c.name, style = MaterialTheme.typography.titleLarge)
                                Text(c.code, color = courseColor(c.name), style = MaterialTheme.typography.labelMedium)
                                Text("${c.credits} credits · ${tasks.count { it.courseId == c.id }} assignments")
                            }
                        }
                        val courseTasks = tasks.filter { it.courseId == c.id }
                        LinearProgressIndicator(progress = { if (courseTasks.isEmpty()) 0f else courseTasks.count { it.done }.toFloat() / courseTasks.size }, modifier = Modifier.fillMaxWidth().padding(top = 12.dp), color = courseColor(c.name))
                        TextButton(onClick = {
                            deletion = c
                        }) {
                            Text("Delete")
                        }
                    }
                }
            }
        }
        1 -> {
            Button(onClick = {
                form = "Task"
            }, enabled = courses.isNotEmpty()) {
                Text("Add assignment")
            }
            if (courses.isEmpty())Text("Create a course first.")
            tasks.forEach {
                t -> Card {
                    Column(Modifier.fillMaxWidth().padding(16.dp)) {
                        val subject = courses.firstOrNull { it.id == t.courseId }?.name ?: "Coursework"
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                            SubjectIcon(subject)
                            Column(Modifier.weight(1f)) {
                                Text(subject, color = courseColor(subject), style = MaterialTheme.typography.labelLarge)
                                Text(t.title, style = MaterialTheme.typography.titleMedium)
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        AssistChip(onClick = { vm.toggle(t) }, label = { Text(if (t.done) "Completed" else "Pending · Priority ${t.priority}") })
                        Text("Estimated effort: ${t.minutes} min")
                        Text("Due: " + java.text.DateFormat.getDateTimeInstance().format(java.util.Date(t.due)), style = MaterialTheme.typography.bodySmall)
                        Row {
                            Checkbox(t.done, {
                                vm.toggle(t)
                            })
                            TextButton(onClick = {
                                vm.remove(t)
                            }) {
                                Text("Delete")
                            }
                        }
                    }
                }
            }
        }
        2 -> {
            Text("Deadline-based task ranking", style = MaterialTheme.typography.headlineSmall)
            val now = System.currentTimeMillis()
            tasks.filter {
                !it.done
            }.sortedByDescending {
                AcademicRules.priority(it.due, now, it.priority, it.minutes)
            }.forEach {
                Metric(it.title,"Score %.1f".format(AcademicRules.priority(it.due, now, it.priority, it.minutes)))
            }
            if (tasks.none {
                !it.done
            })Text("No pending assignments.")
        }
    }
    if (form=="Course") EntryDialog("Add course", listOf("Code","Name","Credits"), {
        form = ""
    }) {
        v -> vm.addCourse(v[0], v[1], v[2].toIntOrNull()?:0)
        form = ""
    }
    if (form=="Task") {
        var selected by remember {
            mutableStateOf(courses.firstOrNull()?.id?:0L)
        }
        EntryDialog("Add assignment", listOf("Title","Days until due","Minutes","Priority (1–3)"), {
            form = ""
        }, extra = {
            courses.forEach {
                c -> Row {
                    RadioButton(selected==c.id, {
                        selected = c.id
                    })
                    Text(c.code)
                }
            }
        }) {
            v -> vm.addTask(selected, v[0], v[1].toIntOrNull()?:-1, v[2].toIntOrNull()?:0, v[3].toIntOrNull()?:0)
            form = ""
        }
    }
    deletion?.let {
        c -> AlertDialog(onDismissRequest = {
            deletion = null
        }, title = {
            Text("Delete course?")
        }, text = {
            Text("Associated assignments will also be deleted.")
        }, confirmButton = {
            TextButton(onClick = {
                vm.remove(c)
                deletion = null
            }) {
                Text("Delete")
            }
        }, dismissButton = {
            TextButton(onClick = {
                deletion = null
            }) {
                Text("Cancel")
            }
        })
    }
}
