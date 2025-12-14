package com.indpro.calendarapp.domain.usecase

import com.indpro.calendarapp.domain.repository.EventRepository
import javax.inject.Inject

class DeleteEventUseCase @Inject constructor(
    private val eventRepository: EventRepository
) {
    suspend operator fun invoke(eventId: String): Result<Unit> = try {
        eventRepository.deleteEvent(eventId)
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }
}
