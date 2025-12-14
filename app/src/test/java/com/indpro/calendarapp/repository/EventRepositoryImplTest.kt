package com.indpro.calendarapp.repository

import com.indpro.calendarapp.data.local.EventDao
import com.indpro.calendarapp.data.local.EventEntity
import com.indpro.calendarapp.data.mapper.EventMapper
import com.indpro.calendarapp.data.repository.EventRepositoryImpl
import com.indpro.calendarapp.domain.model.CalendarEvent
import com.indpro.calendarapp.domain.model.EventSource
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime

class EventRepositoryImplTest {
    private lateinit var eventDao: EventDao
    private lateinit var eventMapper: EventMapper
    private lateinit var repository: EventRepositoryImpl

    private val testEntity = EventEntity(
        id = "1",
        title = "Test Event",
        description = null,
        startTime = LocalDateTime.now(),
        endTime = LocalDateTime.now().plusHours(1),
        location = null,
        isAllDay = false,
        source = "LOCAL",
        remoteId = null,
        lastModified = LocalDateTime.now()
    )

    private val testEvent = CalendarEvent(
        id = "1",
        title = "Test Event",
        startTime = LocalDateTime.now(),
        endTime = LocalDateTime.now().plusHours(1),
        source = EventSource.LOCAL
    )

    @Before
    fun setup() {
        eventDao = mockk()
        eventMapper = mockk()
        repository = EventRepositoryImpl(eventDao, eventMapper)
    }

    @Test
    fun `shouldGetAllEventsForDate_andMapToDomain`() = runTest {
        val date = LocalDate.now()
        
        coEvery { eventDao.getEventsForDate(date.toString()) } returns flowOf(listOf(testEntity))
        every { eventMapper.toDomainModel(testEntity) } returns testEvent

        val result = repository.getAllEventsForDate(date).first()

        assert(result.size == 1)
        assert(result[0] == testEvent)
        coVerify { eventDao.getEventsForDate(date.toString()) }
    }

    @Test
    fun `shouldInsertEvent_afterMappingToEntity`() = runTest {
        every { eventMapper.toEntity(testEvent) } returns testEntity
        coEvery { eventDao.insertEvent(testEntity) } returns Unit

        repository.insertEvent(testEvent)

        coVerify { eventMapper.toEntity(testEvent) }
        coVerify { eventDao.insertEvent(testEntity) }
    }

    @Test
    fun `shouldDeleteEvent_byId`() = runTest {
        coEvery { eventDao.deleteEvent("1") } returns Unit

        repository.deleteEvent("1")

        coVerify { eventDao.deleteEvent("1") }
    }

    @Test
    fun `shouldSearchEvents_andMapResults`() = runTest {
        coEvery { eventDao.searchEvents("test") } returns flowOf(listOf(testEntity))
        every { eventMapper.toDomainModel(testEntity) } returns testEvent

        val result = repository.searchEvents("test").first()

        assert(result.size == 1)
        assert(result[0].title == "Test Event")
    }
}
