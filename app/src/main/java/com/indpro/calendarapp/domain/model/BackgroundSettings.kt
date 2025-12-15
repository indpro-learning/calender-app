package com.indpro.calendarapp.domain.model

import android.net.Uri

data class BackgroundSettings(
    val type: BackgroundType = BackgroundType.SOLID,
    val solidColorIndex: Int = 0,
    val imageUri: String? = null
)

enum class BackgroundType {
    SOLID,
    IMAGE
}

object PredefinedBackgrounds {
    val solidColors = listOf(
        SolidBackground("Dark Blue", listOf(0xFF0D1238, 0xFF1A1F4A, 0xFF252D5C, 0xFF1A1F4A)),
        SolidBackground("Deep Purple", listOf(0xFF1A0D38, 0xFF2A1A4A, 0xFF3A2D5C, 0xFF2A1A4A)),
        SolidBackground("Dark Green", listOf(0xFF0D2418, 0xFF1A3A2F, 0xFF254A3C, 0xFF1A3A2F)),
        SolidBackground("Midnight", listOf(0xFF0A0E1A, 0xFF141829, 0xFF1E2438, 0xFF141829)),
        SolidBackground("Deep Red", listOf(0xFF2B0D0D, 0xFF3A1A1A, 0xFF4A2525, 0xFF3A1A1A)),
        SolidBackground("Dark Teal", listOf(0xFF0D2B2B, 0xFF1A3A3A, 0xFF254A4A, 0xFF1A3A3A))
    )
}

data class SolidBackground(
    val name: String,
    val colors: List<Long>
)
