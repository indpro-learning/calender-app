package com.indpro.calendarapp.ui.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.indpro.calendarapp.domain.model.CalendarEvent
import com.indpro.calendarapp.domain.model.EventSource
import com.indpro.calendarapp.domain.usecase.CreateEventUseCase
import com.indpro.calendarapp.domain.usecase.GetEventByIdUseCase
import com.indpro.calendarapp.domain.usecase.UpdateEventUseCase
import com.indpro.calendarapp.util.ReminderAlarmScheduler
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalDateTime
import com.indpro.calendarapp.domain.model.*
import java.time.LocalTime
import java.util.UUID
import javax.inject.Inject

data class EventFormUiState(
    val eventId: String? = null,
    val title: String = "",
    val description: String = "",
    val date: LocalDate = LocalDate.now(),
    val startTime: LocalTime = LocalTime.now(),
    val endTime: LocalTime = LocalTime.now().plusHours(1),
    val location: String = "",
    val isAllDay: Boolean = false,
    val isSaving: Boolean = false,
    val isSaved: Boolean = false,
    val error: String? = null,
    val snackbarMessage: String? = null,
    
    // Advanced Options
    val reminders: List<EventReminder> = emptyList(),
    val alarms: List<EventAlarm> = emptyList(),
    val color: EventColor = EventColor.NONE,
    val category: EventCategory = EventCategory.NONE,
    val customCategory: String = ""
)

@HiltViewModel
class CreateEditEventViewModel @Inject constructor(
    private val createEventUseCase: CreateEventUseCase,
    private val updateEventUseCase: UpdateEventUseCase,
    private val getEventByIdUseCase: GetEventByIdUseCase,
    private val reminderAlarmScheduler: ReminderAlarmScheduler,
    savedStateHandle: SavedStateHandle
) : ViewModel() {
    private val eventId: String? = savedStateHandle.get<String>("eventId")?.takeIf { it != "null" && it.isNotBlank() }
    val isEditMode = eventId != null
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

    init {
        // Debug logging
        android.util.Log.d("CreateEditEventVM", "eventId from savedState: $eventId")
        android.util.Log.d("CreateEditEventVM", "isEditMode: $isEditMode")
        android.util.Log.d("CreateEditEventVM", "All savedStateHandle keys: ${savedStateHandle.keys()}")
        
        // Load existing event data if in edit mode
        if (isEditMode && eventId != null) {
            viewModelScope.launch {
                try {
                    android.util.Log.d("CreateEditEventVM", "Loading event with ID: $eventId")
                    val event = getEventByIdUseCase(eventId).first()
                    android.util.Log.d("CreateEditEventVM", "Loaded event: $event")
                    event?.let {
                        _uiState.update { state ->
                            state.copy(
                                eventId = it.id,
                                title = it.title,
                                description = it.description ?: "",
                                date = it.startTime.toLocalDate(),
                                startTime = it.startTime.toLocalTime(),
                                endTime = it.endTime.toLocalTime(),
                                location = it.location ?: "",
                                isAllDay = it.isAllDay,
                                reminders = it.reminders,
                                alarms = it.alarms,
                                color = it.color,
                                category = it.category,
                                customCategory = it.customCategory ?: ""
                            )
                        }
                        android.util.Log.d("CreateEditEventVM", "UI state updated with event data")
                    }
                } catch (e: Exception) {
                    android.util.Log.e("CreateEditEventVM", "Failed to load event", e)
                    _uiState.update { it.copy(error = "Failed to load event: ${e.message}") }
                }
            }
        }
    }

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

    fun updateAdvancedOptions(
        reminders: List<EventReminder>,
        alarms: List<EventAlarm>,
        color: EventColor,
        category: EventCategory,
        customCategory: String
    ) {
        _uiState.update {
            it.copy(
                reminders = reminders,
                alarms = alarms,
                color = color,
                category = category,
                customCategory = customCategory
            )
        }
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
                    id = state.eventId ?: UUID.randomUUID().toString(),
                    title = state.title,
                    description = state.description.ifBlank { null },
                    startTime = LocalDateTime.of(state.date, state.startTime),
                    endTime = LocalDateTime.of(state.date, state.endTime),
                    location = state.location.ifBlank { null },
                    isAllDay = state.isAllDay,
                    source = EventSource.LOCAL,
                    reminders = state.reminders,
                    alarms = state.alarms,
                    color = state.color,
                    category = state.category,
                    customCategory = if (state.category == EventCategory.CUSTOM && state.customCategory.isNotBlank()) state.customCategory else null
                )

                val result = if (state.eventId != null) {
                    updateEventUseCase(event)
                } else {
                    createEventUseCase(event)
                }

                result.fold(
                    onSuccess = {
                        reminderAlarmScheduler.scheduleEvent(event)
                        val message = if (state.eventId != null) {
                            "Event updated successfully"
                        } else {
                            "Event created successfully"
                        }
                        _uiState.update { it.copy(isSaving = false, isSaved = true, snackbarMessage = message) }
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
    
    fun clearSnackbar() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }
}
