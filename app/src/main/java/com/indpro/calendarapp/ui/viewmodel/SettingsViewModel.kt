package com.indpro.calendarapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.indpro.calendarapp.domain.usecase.SyncOutlookCalendarUseCase
import com.indpro.calendarapp.domain.usecase.SyncPhoneCalendarUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SettingsUiState(
    val isSyncing: Boolean = false,
    val lastSyncMessage: String? = null,
    val error: String? = null
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val syncPhoneCalendarUseCase: SyncPhoneCalendarUseCase,
    private val syncOutlookCalendarUseCase: SyncOutlookCalendarUseCase
) : ViewModel() {
    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    fun syncPhoneCalendar() {
        viewModelScope.launch {
            _uiState.update { it.copy(isSyncing = true, error = null) }
            try {
                val result = syncPhoneCalendarUseCase()
                result.fold(
                    onSuccess = {
                        _uiState.update {
                            it.copy(
                                isSyncing = false,
                                lastSyncMessage = "Phone calendar synced successfully"
                            )
                        }
                    },
                    onFailure = { exception ->
                        _uiState.update {
                            it.copy(
                                isSyncing = false,
                                error = exception.message ?: "Sync failed"
                            )
                        }
                    }
                )
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isSyncing = false,
                        error = e.message ?: "Unknown error"
                    )
                }
            }
        }
    }

    fun syncOutlookCalendar() {
        viewModelScope.launch {
            _uiState.update { it.copy(isSyncing = true, error = null) }
            try {
                val result = syncOutlookCalendarUseCase()
                result.fold(
                    onSuccess = {
                        _uiState.update {
                            it.copy(
                                isSyncing = false,
                                lastSyncMessage = "Outlook calendar synced successfully"
                            )
                        }
                    },
                    onFailure = { exception ->
                        _uiState.update {
                            it.copy(
                                isSyncing = false,
                                error = exception.message ?: "Sync failed"
                            )
                        }
                    }
                )
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isSyncing = false,
                        error = e.message ?: "Unknown error"
                    )
                }
            }
        }
    }
}
