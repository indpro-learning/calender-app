package com.indpro.calendarapp.data.mapper

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.indpro.calendarapp.data.local.EventEntity
import com.indpro.calendarapp.domain.model.*
import javax.inject.Inject

class EventMapper @Inject constructor() {
    
    private val gson = Gson()
    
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
        lastModified = entity.lastModified,
        reminders = gson.fromJson(
            entity.remindersJson,
            object : TypeToken<List<EventReminder>>() {}.type
        ) ?: emptyList(),
        alarms = gson.fromJson(
            entity.alarmsJson,
            object : TypeToken<List<EventAlarm>>() {}.type
        ) ?: emptyList(),
        color = EventColor.valueOf(entity.color),
        category = EventCategory.valueOf(entity.category),
        customCategory = entity.customCategory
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
        lastModified = domain.lastModified,
        remindersJson = gson.toJson(domain.reminders),
        alarmsJson = gson.toJson(domain.alarms),
        color = domain.color.name,
        category = domain.category.name,
        customCategory = domain.customCategory
    )
}
