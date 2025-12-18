package com.indpro.calendarapp.domain.model

data class EventReminder(
    val minutesBefore: Int
) {
    companion object {
        val PRESETS = listOf(
            EventReminder(5),
            EventReminder(15),
            EventReminder(30),
            EventReminder(60),
            EventReminder(1440) // 1 day
        )
    }
}
