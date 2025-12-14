package com.indpro.calendarapp.domain.usecase

import com.indpro.calendarapp.domain.model.CalendarEvent
import com.indpro.calendarapp.domain.repository.EventRepository
import javax.inject.Inject

class UpdateEventUseCase @Inject constructor(
    private val eventRepository: EventRepository
) {
    suspend operator fun invoke(event: CalendarEvent): Result<Unit> = try {
        eventRepository.updateEvent(event)
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }
}
