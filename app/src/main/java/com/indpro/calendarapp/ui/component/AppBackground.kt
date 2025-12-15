package com.indpro.calendarapp.ui.component

import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import coil.compose.rememberAsyncImagePainter
import com.indpro.calendarapp.domain.model.BackgroundSettings
import com.indpro.calendarapp.domain.model.BackgroundType
import com.indpro.calendarapp.domain.model.PredefinedBackgrounds
import java.io.File

/**
 * App background renderer - ONLY renders background, NO theming
 * Theming is handled at app root by ThemeController + AnimatedTheme
 */
@Composable
fun AppBackground(
    backgroundSettings: BackgroundSettings,
    content: @Composable () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        // Render background only
        when (backgroundSettings.type) {
            BackgroundType.SOLID -> {
                val colors = PredefinedBackgrounds.solidColors.getOrNull(backgroundSettings.solidColorIndex)
                    ?: PredefinedBackgrounds.solidColors[0]
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            brush = Brush.verticalGradient(
                                colors = colors.colors.map { Color(it) }
                            )
                        )
                )
            }
            BackgroundType.IMAGE -> {
                if (backgroundSettings.imageUri != null) {
                    // Convert file path to URI if needed
                    val imageSource = if (backgroundSettings.imageUri.startsWith("/")) {
                        Uri.fromFile(File(backgroundSettings.imageUri))
                    } else {
                        backgroundSettings.imageUri
                    }
                    
                    Image(
                        painter = rememberAsyncImagePainter(imageSource),
                        contentDescription = "Background",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    // Fallback to default solid
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                brush = Brush.verticalGradient(
                                    colors = PredefinedBackgrounds.solidColors[0].colors.map { Color(it) }
                                )
                            )
                    )
                }
            }
        }
        content()
    }
}
