package com.indpro.calendarapp.domain.usecase

import com.indpro.calendarapp.domain.model.CalendarEvent
import com.indpro.calendarapp.domain.repository.EventRepository
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import javax.inject.Inject

class GetEventsForDateUseCase @Inject constructor(
    private val eventRepository: EventRepository
) {
    operator fun invoke(date: LocalDate): Flow<List<CalendarEvent>> =
        eventRepository.getAllEventsForDate(date)
}
