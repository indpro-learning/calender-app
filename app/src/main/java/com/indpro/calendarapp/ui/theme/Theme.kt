package com.indpro.calendarapp.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Glass UI Dark Blue Theme Colors
val DarkBlue900 = Color(0xFF0A0E27)
val DarkBlue800 = Color(0xFF0F1538)
val DarkBlue700 = Color(0xFF1A1F4A)
val DarkBlue600 = Color(0xFF252D5C)
val Blue500 = Color(0xFF4A6FA5)
val Blue400 = Color(0xFF6B8FCD)
val Blue300 = Color(0xFF8FAEF5)
val Blue200 = Color(0xFFB3C7FF)
val GlassWhite = Color(0xFFE8F0FF)
val GlassWhiteSecondary = Color(0xFFB8C9E8)

private val DarkBlueColorScheme = darkColorScheme(
    primary = Blue400,
    onPrimary = DarkBlue900,
    primaryContainer = DarkBlue700,
    onPrimaryContainer = Blue200,
    secondary = Blue300,
    onSecondary = DarkBlue800,
    secondaryContainer = DarkBlue600,
    onSecondaryContainer = Blue200,
    tertiary = Blue500,
    onTertiary = GlassWhite,
    background = DarkBlue900,
    onBackground = GlassWhite,
    surface = DarkBlue800,
    onSurface = GlassWhite,
    surfaceVariant = DarkBlue700,
    onSurfaceVariant = GlassWhiteSecondary,
    outline = Blue500,
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005)
)

@Composable
fun CalendarAppTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = DarkBlueColorScheme,
        content = content
    )
}
