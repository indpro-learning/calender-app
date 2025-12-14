package com.indpro.calendarapp.data.mapper

import com.indpro.calendarapp.data.local.EventEntity
import com.indpro.calendarapp.domain.model.CalendarEvent
import com.indpro.calendarapp.domain.model.EventSource
import javax.inject.Inject

class EventMapper @Inject constructor() {
    fun toDomainModel(entity: EventEntity): CalendarEvent = CalendarEvent(
        id = entity.id,
        title = entity.title,
        description = entity.description,
        startTime = entity.startTime,
        endTime = entity.endTime,
        location = entity.location,
        isAllDay = entity.isAllDay,
        source = EventSource.valueOf(entity.source),
        remoteId = entity.remoteId,
        lastModified = entity.lastModified
    )

    fun toEntity(domain: CalendarEvent): EventEntity = EventEntity(
        id = domain.id,
        title = domain.title,
        description = domain.description,
        startTime = domain.startTime,
        endTime = domain.endTime,
        location = domain.location,
        isAllDay = domain.isAllDay,
        source = domain.source.name,
        remoteId = domain.remoteId,
        lastModified = domain.lastModified
    )
}
