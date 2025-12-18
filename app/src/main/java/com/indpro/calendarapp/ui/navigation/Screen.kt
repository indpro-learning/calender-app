package com.indpro.calendarapp.ui.navigation

sealed class Screen(val route: String) {
    data object Login : Screen("login")
    data object Register : Screen("register")
    data object Home : Screen("home")
    data object EventDetail : Screen("event_detail/{eventId}") {
        fun createRoute(eventId: String) = "event_detail/$eventId"
    }
    data object CreateEvent : Screen("create_event?date={date}&eventId={eventId}") {
        fun createRoute(date: String? = null, eventId: String? = null): String {
            val params = mutableListOf<String>()
            if (date != null) params.add("date=$date")
            if (eventId != null) params.add("eventId=$eventId")
            return if (params.isEmpty()) "create_event" else "create_event?${params.joinToString("&")}"
        }
    }
    data object Settings : Screen("settings")
    data object AdvancedOptions : Screen("advanced_options")
}
