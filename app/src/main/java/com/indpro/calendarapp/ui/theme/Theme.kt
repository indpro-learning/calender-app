package com.indpro.calendarapp.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Color(0xFF0B57D0),
    onPrimary = Color.White,
    background = Color(0xFFF8FAFF),
    onBackground = Color(0xFF0F172A)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF5A9FFF),
    onPrimary = Color(0xFF002856),
    background = Color(0xFF0F172A),
    onBackground = Color(0xFFF8FAFF)
)

@Composable
fun CalendarAppTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = LightColors,
        content = content
    )
}
