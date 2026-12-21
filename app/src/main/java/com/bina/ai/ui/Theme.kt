package com.bina.ai.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkScheme = darkColorScheme(
    primary = Color(0xFF00E5FF),
    onPrimary = Color.Black,
    secondary = Color(0xFF9C6BFF),
    background = Color(0xFF070B1A),
    onBackground = Color(0xFFE8EEFF),
    surface = Color(0xFF0F1530),
    onSurface = Color(0xFFE8EEFF),
    surfaceVariant = Color(0xFF1A2145),
    onSurfaceVariant = Color(0xFFB8C2E8)
)

private val LightScheme = lightColorScheme(
    primary = Color(0xFF0077B6),
    onPrimary = Color.White,
    secondary = Color(0xFF6A3FD6),
    background = Color(0xFFF4F7FF),
    onBackground = Color(0xFF0B1230),
    surface = Color.White,
    onSurface = Color(0xFF0B1230),
    surfaceVariant = Color(0xFFE3E9FF),
    onSurfaceVariant = Color(0xFF3A4570)
)

@Composable
fun BinaTheme(dark: Boolean, content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = if (dark) DarkScheme else LightScheme, content = content)
}
