package com.studysync.ui.screens

import android.content.Intent
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.studysync.data.*
import com.studysync.ui.components.*
import com.studysync.domain.GradeMetrics
import java.io.File

@Composable
fun ReportsScreen(courses: List<Course>, tasks: List<Assignment>, store: StudyRecords) {
    val context = LocalContext.current
    var error by remember { mutableStateOf("") }
    val grades = store.items("Grades")
    val gpa = GradeMetrics.weightedGpa(courses.mapNotNull { course ->
        grades.firstOrNull { it.title == course.name }?.let { it.value to course.credits }
    })
    val attendance = store.items("Attendance")
    val attendanceText = if (attendance.isEmpty()) "Not recorded" else "%.1f%%".format(attendance.map { it.value }.average() * 100)
    val metrics = listOf("Courses" to courses.size.toString(), "Assignments completed" to "${tasks.count { it.done }} / ${tasks.size}", "GPA" to (gpa?.let { "%.2f / 4".format(it) } ?: "Not recorded"), "Attendance" to attendanceText, "Study hours" to "%.1f".format(store.items("Study history").sumOf { it.value } / 60))
    val lines = metrics.map { "${it.first}: ${it.second}" } + courses.map { course ->
        val items = tasks.filter { it.courseId == course.id }
        "${course.code} | ${course.name}: ${items.count { it.done }} / ${items.size} tasks"
    }
    Text("Academic report", style = MaterialTheme.typography.headlineMedium)
    Text("Performance summary · ${java.time.LocalDate.now()}")
    ElevatedCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            metrics.forEach { (label, value) ->
                Row(Modifier.fillMaxWidth()) {
                    Text(label, Modifier.weight(1f))
                    Text(value, style = MaterialTheme.typography.titleMedium)
                }
                HorizontalDivider()
            }
        }
    }
    DetailAnalytics("Assignments", courses, tasks, store)
    DetailAnalytics("Attendance", courses, tasks, store)
    Button(modifier = Modifier.fillMaxWidth(), onClick = {
        try {
            val folder = File(context.cacheDir, "reports").apply { mkdirs() }
            val file = File(folder, "StudySync-${java.util.UUID.randomUUID()}-academic-report.pdf")
            val pdf = PdfDocument()
            try {
                val paint = Paint(Paint.ANTI_ALIAS_FLAG)
                lines.chunked(27).forEachIndexed { index, chunk ->
                    val page = pdf.startPage(PdfDocument.PageInfo.Builder(595, 842, index + 1).create())
                    paint.color = android.graphics.Color.rgb(36, 93, 131)
                    page.canvas.drawRect(0f, 0f, 595f, 100f, paint)
                    paint.color = android.graphics.Color.WHITE
                    paint.textSize = 24f
                    page.canvas.drawText("StudySync | Academic report", 32f, 48f, paint)
                    paint.textSize = 12f
                    page.canvas.drawText(java.time.LocalDate.now().toString(), 32f, 75f, paint)
                    paint.color = android.graphics.Color.DKGRAY
                    chunk.forEachIndexed { row, line ->
                        paint.textSize = 12f
                        val count = paint.breakText(line, true, 530f, null)
                        page.canvas.drawText(line.take(count), 32f, 135f + row * 24f, paint)
                    }
                    pdf.finishPage(page)
                }
                file.outputStream().use { pdf.writeTo(it) }
            } finally {
                pdf.close()
            }
            val uri = FileProvider.getUriForFile(context, context.packageName + ".reports", file)
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(intent, "Share PDF report"))
            error = ""
        } catch (e: Exception) { error = "Unable to create or share the report." }
    }) { Text("Share PDF report") }
    if (error.isNotEmpty()) Text(error, color = MaterialTheme.colorScheme.error)
}
