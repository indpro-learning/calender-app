package com.indpro.calendarapp.usecase

import com.indpro.calendarapp.domain.repository.EventRepository
import com.indpro.calendarapp.domain.usecase.DeleteEventUseCase
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test

class DeleteEventUseCaseTest {
    private lateinit var eventRepository: EventRepository
    private lateinit var useCase: DeleteEventUseCase

    @Before
    fun setup() {
        eventRepository = mockk()
        useCase = DeleteEventUseCase(eventRepository)
    }

    @Test
    fun `shouldDeleteEvent_whenInvoked`() = runTest {
        coEvery { eventRepository.deleteEvent("1") } returns Unit

        val result = useCase("1")

        assert(result.isSuccess)
        coVerify { eventRepository.deleteEvent("1") }
    }

    @Test
    fun `shouldReturnFailure_whenRepositoryThrows`() = runTest {
        coEvery { eventRepository.deleteEvent("1") } throws RuntimeException("Delete failed")

        val result = useCase("1")

        assert(result.isFailure)
    }
}
