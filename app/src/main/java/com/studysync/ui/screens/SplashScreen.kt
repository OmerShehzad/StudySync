package com.studysync.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.animation.core.*
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.studysync.R

@Composable
fun SplashScreen() {
    val transition = rememberInfiniteTransition(label = "logo")
    val glow by transition.animateFloat(0.55f, 1f, infiniteRepeatable(tween(650), RepeatMode.Reverse), label = "logo pulse")
    Column(
        Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF245D83), Color(0xFF087D91)))),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Image(painterResource(R.drawable.ic_studysync), "StudySync logo", Modifier.size(112.dp).alpha(glow))
        Text("Welcome to", color = Color.White, style = MaterialTheme.typography.titleMedium)
        Text("StudySync", color = Color.White, style = MaterialTheme.typography.displaySmall)
        Text("Plan smarter. Study better.", color = Color.White)
        Spacer(Modifier.height(28.dp))
        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(28.dp))
        Spacer(Modifier.height(24.dp))
        Text("Version 19", color = Color.White)
    }
}
