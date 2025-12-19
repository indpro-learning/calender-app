package com.indpro.calendarapp.viewmodel

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import com.indpro.calendarapp.domain.model.CalendarEvent
import com.indpro.calendarapp.domain.usecase.CreateEventUseCase
import com.indpro.calendarapp.domain.usecase.UpdateEventUseCase
import com.indpro.calendarapp.ui.viewmodel.CreateEditEventViewModel
import com.indpro.calendarapp.util.ReminderAlarmScheduler
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test
import java.time.LocalTime

@OptIn(ExperimentalCoroutinesApi::class)
class CreateEditEventViewModelTest {
    private val testDispatcher = StandardTestDispatcher()
    private lateinit var createEventUseCase: CreateEventUseCase
    private lateinit var updateEventUseCase: UpdateEventUseCase
    private lateinit var getEventByIdUseCase: com.indpro.calendarapp.domain.usecase.GetEventByIdUseCase
    private lateinit var reminderAlarmScheduler: ReminderAlarmScheduler
    private lateinit var savedStateHandle: SavedStateHandle
    private lateinit var viewModel: CreateEditEventViewModel

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        createEventUseCase = mockk()
        updateEventUseCase = mockk()
        getEventByIdUseCase = mockk()
        reminderAlarmScheduler = mockk(relaxed = true)
        savedStateHandle = SavedStateHandle()
        
        // Mock Android Log
        mockkStatic(android.util.Log::class)
        every { android.util.Log.d(any(), any()) } returns 0
        every { android.util.Log.e(any(), any()) } returns 0
        
        // Mock getEventByIdUseCase to return empty flow (no event found)
        coEvery { getEventByIdUseCase(any()) } returns kotlinx.coroutines.flow.emptyFlow()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `shouldUpdateTitle_whenTitleChanged`() = runTest {
        viewModel = CreateEditEventViewModel(createEventUseCase, updateEventUseCase, getEventByIdUseCase, reminderAlarmScheduler, savedStateHandle)

        viewModel.updateTitle("New Title")

        viewModel.uiState.test {
            val state = awaitItem()
            assert(state.title == "New Title")
        }
    }

    @Test
    fun `shouldValidateAndSaveEvent_whenFormValid`() = runTest {
        coEvery { createEventUseCase(any()) } returns Result.success(Unit)

        viewModel = CreateEditEventViewModel(createEventUseCase, updateEventUseCase, getEventByIdUseCase, reminderAlarmScheduler, savedStateHandle)
        
        viewModel.updateTitle("Test Event")
        viewModel.updateDescription("Test Description")
        viewModel.saveEvent()
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.uiState.test {
            val state = awaitItem()
            assert(state.isSaved)
            assert(state.error == null)
        }

        coVerify { createEventUseCase(any()) }
    }

    @Test
    fun `shouldShowError_whenTitleEmpty`() = runTest {
        viewModel = CreateEditEventViewModel(createEventUseCase, updateEventUseCase, getEventByIdUseCase, reminderAlarmScheduler, savedStateHandle)
        
        viewModel.saveEvent()
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.uiState.test {
            val state = awaitItem()
            assert(!state.isSaved)
            assert(state.error == "Title is required")
        }
    }

    @Test
    fun `shouldShowError_whenEndTimeBeforeStartTime`() = runTest {
        viewModel = CreateEditEventViewModel(createEventUseCase, updateEventUseCase, getEventByIdUseCase, reminderAlarmScheduler, savedStateHandle)
        
        viewModel.updateTitle("Test Event")
        viewModel.updateStartTime(LocalTime.of(14, 0))
        viewModel.updateEndTime(LocalTime.of(12, 0))
        viewModel.saveEvent()

        viewModel.uiState.test {
            val state = awaitItem()
            assert(!state.isSaved)
            assert(state.error == "End time must be after start time")
        }
    }

    @Test
    fun `shouldToggleAllDay_whenCalled`() = runTest {
        viewModel = CreateEditEventViewModel(createEventUseCase, updateEventUseCase, getEventByIdUseCase, reminderAlarmScheduler, savedStateHandle)
        
        viewModel.toggleAllDay(true)

        viewModel.uiState.test {
            val state = awaitItem()
            assert(state.isAllDay)
        }
    }
}
