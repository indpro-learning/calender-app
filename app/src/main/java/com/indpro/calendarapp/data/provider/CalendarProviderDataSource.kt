package com.indpro.calendarapp.data.provider

import android.Manifest
import android.content.ContentResolver
import android.content.ContentUris
import android.content.ContentValues
import android.content.Context
import android.content.pm.PackageManager
import android.provider.CalendarContract
import androidx.core.content.ContextCompat
import com.indpro.calendarapp.domain.model.CalendarEvent
import com.indpro.calendarapp.domain.model.EventSource
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.ZoneId
import javax.inject.Inject

class CalendarProviderDataSource @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val contentResolver: ContentResolver = context.contentResolver

    fun hasCalendarPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.READ_CALENDAR
        ) == PackageManager.PERMISSION_GRANTED &&
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.WRITE_CALENDAR
                ) == PackageManager.PERMISSION_GRANTED
    }

    suspend fun readPhoneCalendarEvents(): List<CalendarEvent> = withContext(Dispatchers.IO) {
        if (!hasCalendarPermission()) {
            throw SecurityException("Calendar permissions not granted")
        }

        val events = mutableListOf<CalendarEvent>()
        val projection = arrayOf(
            CalendarContract.Events._ID,
            CalendarContract.Events.TITLE,
            CalendarContract.Events.DESCRIPTION,
            CalendarContract.Events.DTSTART,
            CalendarContract.Events.DTEND,
            CalendarContract.Events.EVENT_LOCATION,
            CalendarContract.Events.ALL_DAY
        )

        val cursor = contentResolver.query(
            CalendarContract.Events.CONTENT_URI,
            projection,
            null,
            null,
            "${CalendarContract.Events.DTSTART} DESC"
        )

        cursor?.use {
            val idIndex = it.getColumnIndex(CalendarContract.Events._ID)
            val titleIndex = it.getColumnIndex(CalendarContract.Events.TITLE)
            val descIndex = it.getColumnIndex(CalendarContract.Events.DESCRIPTION)
            val startIndex = it.getColumnIndex(CalendarContract.Events.DTSTART)
            val endIndex = it.getColumnIndex(CalendarContract.Events.DTEND)
            val locationIndex = it.getColumnIndex(CalendarContract.Events.EVENT_LOCATION)
            val allDayIndex = it.getColumnIndex(CalendarContract.Events.ALL_DAY)

            while (it.moveToNext()) {
                val id = it.getString(idIndex)
                val title = it.getString(titleIndex) ?: "Untitled"
                val description = it.getString(descIndex)
                val startMillis = it.getLong(startIndex)
                val endMillis = it.getLong(endIndex)
                val location = it.getString(locationIndex)
                val allDay = it.getInt(allDayIndex) == 1

                events.add(
                    CalendarEvent(
                        id = "phone_$id",
                        title = title,
                        description = description,
                        startTime = java.time.Instant.ofEpochMilli(startMillis)
                            .atZone(ZoneId.systemDefault())
                            .toLocalDateTime(),
                        endTime = java.time.Instant.ofEpochMilli(endMillis)
                            .atZone(ZoneId.systemDefault())
                            .toLocalDateTime(),
                        location = location,
                        isAllDay = allDay,
                        source = EventSource.PHONE_CALENDAR,
                        remoteId = id
                    )
                )
            }
        }

        events
    }

    suspend fun insertEventToPhoneCalendar(event: CalendarEvent): Long = withContext(Dispatchers.IO) {
        if (!hasCalendarPermission()) {
            throw SecurityException("Calendar permissions not granted")
        }

        val calendarId = getPrimaryCalendarId() ?: throw IllegalStateException("No calendar found")

        val values = ContentValues().apply {
            put(CalendarContract.Events.CALENDAR_ID, calendarId)
            put(CalendarContract.Events.TITLE, event.title)
            put(CalendarContract.Events.DESCRIPTION, event.description)
            put(
                CalendarContract.Events.DTSTART,
                event.startTime.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
            )
            put(
                CalendarContract.Events.DTEND,
                event.endTime.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
            )
            put(CalendarContract.Events.EVENT_LOCATION, event.location)
            put(CalendarContract.Events.ALL_DAY, if (event.isAllDay) 1 else 0)
            put(CalendarContract.Events.EVENT_TIMEZONE, ZoneId.systemDefault().id)
        }

        val uri = contentResolver.insert(CalendarContract.Events.CONTENT_URI, values)
        uri?.let { ContentUris.parseId(it) } ?: -1
    }

    suspend fun updateEventInPhoneCalendar(event: CalendarEvent): Int = withContext(Dispatchers.IO) {
        if (!hasCalendarPermission()) {
            throw SecurityException("Calendar permissions not granted")
        }

        val remoteId = event.remoteId?.toLongOrNull() ?: return@withContext 0

        val values = ContentValues().apply {
            put(CalendarContract.Events.TITLE, event.title)
            put(CalendarContract.Events.DESCRIPTION, event.description)
            put(
                CalendarContract.Events.DTSTART,
                event.startTime.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
            )
            put(
                CalendarContract.Events.DTEND,
                event.endTime.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
            )
            put(CalendarContract.Events.EVENT_LOCATION, event.location)
            put(CalendarContract.Events.ALL_DAY, if (event.isAllDay) 1 else 0)
        }

        val uri = ContentUris.withAppendedId(CalendarContract.Events.CONTENT_URI, remoteId)
        contentResolver.update(uri, values, null, null)
    }

    suspend fun deleteEventFromPhoneCalendar(remoteId: String): Int = withContext(Dispatchers.IO) {
        if (!hasCalendarPermission()) {
            throw SecurityException("Calendar permissions not granted")
        }

        val id = remoteId.toLongOrNull() ?: return@withContext 0
        val uri = ContentUris.withAppendedId(CalendarContract.Events.CONTENT_URI, id)
        contentResolver.delete(uri, null, null)
    }

    private fun getPrimaryCalendarId(): Long? {
        val projection = arrayOf(
            CalendarContract.Calendars._ID,
            CalendarContract.Calendars.IS_PRIMARY
        )

        val cursor = contentResolver.query(
            CalendarContract.Calendars.CONTENT_URI,
            projection,
            "${CalendarContract.Calendars.VISIBLE} = 1",
            null,
            null
        )

        cursor?.use {
            val idIndex = it.getColumnIndex(CalendarContract.Calendars._ID)
            val primaryIndex = it.getColumnIndex(CalendarContract.Calendars.IS_PRIMARY)

            while (it.moveToNext()) {
                if (it.getInt(primaryIndex) == 1) {
                    return it.getLong(idIndex)
                }
            }

            if (it.moveToFirst()) {
                return it.getLong(idIndex)
            }
        }

        return null
    }
}
