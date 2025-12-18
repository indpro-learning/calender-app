package com.indpro.calendarapp.data.repository

import com.indpro.calendarapp.data.local.EventDao
import com.indpro.calendarapp.data.mapper.EventMapper
import com.indpro.calendarapp.domain.model.CalendarEvent
import com.indpro.calendarapp.domain.repository.EventRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import javax.inject.Inject

class EventRepositoryImpl @Inject constructor(
    private val eventDao: EventDao,
    private val eventMapper: EventMapper
) : EventRepository {
    override fun getAllEventsForDate(date: LocalDate): Flow<List<CalendarEvent>> =
        eventDao.getEventsForDate(date.toString())
            .map { entities ->
                entities.map { eventMapper.toDomainModel(it) }
            }
            .flowOn(Dispatchers.IO)

    override fun getEventById(id: String): Flow<CalendarEvent?> =
        eventDao.getEventById(id)
            .map { entity ->
                entity?.let { eventMapper.toDomainModel(it) }
            }
            .flowOn(Dispatchers.IO)

    override suspend fun insertEvent(event: CalendarEvent) {
        eventDao.insertEvent(eventMapper.toEntity(event))
    }

    override suspend fun updateEvent(event: CalendarEvent) {
        eventDao.updateEvent(eventMapper.toEntity(event))
    }

    override suspend fun deleteEvent(id: String) {
        eventDao.deleteEvent(id)
    }

    override suspend fun deleteEventsBySource(source: String) {
        eventDao.deleteEventsBySource(source)
    }

    override fun searchEvents(query: String): Flow<List<CalendarEvent>> =
        eventDao.searchEvents(query)
            .map { entities ->
                entities.map { eventMapper.toDomainModel(it) }
            }
            .flowOn(Dispatchers.IO)
}
