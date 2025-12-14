package com.indpro.calendarapp.domain.usecase

import com.indpro.calendarapp.domain.model.CalendarEvent
import com.indpro.calendarapp.domain.repository.EventRepository
import javax.inject.Inject

class CreateEventUseCase @Inject constructor(
    private val eventRepository: EventRepository
) {
    suspend operator fun invoke(event: CalendarEvent): Result<Unit> = try {
        eventRepository.insertEvent(event)
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }
}
