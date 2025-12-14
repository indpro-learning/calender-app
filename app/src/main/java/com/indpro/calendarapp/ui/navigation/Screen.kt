package com.indpro.calendarapp.ui.navigation

sealed class Screen(val route: String) {
    data object Home : Screen("home")
    data object EventDetail : Screen("event_detail/{eventId}") {
        fun createRoute(eventId: String) = "event_detail/$eventId"
    }
    data object CreateEvent : Screen("create_event?date={date}") {
        fun createRoute(date: String? = null) = if (date != null) "create_event?date=$date" else "create_event"
    }
    data object Settings : Screen("settings")
}
