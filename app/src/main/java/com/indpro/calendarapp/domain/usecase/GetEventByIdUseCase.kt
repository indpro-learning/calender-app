package com.indpro.calendarapp.domain.usecase

import com.indpro.calendarapp.domain.model.CalendarEvent
import com.indpro.calendarapp.domain.repository.EventRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetEventByIdUseCase @Inject constructor(
    private val eventRepository: EventRepository
) {
    operator fun invoke(id: String): Flow<CalendarEvent?> =
        eventRepository.getEventById(id)
}
