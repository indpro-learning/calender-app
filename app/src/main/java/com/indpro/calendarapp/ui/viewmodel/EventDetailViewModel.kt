package com.indpro.calendarapp.ui.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.indpro.calendarapp.domain.model.CalendarEvent
import com.indpro.calendarapp.domain.usecase.DeleteEventUseCase
import com.indpro.calendarapp.domain.usecase.GetEventsForDateUseCase
import com.indpro.calendarapp.domain.repository.EventRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class EventDetailUiState(
    val isLoading: Boolean = true,
    val event: CalendarEvent? = null,
    val error: String? = null,
    val isDeleted: Boolean = false
)

@HiltViewModel
class EventDetailViewModel @Inject constructor(
    private val eventRepository: EventRepository,
    private val deleteEventUseCase: DeleteEventUseCase,
    savedStateHandle: SavedStateHandle
) : ViewModel() {
    private val eventId: String = checkNotNull(savedStateHandle["eventId"])
    
    private val _uiState = MutableStateFlow(EventDetailUiState())
    val uiState: StateFlow<EventDetailUiState> = _uiState.asStateFlow()

    init {
        loadEvent()
    }

    private fun loadEvent() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            try {
                eventRepository.getEventById(eventId).collect { event ->
                    _uiState.update {
                        it.copy(
                            event = event,
                            isLoading = false,
                            error = if (event == null) "Event not found" else null
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = e.message ?: "Unknown error"
                    )
                }
            }
        }
    }

    fun deleteEvent() {
        viewModelScope.launch {
            try {
                deleteEventUseCase(eventId)
                _uiState.update { it.copy(isDeleted = true) }
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message ?: "Failed to delete event") }
            }
        }
    }
}
