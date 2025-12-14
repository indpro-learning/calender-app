package com.indpro.calendarapp.usecase

import com.indpro.calendarapp.domain.model.CalendarEvent
import com.indpro.calendarapp.domain.model.EventSource
import com.indpro.calendarapp.domain.repository.EventRepository
import com.indpro.calendarapp.domain.usecase.CreateEventUseCase
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test
import java.time.LocalDateTime

class CreateEventUseCaseTest {
    private lateinit var eventRepository: EventRepository
    private lateinit var useCase: CreateEventUseCase

    private val testEvent = CalendarEvent(
        id = "1",
        title = "Test Event",
        startTime = LocalDateTime.now(),
        endTime = LocalDateTime.now().plusHours(1),
        source = EventSource.LOCAL
    )

    @Before
    fun setup() {
        eventRepository = mockk()
        useCase = CreateEventUseCase(eventRepository)
    }

    @Test
    fun `shouldInsertEvent_whenInvoked`() = runTest {
        coEvery { eventRepository.insertEvent(testEvent) } returns Unit

        val result = useCase(testEvent)

        assert(result.isSuccess)
        coVerify { eventRepository.insertEvent(testEvent) }
    }

    @Test
    fun `shouldReturnFailure_whenRepositoryThrows`() = runTest {
        coEvery { eventRepository.insertEvent(testEvent) } throws RuntimeException("Insert failed")

        val result = useCase(testEvent)

        assert(result.isFailure)
        assert(result.exceptionOrNull()?.message == "Insert failed")
    }
}
