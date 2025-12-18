package com.indpro.calendarapp.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.indpro.calendarapp.data.local.BackgroundPreferences
import com.indpro.calendarapp.ui.screen.create.CreateEditEventScreen
import com.indpro.calendarapp.ui.screen.detail.EventDetailScreen
import com.indpro.calendarapp.ui.screen.home.HomeScreen
import com.indpro.calendarapp.ui.screen.settings.SettingsScreen

@Composable
fun AppNavHost(navController: NavHostController = rememberNavController()) {
    val context = LocalContext.current
    val backgroundPreferences = remember { BackgroundPreferences(context) }
    val view = LocalView.current
    
    // Theme is applied at app root via ThemeController (SOLID colors only)
    val controller = remember { com.indpro.calendarapp.ui.theme.ThemeController(backgroundPreferences) }
    val dynamicTheme by controller.themeFlow.collectAsState(
        initial = com.indpro.calendarapp.ui.theme.defaultDynamicTheme()
    )
    
    // Load background settings once
    val backgroundSettings = backgroundPreferences.backgroundSettings.collectAsState(
        initial = com.indpro.calendarapp.domain.model.BackgroundSettings()
    ).value
    
    // Use solid theme from ThemeController (image backgrounds disabled for now)
    val finalTheme = dynamicTheme
    
    // Apply system bar colors based on theme with luminance threshold
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? android.app.Activity)?.window ?: return@SideEffect
            window.statusBarColor = finalTheme.background.toArgb()
            window.navigationBarColor = finalTheme.background.toArgb()
            val bgLum = finalTheme.background.luminance()
            val useDarkIcons = bgLum > 0.25f
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = useDarkIcons
                isAppearanceLightNavigationBars = useDarkIcons
            }
        }
    }
    
    // Apply animated theme ONCE at app root
    com.indpro.calendarapp.ui.theme.AnimatedTheme(theme = finalTheme) {
        com.indpro.calendarapp.ui.component.AppBackground(backgroundSettings = backgroundSettings) {
            NavHost(navController = navController, startDestination = Screen.Login.route) {
                // Auth screens
                composable(Screen.Login.route) {
                    com.indpro.calendarapp.ui.screen.auth.LoginScreen(navController = navController)
                }
                composable(Screen.Register.route) {
                    com.indpro.calendarapp.ui.screen.auth.RegisterScreen(navController = navController)
                }
                
                // Main app screens
                composable(Screen.Home.route) {
                    HomeScreen(navController = navController)
                }
                composable(
                    route = Screen.EventDetail.route,
                    arguments = listOf(navArgument("eventId") { type = NavType.StringType })
                ) {
                    EventDetailScreen(navController = navController)
                }
                composable(
                    route = Screen.CreateEvent.route,
                    arguments = listOf(
                        navArgument("date") { 
                            type = NavType.StringType
                            nullable = true
                            defaultValue = null
                        },
                        navArgument("eventId") { 
                            type = NavType.StringType
                            nullable = true
                            defaultValue = null
                        }
                    )
                ) {
                    CreateEditEventScreen(navController = navController)
                }
                composable(Screen.Settings.route) {
                    SettingsScreen(navController = navController)
                }
                composable(Screen.AdvancedOptions.route) {
                    com.indpro.calendarapp.ui.screen.advancedoptions.AdvancedOptionsScreen(navController = navController)
                }
            }
        }
    }
}
