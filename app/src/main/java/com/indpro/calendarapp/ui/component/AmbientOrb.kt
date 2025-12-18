package com.indpro.calendarapp.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp

@Composable
fun AmbientOrb(
    x: Dp,
    y: Dp,
    size: Dp,
    alpha: Float
) {
    val primary = MaterialTheme.colorScheme.primary
    Box(
        modifier = Modifier
            .offset(x, y)
            .size(size)
            .clip(CircleShape)
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        primary.copy(alpha = alpha),
                        Color.Transparent
                    )
                )
            )
    )
}
