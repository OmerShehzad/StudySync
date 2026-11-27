package com.studysync.ui.components

import android.graphics.BitmapFactory
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import java.io.File

fun courseColor(name: String): Color {
    val palette = listOf(Color(0xFF2563EB), Color(0xFF0D9488), Color(0xFF7C3AED), Color(0xFFD97706), Color(0xFFDB2777), Color(0xFF0891B2), Color(0xFF9333EA), Color(0xFFB45309), Color(0xFF15803D), Color(0xFFBE123C))
    val index = com.studysync.data.DemoData.subjects.indexOfFirst { it.equals(name, true) }
    return palette[if (index >= 0) index else Math.floorMod(name.lowercase().hashCode(), palette.size)]
}

@Composable
fun StudentAvatar(name: String, size: Int = 56) {
    val context = LocalContext.current
    val photo = remember { BitmapFactory.decodeFile(File(context.filesDir, "profile-photo.jpg").absolutePath) }
    Surface(modifier = Modifier.size(size.dp), shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer) {
        if (photo != null) {
            Image(photo.asImageBitmap(), "Student photo", Modifier.fillMaxSize().clip(CircleShape), contentScale = ContentScale.Crop)
        } else {
            Box(contentAlignment = Alignment.Center) {
                Text(name.split(" ").filter { it.isNotBlank() }.take(2).joinToString("") { it.take(1).uppercase() }, style = MaterialTheme.typography.titleLarge)
            }
        }
    }
}

@Composable
fun ExploreCard(title: String, subtitle: String, onClick: () -> Unit) {
    ElevatedCard(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text("›", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
        }
    }
}

@Composable
fun SubjectIcon(name: String, size: Int = 48) {
    val symbol = when {
        name.contains("Machine Learning", true) -> Icons.Default.Psychology
        name.contains("Data Science", true) -> Icons.Default.Analytics
        name.contains("Software Engineering", true) -> Icons.Default.Code
        name.contains("Database", true) -> Icons.Default.Storage
        name.contains("Research", true) -> Icons.Default.Science
        name.contains("Artificial Intelligence", true) -> Icons.Default.SmartToy
        name.contains("Software Testing", true) -> Icons.Default.Code
        name.contains("Data Structures", true) -> Icons.Default.Code
        name.contains("Data Mining", true) -> Icons.Default.Analytics
        name.contains("Statistics", true) -> Icons.Default.Analytics
        else -> Icons.Default.School
    }
    val color = courseColor(name)
    Surface(shape = RoundedCornerShape(18.dp), color = color.copy(alpha = 0.13f), modifier = Modifier.size(size.dp)) {
        Box(contentAlignment = Alignment.Center) {
            Icon(symbol, contentDescription = null, tint = color, modifier = Modifier.size((size / 2).dp))
        }
    }
}
