package com.indpro.calendarapp.data.remote.outlook

import retrofit2.http.GET
import retrofit2.http.Header

data class OutlookGraphListResponse<T>(val value: List<T>)

data class OutlookGraphDateTimeTimeZone(
    val dateTime: String,
    val timeZone: String
)

data class OutlookGraphLocation(
    val displayName: String?
)

data class OutlookGraphEventDto(
    val id: String,
    val subject: String?,
    val bodyPreview: String?,
    val start: OutlookGraphDateTimeTimeZone?,
    val end: OutlookGraphDateTimeTimeZone?,
    val location: OutlookGraphLocation?,
    val isAllDay: Boolean?,
    val lastModifiedDateTime: String?
)

interface OutlookGraphApi {
    @GET("v1.0/me/events?%24top=100&%24select=id,subject,bodyPreview,start,end,location,isAllDay,lastModifiedDateTime")
    suspend fun getEvents(@Header("Authorization") bearer: String): OutlookGraphListResponse<OutlookGraphEventDto>
}

// Mapping helper kept near DTO for simplicity
fun OutlookGraphEventDto.toDomainOrNull(): com.indpro.calendarapp.domain.model.CalendarEvent? {
    return try {
        val startLdt = parseDate(start?.dateTime)
        val endLdt = parseDate(end?.dateTime)
        if (startLdt == null || endLdt == null) return null
        com.indpro.calendarapp.domain.model.CalendarEvent(
            id = id,
            title = subject ?: "(No title)",
            description = bodyPreview,
            startTime = startLdt,
            endTime = endLdt,
            location = location?.displayName,
            isAllDay = isAllDay ?: false,
            source = com.indpro.calendarapp.domain.model.EventSource.OUTLOOK,
            remoteId = id,
            lastModified = parseDate(lastModifiedDateTime) ?: startLdt
        )
    } catch (e: Exception) { null }
}

private fun parseDate(value: String?): java.time.LocalDateTime? {
    if (value.isNullOrBlank()) return null
    return try {
        java.time.OffsetDateTime.parse(value).toLocalDateTime()
    } catch (e: Exception) {
        try { java.time.LocalDateTime.parse(value) } catch (_: Exception) { null }
    }
}
