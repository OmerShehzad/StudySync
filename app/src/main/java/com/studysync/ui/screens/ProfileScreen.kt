package com.studysync.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Alignment
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import android.graphics.BitmapFactory
import android.graphics.Bitmap
import java.io.File
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun ProfileScreen(
    initial: String,
    institution: String,
    programme: String,
    semester: String,
    welcome: Boolean,
    returning: Boolean = false,
    save: (String, String, String, String) -> Unit
) {
    var name by remember(initial) { mutableStateOf(initial) }
    var school by remember(institution) { mutableStateOf(institution) }
    var degree by remember(programme) { mutableStateOf(programme) }
    var term by remember(semester) { mutableStateOf(semester) }

    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("profile", 0) }
    var level by remember { mutableStateOf(prefs.getString("degreeLevel", "Bachelor’s") ?: "Bachelor’s") }
    var email by remember { mutableStateOf(prefs.getString("email", "") ?: "") }
    val photoFile = remember { File(context.filesDir, "profile-photo.jpg") }
    var photo by remember { mutableStateOf(BitmapFactory.decodeFile(photoFile.absolutePath)) }
    var photoError by remember { mutableStateOf("") }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            try {
                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
                val options = BitmapFactory.Options().apply {
                    inSampleSize = (maxOf(bounds.outWidth, bounds.outHeight) / 512).coerceAtLeast(1)
                }
                val bitmap = context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, options) }
                    ?: error("Cannot read photo")
                photoFile.outputStream().use { bitmap.compress(Bitmap.CompressFormat.JPEG, 90, it) }
                photo = bitmap
                photoError = ""
            } catch (e: Exception) { photoError = "Unable to open this photo." }
        }
    }
    if (welcome) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary)
        ) {
            Column(
                Modifier.fillMaxWidth().padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Image(
                    androidx.compose.ui.res.painterResource(com.studysync.R.drawable.ic_studysync),
                    "StudySync logo",
                    Modifier.size(88.dp)
                )
                Text("Welcome to StudySync", color = MaterialTheme.colorScheme.onPrimary,
                    style = MaterialTheme.typography.headlineSmall)
                Text("Plan smarter. Study better.", color = MaterialTheme.colorScheme.onPrimary)
            }
        }
        Text(if (returning) "Confirm your saved student details" else "Create your student profile",
            style = MaterialTheme.typography.titleLarge)
    }
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer, modifier = Modifier.size(104.dp)) {
            val bitmap = photo
            if (bitmap != null) Image(bitmap.asImageBitmap(), "Profile photo", Modifier.fillMaxSize().clip(CircleShape), contentScale = ContentScale.Crop)
            else Box(contentAlignment = Alignment.Center) { Text(name.take(1).uppercase(), style = MaterialTheme.typography.displayMedium) }
        }
        TextButton(onClick = { picker.launch("image/*") }) { Text("Choose profile photo") }
        if (photo != null) TextButton(onClick = { photoFile.delete(); photo = null }) { Text("Remove photo") }
        if (photoError.isNotEmpty()) Text(photoError, color = MaterialTheme.colorScheme.error)
    }
    Text(
        if (welcome) "Your academic details" else "Student profile",
        style = MaterialTheme.typography.headlineMedium
    )
    Text("Plan smarter. Study better.")
    Text(if (welcome) "Create your private student profile to get started." else "Your details are stored on this device.")

    OutlinedTextField(name, { name = it }, label = { Text("Full name") }, modifier = Modifier.fillMaxWidth())
    OutlinedTextField(email, { email = it }, label = { Text("Email address") }, modifier = Modifier.fillMaxWidth(), singleLine = true, readOnly = true)
    OutlinedTextField(school, { school = it }, label = { Text("University name") }, modifier = Modifier.fillMaxWidth())
    Text("Level of study", style = MaterialTheme.typography.titleMedium)
    listOf("Bachelor’s", "Master’s", "Doctorate", "Other").forEach { option ->
        Row(verticalAlignment = Alignment.CenterVertically) {
            RadioButton(selected = level == option, onClick = { level = option })
            Text(option)
        }
    }
    OutlinedTextField(degree, { degree = it }, label = { Text("Course / degree programme") }, modifier = Modifier.fillMaxWidth())
    OutlinedTextField(term, { term = it }, label = { Text("Semester") }, modifier = Modifier.fillMaxWidth())

    Button(
        onClick = {
            prefs.edit().putString("email", email.trim()).putString("degreeLevel", level).apply()
            save(name.trim(), school.trim(), degree.trim(), term.trim())
        },
        enabled = listOf(name, school, degree).all { it.isNotBlank() } && android.util.Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches(),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(if (returning) "Continue to dashboard" else if (welcome) "Continue to app tour" else "Save profile")
    }
}
