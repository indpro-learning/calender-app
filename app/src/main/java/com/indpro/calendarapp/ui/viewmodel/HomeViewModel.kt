package com.indpro.calendarapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.indpro.calendarapp.domain.model.CalendarEvent
import com.indpro.calendarapp.domain.usecase.GetEventsForDateUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

/* ============================================================
   EVENT LIST VIEW MODE ENUM
============================================================ */

enum class EventListMode {
    DAY,
    WEEK
}

data class HomeUiState(
    val isLoading: Boolean = false,
    val isLoadingEvents: Boolean = false,
    val selectedDate: LocalDate = LocalDate.now(),
    val previousSelectedDate: LocalDate? = null,
    val currentYearMonth: java.time.YearMonth = java.time.YearMonth.now(),
    val events: List<CalendarEvent> = emptyList(),
    val error: String? = null,
    val eventListMode: EventListMode = EventListMode.DAY
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val getEventsForDateUseCase: GetEventsForDateUseCase
) : ViewModel() {
    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        loadEventsForDate(LocalDate.now())
    }

    fun onDateSelected(date: LocalDate) {
        val currentDate = _uiState.value.selectedDate
        _uiState.update { it.copy(selectedDate = date, previousSelectedDate = currentDate) }
        loadEventsForCurrentMode()
    }

    fun onPreviousMonth() {
        val newYearMonth = _uiState.value.currentYearMonth.minusMonths(1)
        val newSelectedDate = _uiState.value.selectedDate.withMonth(newYearMonth.monthValue).withYear(newYearMonth.year)
        _uiState.update { 
            it.copy(
                currentYearMonth = newYearMonth,
                selectedDate = newSelectedDate
            ) 
        }
        loadEventsForDate(newSelectedDate)
    }

    fun onNextMonth() {
        val newYearMonth = _uiState.value.currentYearMonth.plusMonths(1)
        val newSelectedDate = _uiState.value.selectedDate.withMonth(newYearMonth.monthValue).withYear(newYearMonth.year)
        _uiState.update { 
            it.copy(
                currentYearMonth = newYearMonth,
                selectedDate = newSelectedDate
            ) 
        }
        loadEventsForDate(newSelectedDate)
    }

    fun onMonthYearSelected(yearMonth: java.time.YearMonth) {
        _uiState.update { it.copy(currentYearMonth = yearMonth) }
    }

    fun toggleEventListMode() {
        _uiState.update {
            it.copy(
                eventListMode = if (it.eventListMode == EventListMode.DAY) EventListMode.WEEK else EventListMode.DAY
            )
        }
        // Reload events for the new mode
        loadEventsForCurrentMode()
    }

    private fun loadEventsForCurrentMode() {
        val currentDate = _uiState.value.selectedDate
        if (_uiState.value.eventListMode == EventListMode.WEEK) {
            loadEventsForWeek(currentDate)
        } else {
            loadEventsForDate(currentDate)
        }
    }

    private fun loadEventsForWeek(date: LocalDate) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingEvents = true) }
            try {
                val weekStart = date.with(java.time.temporal.WeekFields.ISO.dayOfWeek(), 1)
                val allWeekEvents = mutableListOf<CalendarEvent>()
                
                // Load events for each day of the week
                for (i in 0..6) {
                    val currentDay = weekStart.plusDays(i.toLong())
                    // Use first() to take only the first emission and complete
                    val dayEvents = getEventsForDateUseCase(currentDay).first()
                    allWeekEvents.addAll(dayEvents)
                }
                
                _uiState.update {
                    it.copy(
                        events = allWeekEvents.distinctBy { event -> event.id },
                        isLoadingEvents = false,
                        error = null
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoadingEvents = false,
                        error = e.message ?: "Unknown error"
                    )
                }
            }
        }
    }

    private fun loadEventsForDate(date: LocalDate) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingEvents = true) }
            try {
                getEventsForDateUseCase(date).collect { events ->
                    _uiState.update {
                        it.copy(
                            events = events,
                            isLoadingEvents = false,
                            error = null
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoadingEvents = false,
                        error = e.message ?: "Unknown error"
                    )
                }
            }
        }
    }
}
