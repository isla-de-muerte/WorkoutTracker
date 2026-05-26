package com.example.workouttracker.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val PurplePrimary = Color(0xFF6C5CE7)
val PurpleSecondary = Color(0xFF8E7CFF)
val PurpleLight = Color(0xFFEDEBFF)
val DarkBackground = Color(0xFF111318)
val LightBackground = Color(0xFFF7F7FB)
val CardLight = Color(0xFFFFFFFF)
val CardDark = Color(0xFF1B1D24)
val SuccessGreen = Color(0xFF00B894)
val WarningOrange = Color(0xFFFFB142)
val ErrorRed = Color(0xFFE74C3C)

private val LightColors = lightColorScheme(
    primary = PurplePrimary,
    onPrimary = Color.White,
    secondary = PurpleSecondary,
    onSecondary = Color.White,
    background = LightBackground,
    onBackground = Color(0xFF17171C),
    surface = CardLight,
    onSurface = Color(0xFF17171C),
    surfaceVariant = Color(0xFFEFEFF7),
    onSurfaceVariant = Color(0xFF555565),
    primaryContainer = PurpleLight,
    onPrimaryContainer = PurplePrimary,
    error = ErrorRed
)

private val DarkColors = darkColorScheme(
    primary = PurpleSecondary,
    onPrimary = Color.White,
    secondary = PurplePrimary,
    onSecondary = Color.White,
    background = DarkBackground,
    onBackground = Color.White,
    surface = CardDark,
    onSurface = Color.White,
    surfaceVariant = Color(0xFF252833),
    onSurfaceVariant = Color(0xFFB8B8C7),
    primaryContainer = Color(0xFF342B68),
    onPrimaryContainer = Color(0xFFEDEBFF),
    error = Color(0xFFFF7675)
)

@Composable
fun WorkoutTrackerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = androidx.compose.material3.Typography(),
        content = content
    )
}