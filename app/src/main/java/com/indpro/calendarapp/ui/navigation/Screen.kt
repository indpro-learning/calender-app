package com.indpro.calendarapp.ui.navigation

sealed class Screen(val route: String) {
    data object Home : Screen("home")
    data object EventDetail : Screen("event_detail/{eventId}") {
        fun createRoute(eventId: String) = "event_detail/$eventId"
    }
    data object CreateEvent : Screen("create_event")
    data object Settings : Screen("settings")
}
