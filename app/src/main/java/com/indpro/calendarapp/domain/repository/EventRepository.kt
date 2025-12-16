package com.indpro.calendarapp.domain.repository

import com.indpro.calendarapp.domain.model.CalendarEvent
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

interface EventRepository {
    fun getAllEventsForDate(date: LocalDate): Flow<List<CalendarEvent>>
    fun getEventById(id: String): Flow<CalendarEvent?>
    suspend fun insertEvent(event: CalendarEvent)
    suspend fun updateEvent(event: CalendarEvent)
    suspend fun deleteEvent(id: String)
    suspend fun deleteEventsBySource(source: String)
    fun searchEvents(query: String): Flow<List<CalendarEvent>>
}
