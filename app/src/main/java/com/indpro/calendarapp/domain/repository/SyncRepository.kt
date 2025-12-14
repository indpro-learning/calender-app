package com.indpro.calendarapp.domain.repository

import com.indpro.calendarapp.domain.model.CalendarEvent

interface SyncRepository {
    suspend fun syncPhoneCalendar(): Result<Unit>
    suspend fun syncOutlookCalendar(): Result<Unit>
    suspend fun resolveConflicts(localEvent: CalendarEvent, remoteEvent: CalendarEvent): CalendarEvent
}
