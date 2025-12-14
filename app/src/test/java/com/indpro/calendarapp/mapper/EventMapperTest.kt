package com.indpro.calendarapp.mapper

import com.indpro.calendarapp.data.local.EventEntity
import com.indpro.calendarapp.data.mapper.EventMapper
import com.indpro.calendarapp.domain.model.CalendarEvent
import com.indpro.calendarapp.domain.model.EventSource
import org.junit.Before
import org.junit.Test
import java.time.LocalDateTime

class EventMapperTest {
    private lateinit var mapper: EventMapper

    @Before
    fun setup() {
        mapper = EventMapper()
    }

    @Test
    fun `shouldMapEntityToDomain_correctly`() {
        val now = LocalDateTime.now()
        val entity = EventEntity(
            id = "1",
            title = "Test Event",
            description = "Description",
            startTime = now,
            endTime = now.plusHours(1),
            location = "Location",
            isAllDay = false,
            source = "LOCAL",
            remoteId = null,
            lastModified = now
        )

        val domain = mapper.toDomainModel(entity)

        assert(domain.id == "1")
        assert(domain.title == "Test Event")
        assert(domain.description == "Description")
        assert(domain.location == "Location")
        assert(domain.source == EventSource.LOCAL)
        assert(!domain.isAllDay)
    }

    @Test
    fun `shouldMapDomainToEntity_correctly`() {
        val now = LocalDateTime.now()
        val domain = CalendarEvent(
            id = "1",
            title = "Test Event",
            description = "Description",
            startTime = now,
            endTime = now.plusHours(1),
            location = "Location",
            isAllDay = true,
            source = EventSource.PHONE_CALENDAR,
            remoteId = "remote-1"
        )

        val entity = mapper.toEntity(domain)

        assert(entity.id == "1")
        assert(entity.title == "Test Event")
        assert(entity.description == "Description")
        assert(entity.location == "Location")
        assert(entity.source == "PHONE_CALENDAR")
        assert(entity.remoteId == "remote-1")
        assert(entity.isAllDay)
    }

    @Test
    fun `shouldHandleNullFields_correctly`() {
        val now = LocalDateTime.now()
        val entity = EventEntity(
            id = "1",
            title = "Test",
            description = null,
            startTime = now,
            endTime = now.plusHours(1),
            location = null,
            isAllDay = false,
            source = "LOCAL",
            remoteId = null,
            lastModified = now
        )

        val domain = mapper.toDomainModel(entity)

        assert(domain.description == null)
        assert(domain.location == null)
        assert(domain.remoteId == null)
    }
}
