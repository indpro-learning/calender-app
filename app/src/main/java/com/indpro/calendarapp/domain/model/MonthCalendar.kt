package com.indpro.calendarapp.domain.model

import java.time.YearMonth

data class MonthCalendar(
    val yearMonth: YearMonth,
    val days: List<CalendarDay>,
    val events: Map<Int, List<CalendarEvent>>
)

data class CalendarDay(
    val day: Int,
    val isCurrentMonth: Boolean,
    val isToday: Boolean = false
)
