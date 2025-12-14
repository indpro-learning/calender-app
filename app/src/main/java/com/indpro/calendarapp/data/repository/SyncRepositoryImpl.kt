package com.indpro.calendarapp.data.repository

import com.indpro.calendarapp.data.mapper.EventMapper
import com.indpro.calendarapp.data.provider.CalendarProviderDataSource
import com.indpro.calendarapp.domain.model.CalendarEvent
import com.indpro.calendarapp.domain.model.EventSource
import com.indpro.calendarapp.domain.repository.EventRepository
import com.indpro.calendarapp.domain.repository.SyncRepository
import kotlinx.coroutines.flow.first
import java.time.LocalDate
import javax.inject.Inject

class SyncRepositoryImpl @Inject constructor(
    private val calendarProviderDataSource: CalendarProviderDataSource,
    private val eventRepository: EventRepository,
    private val eventMapper: EventMapper
) : SyncRepository {
    override suspend fun syncPhoneCalendar(): Result<Unit> {
        return try {
            if (!calendarProviderDataSource.hasCalendarPermission()) {
                return Result.failure(SecurityException("Calendar permissions not granted"))
            }

            val phoneEvents = calendarProviderDataSource.readPhoneCalendarEvents()
            
            phoneEvents.forEach { phoneEvent ->
                val existingEvent = eventRepository.getEventById(phoneEvent.id).first()
                if (existingEvent == null) {
                    eventRepository.insertEvent(phoneEvent)
                } else {
                    val resolved = resolveConflicts(existingEvent, phoneEvent)
                    eventRepository.updateEvent(resolved)
                }
            }

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun syncOutlookCalendar(): Result<Unit> {
        return try {
            // TODO: Implement Outlook sync with Microsoft Graph API
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun resolveConflicts(
        localEvent: CalendarEvent,
        remoteEvent: CalendarEvent
    ): CalendarEvent {
        return if (localEvent.lastModified >= remoteEvent.lastModified) {
            localEvent
        } else {
            remoteEvent.copy(id = localEvent.id)
        }
    }
}
