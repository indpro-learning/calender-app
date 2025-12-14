package com.indpro.calendarapp.viewmodel

import app.cash.turbine.test
import com.indpro.calendarapp.domain.model.CalendarEvent
import com.indpro.calendarapp.domain.model.EventSource
import com.indpro.calendarapp.domain.usecase.GetEventsForDateUseCase
import com.indpro.calendarapp.ui.viewmodel.HomeViewModel
import io.mockk.coEvery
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
import java.time.LocalDate
import java.time.LocalDateTime

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {
    private val testDispatcher = StandardTestDispatcher()
    private lateinit var getEventsForDateUseCase: GetEventsForDateUseCase
    private lateinit var viewModel: HomeViewModel

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        getEventsForDateUseCase = mockk()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `shouldLoadEvents_whenInitialized`() = runTest {
        val mockEvents = listOf(
            CalendarEvent(
                id = "1",
                title = "Test Event",
                startTime = LocalDateTime.now(),
                endTime = LocalDateTime.now().plusHours(1),
                source = EventSource.LOCAL
            )
        )

        coEvery { getEventsForDateUseCase(any()) } returns flowOf(mockEvents)

        viewModel = HomeViewModel(getEventsForDateUseCase)

        // Advance dispatcher to process ViewModel initialization
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.uiState.test {
            val state = awaitItem()
            assert(!state.isLoading)
            assert(state.events == mockEvents)
            assert(state.error == null)
        }
    }

    @Test
    fun `shouldUpdateSelectedDate_whenDateSelected`() = runTest {
        coEvery { getEventsForDateUseCase(any()) } returns flowOf(emptyList())

        viewModel = HomeViewModel(getEventsForDateUseCase)
        val newDate = LocalDate.now().plusDays(1)

        viewModel.onDateSelected(newDate)
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.uiState.test {
            val state = awaitItem()
            assert(state.selectedDate == newDate)
        }
    }

    @Test
    fun `shouldHandleError_whenLoadingFails`() = runTest {
        coEvery { getEventsForDateUseCase(any()) } throws RuntimeException("Test error")

        viewModel = HomeViewModel(getEventsForDateUseCase)
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.uiState.test {
            val state = awaitItem()
            assert(!state.isLoading)
            assert(state.error != null)
            assert(state.error == "Test error")
        }
    }
}
