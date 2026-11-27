package com.studysync.ui

import android.content.Context
import kotlinx.coroutines.delay
import androidx.activity.compose.BackHandler
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import com.studysync.ui.components.ToolsMenu
import com.studysync.ui.components.ExploreCard
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.studysync.data.DemoData
import com.studysync.data.StudyRecords
import com.studysync.data.StudyRecord
import com.studysync.ui.screens.*
import com.studysync.ui.theme.StudySyncTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudySyncApp(vm: AcademicViewModel, signOut: () -> Unit) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("profile", Context.MODE_PRIVATE) }
    val store = remember { StudyRecords(context) }
    DisposableEffect(store) { onDispose { store.close() } }
    val courses by vm.courses.collectAsStateWithLifecycle()
    val tasks by vm.tasks.collectAsStateWithLifecycle()
    val error by vm.error.collectAsStateWithLifecycle()
    var name by remember { mutableStateOf(prefs.getString("name", "Umar Shehzad") ?: "Umar Shehzad") }
    var dark by remember { mutableStateOf(prefs.getBoolean("dark", false)) }
    var page by rememberSaveable {
        mutableStateOf(if (prefs.getBoolean("onboarded", false)) "Home" else if (prefs.getBoolean("registrationComplete", false)) "Tutorial" else "Welcome")
    }
    var splash by remember { mutableStateOf(false) }
    LaunchedEffect(splash) {
        if (splash) {
            delay(1800)
            splash = false
        }
    }
    var confirmSignOut by remember { mutableStateOf(false) }
    var confirmClear by remember { mutableStateOf(false) }
    var confirmDemo by remember { mutableStateOf(false) }
    var loadingDemo by remember { mutableStateOf(false) }
    val tabs = listOf("Home", "Planner", "Focus", "Analytics", "More")
    LaunchedEffect(Unit) {
        prefs.edit().putBoolean("demoExtras", true).apply()
    }
    BackHandler(enabled = page != "Home" && page !in listOf("Welcome", "Tutorial")) {
        page = if (page in tabs) "Home" else if (page in listOf("Courses", "Assignments")) "Academic setup" else "More"
    }
    CompositionLocalProvider(com.studysync.ui.components.LocalCourseNames provides courses.map { it.name }) {
    StudySyncTheme(dark) {
        if (splash) {
            SplashScreen()
            return@StudySyncTheme
        }
        if (confirmSignOut) {
            AlertDialog(
                onDismissRequest = { confirmSignOut = false },
                title = { Text("Sign out?") },
                text = { Text("Return to the welcome screen. Your profile and academic records will remain on this device.") },
                confirmButton = {
                    TextButton(onClick = {
                        confirmSignOut = false
                        prefs.edit().putBoolean("signedOut", true).apply()
                        signOut()
                    }) { Text("Sign out") }
                },
                dismissButton = {
                    TextButton(onClick = { confirmSignOut = false }) { Text("Cancel") }
                }
            )
        }
        if (confirmClear) {
            AlertDialog(
                onDismissRequest = { confirmClear = false },
                title = { Text("Remove all academic data?") },
                text = { Text("Courses, assignments, grades, attendance, notes, week plans and other academic records will be deleted. Your profile and photo remain. This cannot be undone.") },
                confirmButton = {
                    TextButton(onClick = {
                        confirmClear = false
                        store.items("University week").forEach { com.studysync.data.WeekReminder.cancel(context, it) }
                        vm.clearAcademicData(store) {
                            prefs.edit().putBoolean("demoExtras", true).putBoolean("demoMode", false).apply()
                            page = "Academic setup"
                        }
                    }) { Text("Remove all data", color = MaterialTheme.colorScheme.error) }
                },
                dismissButton = { TextButton(onClick = { confirmClear = false }) { Text("Cancel") } }
            )
        }
        if (confirmDemo) {
            AlertDialog(
                onDismissRequest = { confirmDemo = false },
                title = { Text("Replace with random demo data?") },
                text = { Text("This replaces all courses, assignments and supplementary academic records. Export important records first. Your profile stays unchanged.") },
                confirmButton = {
                    Button(onClick = {
                        confirmDemo = false
                        loadingDemo = true
                        store.items("University week").forEach { com.studysync.data.WeekReminder.cancel(context, it) }
                        vm.randomDemo(store) {
                            loadingDemo = false
                            prefs.edit().putBoolean("demoMode", true).apply()
                            page = "Analytics"
                        }
                    }) { Text("Replace data") }
                },
                dismissButton = { TextButton(onClick = { confirmDemo = false }) { Text("Cancel") } }
            )
        }
        LaunchedEffect(error) {
            if (error.isNotEmpty()) loadingDemo = false
        }
        Scaffold(
            topBar = {
                if (page !in listOf("Welcome", "Tutorial")) TopAppBar(
                    navigationIcon = {
                        if (page !in tabs) {
                            IconButton(onClick = { page = "More" }) {
                                Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    title = { Text(if (page == "Home") "StudySync" else page) },
                    actions = {
                        TextButton(onClick = {
                            dark = !dark
                            prefs.edit().putBoolean("dark", dark).apply()
                        }) { Text(if (dark) "Light" else "Dark") }
                    }
                )
            },
            bottomBar = {
                if (page !in listOf("Welcome", "Tutorial")) NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface
                ) {
                    tabs.forEachIndexed { index, tab ->
                        NavigationBarItem(
                            selected = page == tab || (tab == "More" && page !in tabs),
                            onClick = { page = tab },
                            icon = {
                                val icon = listOf(
                                    Icons.Default.Home, Icons.Default.DateRange,
                                    Icons.Default.PlayArrow, Icons.Default.Info, Icons.Default.Menu
                                )[index]
                                Icon(icon, contentDescription = null)
                            },
                            label = { Text(tab) }
                        )
                    }
                }
            }
        ) { padding ->
            key(page) {
                Column(
                    Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    if (error.isNotEmpty()) Text(error, color = MaterialTheme.colorScheme.error)
                    if (page !in listOf("Welcome", "Tutorial") && prefs.getBoolean("demoMode", false)) Text("Demo dataset · fictional records", color = MaterialTheme.colorScheme.tertiary)
                    when (page) {
                        "Home" -> {
                            if (courses.isEmpty()) ExploreCard("Set up your academic data", "Add courses to start your personal analytics") { page = "Academic setup" }
                            HomeScreen(name, courses, tasks, store) { page = it }
                        }
                        "Courses", "Assignments" -> PlannerScreen(courses, tasks, vm, if (page == "Assignments") 1 else 0)
                        "Planner" -> {
                            DetailAnalytics("Assignments", courses, tasks, store)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(onClick = { page = "University week" }) { Text("Week plan") }
                                OutlinedButton(onClick = { page = "Examinations" }) { Text("Exams") }
                            }
                            PlannerScreen(courses, tasks, vm)
                        }
                        "Focus" -> FocusScreen(store)
                        "Analytics" -> {
                            if (courses.isEmpty()) ExploreCard("Add academic data", "Create courses and enter your records") { page = "Academic setup" }
                            AnalyticsScreen(courses, tasks, store)
                            listOf("Timetable", "Attendance", "Grades", "Planner", "Examinations", "Study history").forEach { destination ->
                                ExploreCard(if (destination == "Planner") "Assignments and courses" else destination, "View records and detailed analytics") { page = destination }
                            }
                            AcademicSummaryScreen(store)
                            Text("Logged study minutes: ${store.items("Study history").sumOf { it.value }}")
                        }
                        "Tutorial" -> TutorialScreen {
                            prefs.edit().putBoolean("onboarded", true).apply()
                            page = "Academic setup"
                        }
                        "Academic setup" -> AcademicSetupScreen(courses, tasks, store) { page = it }
                        "University week" -> UniversityWeekScreen(store)
                        "Welcome" -> {
                            val returning = prefs.getBoolean("onboarded", false)
                            ProfileScreen(
                                initial = prefs.getString("name", "") ?: "",
                                institution = prefs.getString("institution", "") ?: "",
                                programme = prefs.getString("programme", "") ?: "",
                                semester = prefs.getString("semester", "") ?: "",
                                welcome = true,
                                returning = returning
                            ) { student, institution, programme, semester ->
                                name = student
                                prefs.edit().putString("name", student)
                                    .putString("institution", institution)
                                    .putString("programme", programme)
                                    .putString("semester", semester)
                                    .putBoolean("signedOut", false).apply()
                                page = if (returning) "Home" else "Tutorial"
                            }
                        }
                        "Profile" -> ProfileScreen(
                            initial = name,
                            institution = prefs.getString("institution", "Demo University") ?: "Demo University",
                            programme = prefs.getString("programme", "Software Engineering") ?: "Software Engineering",
                            semester = prefs.getString("semester", "7") ?: "7",
                            welcome = page == "Welcome"
                        ) { student, institution, programme, semester ->
                            name = student
                            prefs.edit()
                                .putString("name", student)
                                .putString("institution", institution)
                                .putString("programme", programme)
                                .putString("semester", semester)
                                .apply()
                            page = if (page == "Welcome") "Tutorial" else "Home"
                        }
                        "Reports" -> ReportsScreen(courses, tasks, store)
                        "Backup" -> BackupScreen(store)
                        "Timetable" -> { DetailAnalytics("Classes", courses, tasks, store); TimetableScreen(store) }
                        "Examinations" -> { DetailAnalytics("Examinations", courses, tasks, store); ExamsScreen(store) }
                        "Attendance" -> { DetailAnalytics("Attendance", courses, tasks, store); AttendanceScreen(store) }
                        "Grades" -> { DetailAnalytics("Grades", courses, tasks, store); GradesScreen(store, courses) }
                        "Notes" -> NotesScreen(store)
                        "Goals" -> GoalsScreen(store)
                        "Study plan" -> StudyPlanScreen(store, tasks)
                        "Risk calculator" -> { DetailAnalytics("Attendance", courses, tasks, store); RiskScreen(store) }
                        "GPA simulator" -> { DetailAnalytics("Grades", courses, tasks, store); GpaSimulatorScreen(store, courses) }
                        "Reminders" -> RemindersScreen(store)
                        "Study history" -> { DetailAnalytics("Study history", courses, tasks, store); SessionsScreen(store) }
                        else -> {
                            ToolsMenu(name) { destination -> page = destination }
                            Row {
                                Text("Dark theme", Modifier.weight(1f))
                                Switch(dark, { dark = it
                                    prefs.edit().putBoolean("dark", it).apply() })
                            }
                            Text("Data management", style = MaterialTheme.typography.titleLarge)
                            OutlinedButton(onClick = { confirmClear = true }, modifier = Modifier.fillMaxWidth()) {
                                Icon(Icons.Default.Delete, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text("Remove all academic data")
                            }
                            FilledTonalButton(
                                onClick = { confirmDemo = true },
                                enabled = !loadingDemo,
                                modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)
                            ) { Text(if (loadingDemo) "Generating…" else "Load random demo data") }
                            Text("Generate a new fictional semester and open its analytics.")
                            Text("Your student profile is retained when academic data is replaced or cleared.")
                            HorizontalDivider()
                            OutlinedButton(
                                onClick = { confirmSignOut = true },
                                enabled = !loadingDemo,
                                modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
                            ) { Text("Sign out") }
                            Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color(0xFF123C56))) {
                                Column(Modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    androidx.compose.foundation.Image(androidx.compose.ui.res.painterResource(com.studysync.R.drawable.ic_studysync), "StudySync", Modifier.size(72.dp))
                                    Text("StudySync", style = MaterialTheme.typography.headlineMedium, color = Color.White)
                                    Text("PLAN SMARTER. STUDY BETTER.", color = Color(0xFFA7E4DB))
                                    Text("Version 19 · v1.0.0", color = Color.White)
                                    HorizontalDivider(color = Color.White.copy(alpha = .25f))
                                    Text("Designed & Developed by", color = Color(0xFFC9DFEB))
                                    Text("Umar Shehzad", style = MaterialTheme.typography.titleLarge, color = Color.White)
                                    Text("Empowering students through technology.", color = Color(0xFFC9DFEB), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                                    Text("© 2026 StudySync. All rights reserved.", color = Color(0xFFC9DFEB), style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
}
