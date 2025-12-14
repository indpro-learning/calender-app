package com.indpro.calendarapp.ui.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.indpro.calendarapp.domain.model.CalendarEvent
import com.indpro.calendarapp.domain.model.EventSource
import com.indpro.calendarapp.domain.usecase.CreateEventUseCase
import com.indpro.calendarapp.domain.usecase.UpdateEventUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.util.UUID
import javax.inject.Inject

data class EventFormUiState(
    val title: String = "",
    val description: String = "",
    val date: LocalDate = LocalDate.now(),
    val startTime: LocalTime = LocalTime.now(),
    val endTime: LocalTime = LocalTime.now().plusHours(1),
    val location: String = "",
    val isAllDay: Boolean = false,
    val isSaving: Boolean = false,
    val isSaved: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class CreateEditEventViewModel @Inject constructor(
    private val createEventUseCase: CreateEventUseCase,
    private val updateEventUseCase: UpdateEventUseCase,
    savedStateHandle: SavedStateHandle
) : ViewModel() {
    private val eventId: String? = savedStateHandle["eventId"]
    private val isEditMode = eventId != null
    private val selectedDate: String? = savedStateHandle["date"]

    private val _uiState = MutableStateFlow(
        EventFormUiState(
            date = selectedDate?.let { 
                try {
                    LocalDate.parse(it)
                } catch (e: Exception) {
                    LocalDate.now()
                }
            } ?: LocalDate.now()
        )
    )
    val uiState: StateFlow<EventFormUiState> = _uiState.asStateFlow()

    fun updateTitle(title: String) {
        _uiState.update { it.copy(title = title) }
    }

    fun updateDescription(description: String) {
        _uiState.update { it.copy(description = description) }
    }

    fun updateDate(date: LocalDate) {
        _uiState.update { it.copy(date = date) }
    }

    fun updateStartTime(time: LocalTime) {
        _uiState.update { it.copy(startTime = time) }
    }

    fun updateEndTime(time: LocalTime) {
        _uiState.update { it.copy(endTime = time) }
    }

    fun updateLocation(location: String) {
        _uiState.update { it.copy(location = location) }
    }

    fun toggleAllDay(isAllDay: Boolean) {
        _uiState.update { it.copy(isAllDay = isAllDay) }
    }

    fun saveEvent() {
        val state = _uiState.value
        
        if (state.title.isBlank()) {
            _uiState.update { it.copy(error = "Title is required") }
            return
        }

        if (!state.isAllDay && state.startTime >= state.endTime) {
            _uiState.update { it.copy(error = "End time must be after start time") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, error = null) }
            try {
                val event = CalendarEvent(
                    id = eventId ?: UUID.randomUUID().toString(),
                    title = state.title,
                    description = state.description.ifBlank { null },
                    startTime = LocalDateTime.of(state.date, state.startTime),
                    endTime = LocalDateTime.of(state.date, state.endTime),
                    location = state.location.ifBlank { null },
                    isAllDay = state.isAllDay,
                    source = EventSource.LOCAL
                )

                val result = if (isEditMode) {
                    updateEventUseCase(event)
                } else {
                    createEventUseCase(event)
                }

                result.fold(
                    onSuccess = {
                        _uiState.update { it.copy(isSaving = false, isSaved = true) }
                    },
                    onFailure = { exception ->
                        _uiState.update {
                            it.copy(
                                isSaving = false,
                                error = exception.message ?: "Failed to save event"
                            )
                        }
                    }
                )
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        error = e.message ?: "Unknown error"
                    )
                }
            }
        }
    }
}
