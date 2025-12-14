package com.indpro.calendarapp.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.indpro.calendarapp.ui.screen.create.CreateEditEventScreen
import com.indpro.calendarapp.ui.screen.detail.EventDetailScreen
import com.indpro.calendarapp.ui.screen.home.HomeScreen
import com.indpro.calendarapp.ui.screen.settings.SettingsScreen

@Composable
fun AppNavHost(navController: NavHostController = rememberNavController()) {
    NavHost(navController = navController, startDestination = Screen.Home.route) {
        composable(Screen.Home.route) {
            HomeScreen(navController = navController)
        }
        composable(
            route = Screen.EventDetail.route,
            arguments = listOf(navArgument("eventId") { type = NavType.StringType })
        ) {
            EventDetailScreen(navController = navController)
        }
        composable(Screen.CreateEvent.route) {
            CreateEditEventScreen(navController = navController)
        }
        composable(Screen.Settings.route) {
            SettingsScreen(navController = navController)
        }
    }
}
