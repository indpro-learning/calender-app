package com.indpro.calendarapp.ui.theme

import android.graphics.RenderEffect
import android.graphics.Shader
import android.os.Build
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * True glassmorphism effect with backdrop blur (Android 12+)
 * For older versions, falls back to translucent gradients
 */
fun Modifier.glassEffect(
    blurRadius: Dp = 20.dp,
    alpha: Float = 0.08f
) = this.composed {
    val modifier = this
        .clip(RoundedCornerShape(16.dp))
        .then(
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                Modifier.graphicsLayer {
                    renderEffect = RenderEffect.createBlurEffect(
                        blurRadius.toPx(),
                        blurRadius.toPx(),
                        Shader.TileMode.CLAMP
                    ).asComposeRenderEffect()
                }
            } else {
                Modifier
            }
        )
        .background(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color.White.copy(alpha = alpha * 1.5f),
                    Color.White.copy(alpha = alpha)
                )
            ),
            shape = RoundedCornerShape(16.dp)
        )
        .border(
            width = 1.dp,
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color.White.copy(alpha = alpha * 2f),
                    Color.White.copy(alpha = alpha * 1.2f)
                )
            ),
            shape = RoundedCornerShape(16.dp)
        )
    modifier
}

/**
 * Glass card - white glass with theme-aware surface tint
 */
fun Modifier.glassCard() = this.composed {
    val outline = MaterialTheme.colorScheme.outline
    
    this.drawBehind {
        // White glass background - increased opacity for better text contrast
        drawRoundRect(
            color = Color.White.copy(alpha = 0.35f),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(16.dp.toPx())
        )
        // Theme-aware border
        drawRoundRect(
            color = outline.copy(alpha = 0.4f),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(16.dp.toPx()),
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.5.dp.toPx())
        )
    }.clip(RoundedCornerShape(16.dp))
}

fun Modifier.glassCardLight() = this.composed {
    val outline = MaterialTheme.colorScheme.outline
    
    this.drawBehind {
        // White glass background - increased opacity for better text contrast
        drawRoundRect(
            color = Color.White.copy(alpha = 0.25f),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(12.dp.toPx())
        )
        // Theme-aware border
        drawRoundRect(
            color = outline.copy(alpha = 0.35f),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(12.dp.toPx()),
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.dp.toPx())
        )
    }.clip(RoundedCornerShape(12.dp))
}

fun Modifier.glassButton() = this.composed {
    val primary = MaterialTheme.colorScheme.primary
    
    this.drawBehind {
        // Add white base layer for better contrast
        drawRoundRect(
            color = Color.White.copy(alpha = 0.20f),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(12.dp.toPx())
        )
        // Tinted glass with theme primary
        drawRoundRect(
            color = primary.copy(alpha = 0.30f),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(12.dp.toPx())
        )
        // Border
        drawRoundRect(
            color = Color.White.copy(alpha = 0.35f),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(12.dp.toPx()),
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.5.dp.toPx())
        )
    }.clip(RoundedCornerShape(12.dp))
}

fun Modifier.glassTopBar() = this.composed {
    val surface = MaterialTheme.colorScheme.surface
    val outline = MaterialTheme.colorScheme.outline
    
    this.background(
        brush = Brush.verticalGradient(
            colors = listOf(
                surface.copy(alpha = 0.5f),
                surface.copy(alpha = 0.4f)
            )
        )
    ).border(
        width = 1.dp,
        color = outline.copy(alpha = 0.3f),
        shape = RoundedCornerShape(0.dp)
    )
}

fun Modifier.matteContainer() = this.composed {
    val surface = MaterialTheme.colorScheme.surface
    val outline = MaterialTheme.colorScheme.outline
    
    this.clip(RoundedCornerShape(16.dp))
        .background(
            brush = Brush.verticalGradient(
                colors = listOf(
                    surface.copy(alpha = 0.3f),
                    surface.copy(alpha = 0.25f),
                    surface.copy(alpha = 0.2f)
                )
            )
        )
        .border(
            width = 1.dp,
            color = outline.copy(alpha = 0.5f),
            shape = RoundedCornerShape(16.dp)
        )
}
