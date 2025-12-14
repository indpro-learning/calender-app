package com.indpro.calendarapp.usecase

import com.indpro.calendarapp.domain.model.CalendarEvent
import com.indpro.calendarapp.domain.model.EventSource
import com.indpro.calendarapp.domain.repository.EventRepository
import com.indpro.calendarapp.domain.usecase.GetEventsForDateUseCase
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime

class GetEventsForDateUseCaseTest {
    private lateinit var eventRepository: EventRepository
    private lateinit var useCase: GetEventsForDateUseCase

    @Before
    fun setup() {
        eventRepository = mockk()
        useCase = GetEventsForDateUseCase(eventRepository)
    }

    @Test
    fun `shouldReturnEvents_forGivenDate`() = runTest {
        val date = LocalDate.now()
        val events = listOf(
            CalendarEvent(
                id = "1",
                title = "Event 1",
                startTime = LocalDateTime.now(),
                endTime = LocalDateTime.now().plusHours(1),
                source = EventSource.LOCAL
            ),
            CalendarEvent(
                id = "2",
                title = "Event 2",
                startTime = LocalDateTime.now(),
                endTime = LocalDateTime.now().plusHours(1),
                source = EventSource.LOCAL
            )
        )

        coEvery { eventRepository.getAllEventsForDate(date) } returns flowOf(events)

        val result = useCase(date).first()

        assert(result.size == 2)
        assert(result == events)
    }

    @Test
    fun `shouldReturnEmptyList_whenNoEvents`() = runTest {
        val date = LocalDate.now()

        coEvery { eventRepository.getAllEventsForDate(date) } returns flowOf(emptyList())

        val result = useCase(date).first()

        assert(result.isEmpty())
    }
}
