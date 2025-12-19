package com.indpro.calendarapp.data.repository

import com.indpro.calendarapp.data.mapper.EventMapper
import com.indpro.calendarapp.data.provider.CalendarProviderDataSource
import com.indpro.calendarapp.data.remote.outlook.OutlookGraphApi
import com.indpro.calendarapp.data.remote.outlook.OutlookGraphEventDto
import com.indpro.calendarapp.data.remote.outlook.OutlookAuthService
import com.indpro.calendarapp.data.remote.outlook.toDomainOrNull
import com.indpro.calendarapp.domain.model.CalendarEvent
import com.indpro.calendarapp.domain.model.EventSource
import com.indpro.calendarapp.domain.repository.EventRepository
import com.indpro.calendarapp.domain.repository.SyncRepository
import kotlinx.coroutines.flow.first
import java.time.LocalDate
import java.time.OffsetDateTime
import java.time.format.DateTimeFormatter
import javax.inject.Inject
import android.util.Log

class SyncRepositoryImpl @Inject constructor(
    private val calendarProviderDataSource: CalendarProviderDataSource,
    private val eventRepository: EventRepository,
    private val eventMapper: EventMapper,
    private val outlookGraphApi: OutlookGraphApi,
    private val outlookAuthService: OutlookAuthService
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
            Log.d("OutlookSync", "Starting Outlook calendar sync...")
            val accounts = try { outlookAuthService.getAccounts() } catch (e: Exception) { 
                Log.e("OutlookSync", "Failed to get accounts: ${e.message}")
                emptyList() 
            }
            if (accounts.isEmpty()) {
                Log.w("OutlookSync", "No signed-in Outlook account")
                return Result.failure(IllegalStateException("No signed-in Outlook account"))
            }

            Log.d("OutlookSync", "Found ${accounts.size} account(s), getting token...")
            val auth = outlookAuthService.acquireTokenSilent(accounts.first())
            val bearer = "Bearer ${auth.accessToken}"
            Log.d("OutlookSync", "Token acquired, calling Graph API...")

            try {
                val response = outlookGraphApi.getEvents(bearer)
                Log.d("OutlookSync", "Graph API response: ${response.value.size} events")
                val events = response.value.mapNotNull { it.toDomainOrNull() }
                Log.d("OutlookSync", "Mapped ${events.size} events to domain model")

                events.forEach { remoteEvent ->
                    val existing = eventRepository.getEventById(remoteEvent.id).first()
                    if (existing == null) {
                        eventRepository.insertEvent(remoteEvent)
                    } else {
                        val resolved = resolveConflicts(existing, remoteEvent)
                        eventRepository.updateEvent(resolved)
                    }
                }
                Log.d("OutlookSync", "Sync completed successfully")
                Result.success(Unit)
            } catch (apiError: Exception) {
                Log.e("OutlookSync", "Graph API error: ${apiError.message}", apiError)
                Result.failure(apiError)
            }
        } catch (e: Exception) {
            Log.e("OutlookSync", "Sync failed: ${e.message}", e)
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
