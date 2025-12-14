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
    val lastModified: LocalDateTime = LocalDateTime.now()
)

enum class EventSource {
    LOCAL,
    PHONE_CALENDAR,
    OUTLOOK
}
