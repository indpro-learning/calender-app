package com.indpro.calendarapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.indpro.calendarapp.domain.model.CalendarEvent
import com.indpro.calendarapp.domain.usecase.GetEventsForDateUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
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
        loadEventsForDate(date)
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
