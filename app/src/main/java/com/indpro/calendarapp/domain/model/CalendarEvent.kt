package com.indpro.calendarapp.domain.model

import java.time.LocalDateTime

data class CalendarEvent(
    val id: String,
    val title: String,
    val description: String? = null,
    val startTime: LocalDateTime,
    val endTime: LocalDateTime,
    val location: String? = null,
    val isAllDay: Boolean = false,
    val source: EventSource = EventSource.LOCAL,
    val remoteId: String? = null,
    val lastModified: LocalDateTime = LocalDateTime.now(),
    
    // Advanced Options
    val reminders: List<EventReminder> = emptyList(),
    val alarms: List<EventAlarm> = emptyList(),
    val color: EventColor = EventColor.NONE,
    val category: EventCategory = EventCategory.NONE,
    val customCategory: String? = null
)

enum class EventSource {
    LOCAL,
    PHONE_CALENDAR,
    OUTLOOK
}
