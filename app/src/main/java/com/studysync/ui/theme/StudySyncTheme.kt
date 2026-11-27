package com.studysync.ui.theme

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

val AcademicBlue = Color(0xFF245D83)
val Indigo = Color(0xFF4F46E5)
val Emerald = Color(0xFF10B981)
val Amber = Color(0xFFF59E0B)

@Composable
fun StudySyncTheme(dark: Boolean, content: @Composable () -> Unit) {
    val colors = if (dark) {
        darkColorScheme(
            primary = Color(0xFF9BCBEE),
            secondary = Color(0xFFB9B5FF),
            tertiary = Emerald,
            background = Color(0xFF0F172A),
            surface = Color(0xFF1E293B),
            surfaceVariant = Color(0xFF263449),
            onSurface = Color(0xFFF8FAFC)
        )
    } else {
        lightColorScheme(
            primary = AcademicBlue,
            secondary = Indigo,
            tertiary = Emerald,
            background = Color(0xFFF8FAFC),
            surface = Color.White,
            surfaceVariant = Color(0xFFE8EFF6),
            onSurface = Color(0xFF0F172A)
        )
    }
    MaterialTheme(
        colorScheme = colors,
        shapes = Shapes(
            small = RoundedCornerShape(12.dp),
            medium = RoundedCornerShape(16.dp),
            large = RoundedCornerShape(20.dp)
        ),
        content = content
    )
}
