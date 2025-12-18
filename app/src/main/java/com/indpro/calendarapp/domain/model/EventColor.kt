package com.indpro.calendarapp.domain.model

import androidx.compose.ui.graphics.Color

enum class EventColor(val color: Color, val displayName: String) {
    NONE(Color.Transparent, "None"),
    DEFAULT(Color(0xFF5E7CE2), "Default"),
    RED(Color(0xFFE57373), "Red"),
    GREEN(Color(0xFF81C784), "Green"),
    BLUE(Color(0xFF64B5F6), "Blue"),
    PURPLE(Color(0xFFBA68C8), "Purple"),
    ORANGE(Color(0xFFFFB74D), "Orange"),
    YELLOW(Color(0xFFFFF176), "Yellow"),
    PINK(Color(0xFFF06292), "Pink")
}
