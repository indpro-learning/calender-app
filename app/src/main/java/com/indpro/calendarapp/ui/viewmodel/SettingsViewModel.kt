package com.indpro.calendarapp.ui.viewmodel

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.indpro.calendarapp.data.datastore.TokenManager
import com.indpro.calendarapp.data.local.BackgroundPreferences
import com.indpro.calendarapp.domain.model.BackgroundSettings
import com.indpro.calendarapp.domain.model.BackgroundType
import com.indpro.calendarapp.domain.usecase.SyncOutlookCalendarUseCase
import com.indpro.calendarapp.domain.usecase.SyncPhoneCalendarUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.time.LocalDateTime
import javax.inject.Inject
import com.indpro.calendarapp.domain.model.AlarmType
import com.indpro.calendarapp.receiver.EventAlarmReceiver

data class SettingsUiState(
    val isSyncing: Boolean = false,
    val lastSyncMessage: String? = null,
    val error: String? = null,
    val backgroundSettings: BackgroundSettings = BackgroundSettings(),
    val outlookConnected: Boolean = false
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val syncPhoneCalendarUseCase: SyncPhoneCalendarUseCase,
    private val syncOutlookCalendarUseCase: SyncOutlookCalendarUseCase,
    private val backgroundPreferences: BackgroundPreferences,
    private val eventRepository: com.indpro.calendarapp.domain.repository.EventRepository,
    private val tokenManager: TokenManager,
    private val outlookAuthService: com.indpro.calendarapp.data.remote.outlook.OutlookAuthService,
    @dagger.hilt.android.qualifiers.ApplicationContext
    private val appContext: Context
) : ViewModel() {
    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            backgroundPreferences.backgroundSettings.collect { settings ->
                _uiState.update { it.copy(backgroundSettings = settings) }
            }
        }

        viewModelScope.launch {
            try {
                val accounts = outlookAuthService.getAccounts()
                _uiState.update { it.copy(outlookConnected = accounts.isNotEmpty()) }
            } catch (_: Exception) {
                _uiState.update { it.copy(outlookConnected = false) }
            }
        }
    }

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

    fun connectOutlook(activity: android.app.Activity) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSyncing = true, error = null, lastSyncMessage = null) }
            try {
                outlookAuthService.acquireToken(activity)
                val accounts = outlookAuthService.getAccounts()
                _uiState.update {
                    it.copy(
                        isSyncing = false,
                        outlookConnected = accounts.isNotEmpty(),
                        lastSyncMessage = if (accounts.isNotEmpty()) "Outlook connected" else null
                    )
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isSyncing = false, error = e.message ?: "Sign-in failed") }
            }
        }
    }

    fun disconnectOutlook() {
        viewModelScope.launch {
            _uiState.update { it.copy(isSyncing = true, error = null, lastSyncMessage = null) }
            try {
                val accounts = outlookAuthService.getAccounts()
                if (accounts.isNotEmpty()) {
                    outlookAuthService.signOut(accounts.first())
                }
                _uiState.update { it.copy(isSyncing = false, outlookConnected = false, lastSyncMessage = "Outlook disconnected") }
            } catch (e: Exception) {
                _uiState.update { it.copy(isSyncing = false, error = e.message ?: "Sign-out failed") }
            }
        }
    }

    fun deletePhoneCalendarData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isSyncing = true, error = null) }
            try {
                eventRepository.deleteEventsBySource("PHONE_CALENDAR")
                _uiState.update {
                    it.copy(
                        isSyncing = false,
                        lastSyncMessage = "Phone calendar data deleted"
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isSyncing = false,
                        error = e.message ?: "Delete failed"
                    )
                }
            }
        }
    }

    fun deleteOutlookCalendarData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isSyncing = true, error = null) }
            try {
                eventRepository.deleteEventsBySource("OUTLOOK")
                _uiState.update {
                    it.copy(
                        isSyncing = false,
                        lastSyncMessage = "Outlook calendar data deleted"
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isSyncing = false,
                        error = e.message ?: "Delete failed"
                    )
                }
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            tokenManager.clearToken()
        }
    }

    fun updateBackgroundType(type: BackgroundType) {
        viewModelScope.launch {
            backgroundPreferences.updateBackgroundType(type)
        }
    }

    fun updateSolidColorIndex(index: Int) {
        viewModelScope.launch {
            backgroundPreferences.updateSolidColorIndex(index)
        }
    }

    fun updateImageUri(uri: String) {
        viewModelScope.launch {
            // Copy image from content:// URI to app's internal files directory
            // This makes it persist independently of permission context
            try {
                withContext(Dispatchers.IO) {
                    val sourceUri = Uri.parse(uri)
                    val inputStream = appContext.contentResolver.openInputStream(sourceUri)
                    
                    if (inputStream != null) {
                        // Save to app's files directory with a fixed name
                        val bgDir = File(appContext.filesDir, "backgrounds")
                        bgDir.mkdirs()
                        val destFile = File(bgDir, "background_image.jpg")
                        
                        // Copy file contents
                        destFile.outputStream().use { output ->
                            inputStream.copyTo(output)
                        }
                        inputStream.close()
                        
                        // Store the local file URI (will persist across restarts)
                        backgroundPreferences.updateImageUri(destFile.absolutePath)
                    }
                }
            } catch (e: Exception) {
                // If copy fails, fall back to solid color
                updateBackgroundType(BackgroundType.SOLID)
            }
        }
    }

    fun triggerTestReminder() {
        viewModelScope.launch {
            try {
                val now = LocalDateTime.now()
                val intent = android.content.Intent(appContext, EventAlarmReceiver::class.java).apply {
                    putExtra(EventAlarmReceiver.EXTRA_EVENT_ID, "debug-reminder-${System.currentTimeMillis()}")
                    putExtra(EventAlarmReceiver.EXTRA_TITLE, "Test Reminder")
                    putExtra(EventAlarmReceiver.EXTRA_START_TIME, now.plusMinutes(1).toString())
                    putExtra(EventAlarmReceiver.EXTRA_MINUTES_BEFORE, 1)
                    putExtra(EventAlarmReceiver.EXTRA_ALARM_TYPE, AlarmType.NOTIFICATION.name)
                    putExtra(EventAlarmReceiver.EXTRA_IS_REMINDER, true)
                }
                appContext.sendBroadcast(intent)
                _uiState.update { it.copy(lastSyncMessage = "Test reminder triggered") }
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message ?: "Failed to trigger test reminder") }
            }
        }
    }

    fun triggerTestAlarm() {
        viewModelScope.launch {
            try {
                val now = LocalDateTime.now()
                val intent = android.content.Intent(appContext, EventAlarmReceiver::class.java).apply {
                    putExtra(EventAlarmReceiver.EXTRA_EVENT_ID, "debug-alarm-${System.currentTimeMillis()}")
                    putExtra(EventAlarmReceiver.EXTRA_TITLE, "Test Alarm")
                    putExtra(EventAlarmReceiver.EXTRA_START_TIME, now.plusMinutes(1).toString())
                    putExtra(EventAlarmReceiver.EXTRA_MINUTES_BEFORE, 1)
                    putExtra(EventAlarmReceiver.EXTRA_ALARM_TYPE, AlarmType.SOUND.name)
                    putExtra(EventAlarmReceiver.EXTRA_IS_REMINDER, false)
                }
                appContext.sendBroadcast(intent)
                _uiState.update { it.copy(lastSyncMessage = "Test alarm triggered") }
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message ?: "Failed to trigger test alarm") }
            }
        }
    }
}
