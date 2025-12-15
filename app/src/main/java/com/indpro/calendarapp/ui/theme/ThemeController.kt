package com.indpro.calendarapp.ui.theme

import com.indpro.calendarapp.data.local.BackgroundPreferences
import com.indpro.calendarapp.domain.model.BackgroundSettings
import com.indpro.calendarapp.domain.model.BackgroundType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

/**
 * ThemeController - Single source of truth for app theming
 * Maps background selection to dynamic theme colors
 */
class ThemeController(
    backgroundPreferences: BackgroundPreferences
) {
    val themeFlow: Flow<DynamicTheme> =
        backgroundPreferences.backgroundSettings
            .map { background ->
                themeFromBackground(background)
            }
            .distinctUntilChanged()
}

/**
 * Maps background settings to theme colors
 */
private fun themeFromBackground(background: BackgroundSettings): DynamicTheme {
    return when (background.type) {
        BackgroundType.SOLID -> {
            themeFromBackgroundIndex(background.solidColorIndex)
        }
        BackgroundType.IMAGE -> {
            // For images, use default theme (will be overridden by Palette extraction in UI layer)
            DynamicTheme()
        }
    }
}

fun defaultDynamicTheme() = DynamicTheme()
