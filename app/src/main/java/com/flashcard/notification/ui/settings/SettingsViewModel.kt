package com.flashcard.notification.ui.settings

import com.flashcard.notification.data.repository.SettingsRepository
import com.flashcard.notification.notification.TimerScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val repository: SettingsRepository,
    private val timerScheduler: TimerScheduler,
    private val scope: CoroutineScope
) {
    private val _uiState = MutableStateFlow(loadInitialState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    private var pendingScheduleJob: Job? = null

    private fun loadInitialState(): SettingsUiState {
        return SettingsUiState(
            intervalMinutes = repository.getInterval(),
            timerEnabled = repository.getTimerEnabled()
        )
    }

    fun onEvent(event: SettingsEvent) {
        when (event) {
            is SettingsEvent.IncrementInterval -> incrementInterval()
            is SettingsEvent.DecrementInterval -> decrementInterval()
            is SettingsEvent.SetTimerEnabled -> setTimerEnabled(event.enabled)
        }
    }

    private fun incrementInterval() {
        val newValue = _uiState.value.intervalMinutes + 1
        repository.setInterval(newValue)
        _uiState.value = _uiState.value.copy(intervalMinutes = newValue)
        debounceSchedule(newValue)
    }

    private fun decrementInterval() {
        val current = _uiState.value.intervalMinutes
        if (current > MIN_INTERVAL) {
            val newValue = current - 1
            repository.setInterval(newValue)
            _uiState.value = _uiState.value.copy(intervalMinutes = newValue)
            debounceSchedule(newValue)
        }
    }

    private fun debounceSchedule(intervalMinutes: Int) {
        if (!_uiState.value.timerEnabled) return
        pendingScheduleJob?.cancel()
        pendingScheduleJob = scope.launch {
            delay(1000L)
            timerScheduler.schedule(intervalMinutes)
        }
    }

    private fun setTimerEnabled(enabled: Boolean) {
        repository.setTimerEnabled(enabled)
        _uiState.value = _uiState.value.copy(timerEnabled = enabled)
        if (enabled) {
            timerScheduler.schedule(repository.getInterval())
        } else {
            timerScheduler.cancel()
        }
    }

    companion object {
        const val MIN_INTERVAL = 1
    }
}

sealed class SettingsEvent {
    data object IncrementInterval : SettingsEvent()
    data object DecrementInterval : SettingsEvent()
    data class SetTimerEnabled(val enabled: Boolean) : SettingsEvent()
}