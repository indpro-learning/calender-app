package com.indpro.calendarapp.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * Glass morphism effect modifier for the dark blue theme
 */
fun Modifier.glassEffect(
    blurRadius: Float = 10f,
    alpha: Float = 0.15f
) = this.then(
    Modifier
        .background(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color.White.copy(alpha = alpha),
                    Color.White.copy(alpha = alpha * 0.7f)
                )
            ),
            shape = RoundedCornerShape(16.dp)
        )
        .border(
            width = 1.dp,
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.3f),
                    Color.White.copy(alpha = 0.1f)
                )
            ),
            shape = RoundedCornerShape(16.dp)
        )
)

fun Modifier.glassCard() = this.then(
    Modifier
        .clip(RoundedCornerShape(16.dp))
        .background(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color(0xFF1A1F4A).copy(alpha = 0.45f),
                    Color(0xFF0F1538).copy(alpha = 0.35f),
                    Color(0xFF1A1F4A).copy(alpha = 0.3f)
                )
            )
        )
        .border(
            width = 2.dp,
            brush = Brush.linearGradient(
                colors = listOf(
                    Color(0xFF8FAEF5).copy(alpha = 0.6f),  // Bright cyan-blue glow
                    Color.White.copy(alpha = 0.4f),
                    Color(0xFF6B8FCD).copy(alpha = 0.5f),
                    Color.White.copy(alpha = 0.3f),
                    Color(0xFF8FAEF5).copy(alpha = 0.6f)
                )
            ),
            shape = RoundedCornerShape(16.dp)
        )
)

fun Modifier.glassCardLight() = this.then(
    Modifier
        .clip(RoundedCornerShape(12.dp))
        .background(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color(0xFF252D5C).copy(alpha = 0.35f),
                    Color(0xFF1A1F4A).copy(alpha = 0.25f),
                    Color(0xFF252D5C).copy(alpha = 0.2f)
                )
            )
        )
        .border(
            width = 1.5.dp,
            brush = Brush.sweepGradient(
                colors = listOf(
                    Color(0xFF6B8FCD).copy(alpha = 0.5f),
                    Color.White.copy(alpha = 0.3f),
                    Color(0xFF8FAEF5).copy(alpha = 0.4f),
                    Color.White.copy(alpha = 0.25f),
                    Color(0xFF6B8FCD).copy(alpha = 0.5f)
                )
            ),
            shape = RoundedCornerShape(12.dp)
        )
)

fun Modifier.glassButton() = this.then(
    Modifier
        .clip(RoundedCornerShape(12.dp))
        .background(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color(0xFF6B8FCD).copy(alpha = 0.5f),
                    Color(0xFF4A6FA5).copy(alpha = 0.4f)
                )
            )
        )
        .border(
            width = 1.5.dp,
            color = Color.White.copy(alpha = 0.3f),
            shape = RoundedCornerShape(12.dp)
        )
)

fun Modifier.glassTopBar() = this.then(
    Modifier
        .background(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color(0xFF0F1538).copy(alpha = 0.95f),
                    Color(0xFF0A0E27).copy(alpha = 0.85f)
                )
            )
        )
        .border(
            width = 1.dp,
            brush = Brush.horizontalGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.1f),
                    Color.White.copy(alpha = 0.05f),
                    Color.White.copy(alpha = 0.1f)
                )
            ),
            shape = RoundedCornerShape(0.dp)
        )
)

fun Modifier.matteContainer() = this.then(
    Modifier
        .clip(RoundedCornerShape(16.dp))
        .background(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color(0xFF0F1538).copy(alpha = 0.6f),
                    Color(0xFF0A0E27).copy(alpha = 0.55f),
                    Color(0xFF0F1538).copy(alpha = 0.5f)
                )
            )
        )
        .border(
            width = 1.dp,
            color = Color(0xFF1A1F4A).copy(alpha = 0.5f),
            shape = RoundedCornerShape(16.dp)
        )
)
