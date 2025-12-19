package com.indpro.calendarapp.viewmodel

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import com.indpro.calendarapp.domain.model.CalendarEvent
import com.indpro.calendarapp.domain.model.EventSource
import com.indpro.calendarapp.domain.repository.EventRepository
import com.indpro.calendarapp.domain.usecase.DeleteEventUseCase
import com.indpro.calendarapp.ui.viewmodel.EventDetailViewModel
import com.indpro.calendarapp.util.ReminderAlarmScheduler
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test
import java.time.LocalDateTime

@OptIn(ExperimentalCoroutinesApi::class)
class EventDetailViewModelTest {
    private val testDispatcher = StandardTestDispatcher()
    private lateinit var eventRepository: EventRepository
    private lateinit var deleteEventUseCase: DeleteEventUseCase
    private lateinit var reminderAlarmScheduler: ReminderAlarmScheduler
    private lateinit var savedStateHandle: SavedStateHandle
    private lateinit var viewModel: EventDetailViewModel

    private val testEvent = CalendarEvent(
        id = "test-id",
        title = "Test Event",
        startTime = LocalDateTime.now(),
        endTime = LocalDateTime.now().plusHours(1),
        source = EventSource.LOCAL
    )

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        eventRepository = mockk()
        deleteEventUseCase = mockk()
        reminderAlarmScheduler = mockk(relaxed = true)
        savedStateHandle = SavedStateHandle(mapOf("eventId" to "test-id"))
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `shouldLoadEvent_whenInitialized`() = runTest {
        coEvery { eventRepository.getEventById("test-id") } returns flowOf(testEvent)

        viewModel = EventDetailViewModel(eventRepository, deleteEventUseCase, reminderAlarmScheduler, savedStateHandle)
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.uiState.test {
            val state = awaitItem()
            assert(!state.isLoading)
            assert(state.event == testEvent)
            assert(state.error == null)
        }
    }

    @Test
    fun `shouldDeleteEvent_whenDeleteCalled`() = runTest {
        coEvery { eventRepository.getEventById("test-id") } returns flowOf(testEvent)
        coEvery { deleteEventUseCase("test-id") } returns Result.success(Unit)

        viewModel = EventDetailViewModel(eventRepository, deleteEventUseCase, reminderAlarmScheduler, savedStateHandle)
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.deleteEvent()
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.uiState.test {
            val state = awaitItem()
            assert(state.isDeleted)
        }

        coVerify { deleteEventUseCase("test-id") }
    }

    @Test
    fun `shouldShowError_whenEventNotFound`() = runTest {
        coEvery { eventRepository.getEventById("test-id") } returns flowOf(null)

        viewModel = EventDetailViewModel(eventRepository, deleteEventUseCase, reminderAlarmScheduler, savedStateHandle)
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.uiState.test {
            val state = awaitItem()
            assert(state.event == null)
            assert(state.error == "Event not found")
        }
    }
}
