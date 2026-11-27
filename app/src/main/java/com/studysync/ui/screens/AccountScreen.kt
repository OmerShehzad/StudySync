package com.studysync.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.layout.ContentScale
import android.graphics.BitmapFactory
import android.graphics.Bitmap
import java.io.File
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.draw.clip
import android.content.Context
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.studysync.R
import com.studysync.data.LocalAccounts
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun AccountScreen(accounts: LocalAccounts, enter: (String, String) -> Unit) {
    val context = LocalContext.current
    var name by remember { mutableStateOf("") }
    var university by remember { mutableStateOf("") }
    var programme by remember { mutableStateOf("") }
    var semester by remember { mutableStateOf("") }
    var level by remember { mutableStateOf("Bachelor’s") }
    var confirmation by remember { mutableStateOf("") }
    var mode by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var visible by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    var step by remember { mutableStateOf(1) }
    var photo by remember { mutableStateOf<Bitmap?>(null) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            runCatching {
                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
                val options = BitmapFactory.Options().apply { inSampleSize = (maxOf(bounds.outWidth, bounds.outHeight) / 512).coerceAtLeast(1) }
                photo = context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, options) }
            }.onFailure { error = "Unable to open photograph." }
        }
    }
    fun back() {
        error = ""
        if (mode == "New member" && step == 2) step = 1
        else { mode = ""; step = 1; password = ""; confirmation = "" }
    }
    BackHandler(mode.isNotEmpty() && !busy) { back() }
    val gradient = Brush.verticalGradient(listOf(Color(0xFF102F48), Color(0xFF245D83), Color(0xFF087D91)))
    val validEmail = android.util.Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()
    val personalValid = name.isNotBlank() && validEmail && password.length in 8..128 && password == confirmation
    val registering = mode == "New member"
    if (mode.isEmpty()) {
        BoxWithConstraints(Modifier.fillMaxSize().background(gradient).safeDrawingPadding()) {
            val screenHeight = maxHeight
            Column(
                Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).heightIn(min = screenHeight).padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceEvenly
            ) {
                Image(painterResource(R.drawable.ic_studysync), "StudySync", Modifier.size(144.dp))
                Text("StudySync", style = MaterialTheme.typography.displayMedium, color = Color.White)
                Text("PLAN SMARTER. STUDY BETTER.", color = Color(0xFFA7E4DB))
                Text("Your future starts with a plan.", style = MaterialTheme.typography.headlineMedium, color = Color.White, textAlign = TextAlign.Center)
                Text("Everything you need to organise your academic life in one intelligent workspace.", color = Color(0xFFD0E2EB), textAlign = TextAlign.Center)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    listOf("Plan" to Icons.Default.DateRange, "Track" to Icons.Default.Info, "Achieve" to Icons.Default.Star).forEach { (label, icon) ->
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(icon, null, tint = Color(0xFFA7E4DB), modifier = Modifier.size(32.dp))
                            Text(label, color = Color.White)
                        }
                    }
                }
                Button({ mode = "New member"; step = 1 }, Modifier.fillMaxWidth().heightIn(min = 56.dp), colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color(0xFF123C56))) { Text("Create an account") }
                OutlinedButton({ mode = "Existing member" }, Modifier.fillMaxWidth().heightIn(min = 56.dp), colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White), border = androidx.compose.foundation.BorderStroke(1.dp, Color.White)) { Text("Existing member · Sign in") }
                Text("Private. Personal. Productive.", color = Color.White)
                Text("Developed by Umar Shehzad · Version 19", color = Color(0xFFD0E2EB), textAlign = TextAlign.Center)
            }
        }
        return
    }
    BoxWithConstraints(Modifier.fillMaxSize().background(gradient).safeDrawingPadding().imePadding()) {
        val screenHeight = maxHeight
        Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).heightIn(min = screenHeight)) {
            Column(Modifier.fillMaxWidth().padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { back() }, enabled = !busy) { Icon(Icons.Default.ArrowBack, "Back", tint = Color.White) }
                    Spacer(Modifier.weight(1f))
                    Image(painterResource(R.drawable.ic_studysync), "StudySync", Modifier.size(48.dp))
                    Text("StudySync", color = Color.White)
                }
                Text(if (registering) "Build your future." else "Welcome back.", style = MaterialTheme.typography.headlineLarge, color = Color.White)
                Text(if (registering) "A smarter academic journey starts with you." else "Continue your academic journey.", color = Color(0xFFD0E2EB))
                if (registering) {
                    LinearProgressIndicator(progress = { step / 2f }, modifier = Modifier.fillMaxWidth(), color = Color(0xFF10B981), trackColor = Color.White.copy(alpha = .25f))
                    Text("Step $step of 2", color = Color.White)
                }
            }
            Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp), color = MaterialTheme.colorScheme.surface) {
                Column(Modifier.fillMaxWidth().padding(24.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text(if (!registering) "Sign in" else if (step == 1) "Create your account" else "Your academic profile", style = MaterialTheme.typography.headlineMedium)
                    Text(if (!registering) "Access your personal academic workspace." else if (step == 1) "Tell us a little about yourself." else "Personalise your university experience.")
                    if (registering && step == 1) {
                        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                            Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer, modifier = Modifier.size(80.dp)) {
                                val bitmap = photo
                                if (bitmap != null) Image(bitmap.asImageBitmap(), "Profile photo", Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                                else Box(contentAlignment = Alignment.Center) { Icon(Icons.Default.Person, null, Modifier.size(40.dp)) }
                            }
                            TextButton({ picker.launch("image/*") }, enabled = !busy) { Text("Add profile photograph (optional)") }
                        }
                        AccountField(name, { name = it }, "Full name", Icons.Default.Person, busy)
                    }
                    if (!registering || step == 1) {
                        AccountField(email, { email = it }, "Email address", Icons.Default.Email, busy, KeyboardType.Email)
                        OutlinedTextField(password, { password = it }, label = { Text("Password") }, singleLine = true, modifier = Modifier.fillMaxWidth(), enabled = !busy, shape = RoundedCornerShape(16.dp),
                            leadingIcon = { Icon(Icons.Default.Lock, null) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
                            trailingIcon = { TextButton({ visible = !visible }) { Text(if (visible) "Hide" else "Show") } })
                        if (registering) {
                            OutlinedTextField(confirmation, { confirmation = it }, label = { Text("Confirm password") }, singleLine = true, visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), leadingIcon = { Icon(Icons.Default.Lock, null) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password))
                            Text("Use at least 8 characters.")
                            if (password.isNotEmpty() && confirmation.isNotEmpty() && password != confirmation) Text("Passwords do not match.", color = MaterialTheme.colorScheme.error)
                            Button({ step = 2; error = "" }, Modifier.fillMaxWidth().heightIn(min = 56.dp), enabled = personalValid) { Text("Continue to academic details") }
                        }
                    }
                    if (registering && step == 2) {
                        AccountField(university, { university = it }, "University name", Icons.Default.Home, busy)
                        Text("Education level")
                        listOf("Bachelor’s", "Master’s", "Doctorate", "Other").chunked(2).forEach { pair ->
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                pair.forEach { option -> FilterChip(selected = level == option, onClick = { level = option }, label = { Text(option) }, enabled = !busy) }
                            }
                        }
                        AccountField(programme, { programme = it }, "Degree programme", Icons.Default.Star, busy)
                        AccountField(semester, { semester = it }, "Current semester (optional)", Icons.Default.DateRange, busy)
                    }
            if (error.isNotEmpty()) Text(error, color = MaterialTheme.colorScheme.error)
            if (!registering || step == 2) Button(onClick = {
                busy = true
                error = ""
                scope.launch {
                    val result = withContext(Dispatchers.IO) { runCatching {
                        if (mode == "New member") accounts.register(email, password) else accounts.signIn(email, password)
                    } }
                    busy = false
                    result.onSuccess { id ->
                        if (mode == "New member") {
                            com.studysync.data.AccountContext(context, id).getSharedPreferences("profile", Context.MODE_PRIVATE).edit()
                                .putString("name", name.trim()).putString("institution", university.trim())
                                .putString("programme", programme.trim()).putString("semester", semester.trim())
                                .putString("degreeLevel", level).putBoolean("registrationComplete", true).apply()
                        }
                        if (registering) photo?.let { bitmap ->
                            runCatching {
                                File(com.studysync.data.AccountContext(context, id).filesDir, "profile-photo.jpg").outputStream().use { bitmap.compress(Bitmap.CompressFormat.JPEG, 90, it) }
                            }
                        }
                        enter(id, email.trim())
                    }.onFailure { error = it.message ?: "Unable to continue." }
                }
            }, enabled = !busy && validEmail && password.length in 8..128 && (mode != "New member" || (name.isNotBlank() && university.isNotBlank() && programme.isNotBlank() && password == confirmation)), modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)) { Text(if (busy) "Please wait…" else if (registering) "Create my account" else "Sign in to StudySync") }
                    if (!registering) OutlinedButton({ mode = "New member"; step = 1; password = ""; error = "" }, Modifier.fillMaxWidth(), enabled = !busy) { Text("Create a new account") }
                    else if (step == 2) OutlinedButton({ back() }, Modifier.fillMaxWidth(), enabled = !busy) { Text("Previous step") }
                    Text("Your academic data stays on your device.", style = MaterialTheme.typography.bodySmall)
                    Text("StudySync · Version 19", modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center, style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}

@Composable
private fun AccountField(value: String, change: (String) -> Unit, label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, busy: Boolean, keyboard: KeyboardType = KeyboardType.Text) {
    OutlinedTextField(value, change, label = { Text(label) }, modifier = Modifier.fillMaxWidth(), singleLine = true, enabled = !busy, shape = RoundedCornerShape(16.dp), leadingIcon = { Icon(icon, null) }, keyboardOptions = KeyboardOptions(keyboardType = keyboard))
}
