package com.indpro.calendarapp.ui.theme

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.palette.graphics.Palette
import com.indpro.calendarapp.domain.model.PredefinedBackgrounds
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

data class DynamicTheme(
    val primary: Color = Color(0xFF6B8FCD),
    val secondary: Color = Color(0xFF8FAEF5),
    val background: Color = Color(0xFF0D1238),
    val surface: Color = Color(0xFF1A1F4A),
    val onSurface: Color = Color(0xFFE8F0FF),
    val accent: Color = Color(0xFF4A6FA5)
)

/**
 * Calculate appropriate text color based on background brightness
 * Uses WCAG luminance formula: bright backgrounds get dark text, dark backgrounds get light text
 */
internal fun getAdaptiveTextColor(backgroundColor: Color): Color {
    val luminance = backgroundColor.luminance()
    // Threshold at 0.25 - above is bright, below is dark
    return if (luminance > 0.25f) {
        Color.Black // Pure black text for bright backgrounds
    } else {
        Color(0xFFE8F0FF) // Light text for dark backgrounds
    }
}

/**
 * Maps background type to theme colors
 */
fun themeFromBackgroundIndex(solidColorIndex: Int): DynamicTheme {
    val colorData = PredefinedBackgrounds.solidColors.getOrNull(solidColorIndex)
        ?: PredefinedBackgrounds.solidColors[0]
    
    // Extract colors from gradient
    val colors = colorData.colors
    val darkColor = Color(colors[0])
    val midColor = Color(colors.getOrNull(1) ?: colors[0])
    val lightColor = Color(colors.lastOrNull() ?: colors[0])
    
    // Calculate accent by lightening the mid color
    val accent = Color(
        red = (lightColor.red * 0.7f + 0.3f).coerceIn(0f, 1f),
        green = (lightColor.green * 0.7f + 0.3f).coerceIn(0f, 1f),
        blue = (lightColor.blue * 0.7f + 0.3f).coerceIn(0f, 1f)
    )
    
    val surfaceColor = Color(
        red = (darkColor.red + 0.1f).coerceIn(0f, 1f),
        green = (darkColor.green + 0.1f).coerceIn(0f, 1f),
        blue = (darkColor.blue + 0.1f).coerceIn(0f, 1f),
        alpha = 0.8f
    )
    
    // Calculate adaptive text color based on background brightness
    val textColor = getAdaptiveTextColor(darkColor)
    
    return DynamicTheme(
        primary = midColor,
        secondary = lightColor,
        background = darkColor,
        surface = surfaceColor,
        onSurface = textColor,
        accent = accent
    )
}

/**
 * Extracts dynamic theme from image using Palette API
 * Handles both file:// URIs (persistent local files) and content:// URIs
 */
@Composable
fun rememberDynamicThemeFromImage(imageUri: String?): DynamicTheme {
    val context = LocalContext.current
    var theme by remember { mutableStateOf(DynamicTheme()) }
    
    LaunchedEffect(imageUri) {
        if (imageUri != null) {
            try {
                withContext(Dispatchers.IO) {
                    val bitmap = when {
                        // File URI (persistent local file stored in app directory)
                        imageUri.startsWith("/") || imageUri.startsWith("file://") -> {
                            val filePath = if (imageUri.startsWith("file://")) {
                                imageUri.removePrefix("file://")
                            } else {
                                imageUri
                            }
                            val file = File(filePath)
                            if (file.exists()) {
                                BitmapFactory.decodeFile(filePath)
                            } else {
                                null
                            }
                        }
                        // Content URI (temporary access, may fail on app restart)
                        else -> {
                            try {
                                val uri = Uri.parse(imageUri)
                                val inputStream = context.contentResolver.openInputStream(uri)
                                val bitmap = BitmapFactory.decodeStream(inputStream)
                                inputStream?.close()
                                bitmap
                            } catch (e: Exception) {
                                null
                            }
                        }
                    }
                    
                    if (bitmap != null) {
                        val palette = Palette.from(bitmap).generate()
                        
                        val vibrant = palette.vibrantSwatch?.rgb
                        val darkVibrant = palette.darkVibrantSwatch?.rgb
                        val lightVibrant = palette.lightVibrantSwatch?.rgb
                        val muted = palette.mutedSwatch?.rgb
                        val darkMuted = palette.darkMutedSwatch?.rgb
                        val lightMuted = palette.lightMutedSwatch?.rgb

                        // Compute average luminance of the image for adaptive text
                        var avgLuminance = 0f
                        try {
                            val scaled = Bitmap.createScaledBitmap(bitmap, 32, 32, true)
                            var acc = 0f
                            val count = 32 * 32
                            for (y in 0 until 32) {
                                for (x in 0 until 32) {
                                    val px = scaled.getPixel(x, y)
                                    val c = Color(px)
                                    acc += c.luminance()
                                }
                            }
                            avgLuminance = acc / count
                            scaled.recycle()
                        } catch (_: Exception) { }
                        
                        // Prefer a lighter background if image is bright
                        val candidateLight = Color(lightMuted ?: lightVibrant ?: (vibrant ?: 0xFFE0E0E0.toInt()))
                        val candidateDark = Color(darkMuted ?: darkVibrant ?: 0xFF0D1238.toInt())
                        val bgColor = if (avgLuminance > 0.6f) candidateLight else candidateDark
                        val surfaceColor = Color(muted ?: darkMuted ?: lightMuted ?: 0xFF1A1F4A.toInt())
                        
                        // Calculate adaptive text color based on image luminance (fallback to bgColor)
                        val textColor = if (avgLuminance > 0f) {
                            if (avgLuminance > 0.25f) Color.Black else Color(0xFFE8F0FF)
                        } else getAdaptiveTextColor(bgColor)
                        
                        theme = DynamicTheme(
                            primary = Color(vibrant ?: darkVibrant ?: 0xFF6B8FCD.toInt()),
                            secondary = Color(lightVibrant ?: vibrant ?: 0xFF8FAEF5.toInt()),
                            background = bgColor,
                            surface = surfaceColor,
                            onSurface = textColor,
                            accent = Color(vibrant ?: lightVibrant ?: 0xFF4A6FA5.toInt())
                        )
                        
                        bitmap.recycle()
                    }
                }
            } catch (e: Exception) {
                // Keep default theme if image loading fails
            }
        } else {
            // Reset to default
            theme = DynamicTheme()
        }
    }
    
    return theme
}

/**
 * CRITICAL: Animated theme wrapper that smoothly transitions colors
 * Apply this ONCE at app root, NOT per screen
 */
@Composable
fun AnimatedTheme(
    theme: DynamicTheme,
    content: @Composable () -> Unit
) {
    val colorScheme = AnimatedColorScheme(theme)

    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}

/**
 * Animated ColorScheme - ALL colors fade smoothly
 */
@Composable
private fun AnimatedColorScheme(theme: DynamicTheme): ColorScheme {
    return darkColorScheme(
        primary = animate(theme.primary),
        onPrimary = Color.White,
        primaryContainer = animate(theme.surface),
        onPrimaryContainer = animate(theme.onSurface),
        
        secondary = animate(theme.secondary),
        onSecondary = Color.White,
        secondaryContainer = animate(theme.surface.copy(alpha = 0.7f)),
        onSecondaryContainer = animate(theme.onSurface),
        
        tertiary = animate(theme.accent),
        onTertiary = Color.White,
        
        background = animate(theme.background),
        onBackground = animate(theme.onSurface),
        
        surface = animate(theme.surface),
        onSurface = animate(theme.onSurface),
        surfaceVariant = animate(theme.surface.copy(alpha = 0.8f)),
        onSurfaceVariant = animate(theme.onSurface.copy(alpha = 0.7f)),
        
        outline = animate(theme.secondary.copy(alpha = 0.5f)),
        outlineVariant = animate(theme.secondary.copy(alpha = 0.3f)),
        
        error = Color(0xFFCF6679),
        onError = Color.White,
        
        inversePrimary = animate(theme.primary),
        inverseSurface = animate(theme.surface),
        inverseOnSurface = animate(theme.onSurface),
        
        scrim = Color.Black
    )
}

@Composable
private fun animate(color: Color): Color =
    animateColorAsState(color, tween(600), label = "color").value
