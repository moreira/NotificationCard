package com.flashcard.notification.data.repository

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class SettingsRepository(
    private val sharedPreferences: SharedPreferences
) {
    companion object {
        private const val KEY_INTERVAL_MINUTES = "intervalMinutes"
        private const val KEY_TIMER_ENABLED = "timerEnabled"
        private const val KEY_CURRENT_NOTIFICATION_WORD_ID = "currentNotificationWordId"
        private const val KEY_CURRENT_NOTIFICATION_ID = "currentNotificationId"
        private const val DEFAULT_INTERVAL = 60
        private const val DEFAULT_TIMER_ENABLED = true
        private const val MIN_INTERVAL = 1
    }

    private val _intervalFlow = MutableStateFlow(getInterval())
    val intervalFlow: Flow<Int> = _intervalFlow.asStateFlow()

    private val _timerEnabledFlow = MutableStateFlow(getTimerEnabled())
    val timerEnabledFlow: Flow<Boolean> = _timerEnabledFlow.asStateFlow()

    fun getInterval(): Int {
        return sharedPreferences.getInt(KEY_INTERVAL_MINUTES, DEFAULT_INTERVAL)
    }

    fun setInterval(minutes: Int) {
        if (minutes < MIN_INTERVAL) return
        sharedPreferences.edit().putInt(KEY_INTERVAL_MINUTES, minutes).apply()
        _intervalFlow.value = minutes
    }

    fun getTimerEnabled(): Boolean {
        return sharedPreferences.getBoolean(KEY_TIMER_ENABLED, DEFAULT_TIMER_ENABLED)
    }

    fun setTimerEnabled(enabled: Boolean) {
        sharedPreferences.edit().putBoolean(KEY_TIMER_ENABLED, enabled).apply()
        _timerEnabledFlow.value = enabled
    }

    fun getCurrentNotificationWordId(): String? {
        return sharedPreferences.getString(KEY_CURRENT_NOTIFICATION_WORD_ID, null)
    }

    fun setCurrentNotificationWordId(wordId: String?) {
        sharedPreferences.edit().putString(KEY_CURRENT_NOTIFICATION_WORD_ID, wordId).apply()
    }

    fun getCurrentNotificationId(): Int {
        return sharedPreferences.getInt(KEY_CURRENT_NOTIFICATION_ID, 0)
    }

    fun setCurrentNotificationId(notificationId: Int) {
        sharedPreferences.edit().putInt(KEY_CURRENT_NOTIFICATION_ID, notificationId).apply()
    }

    fun clearCurrentNotification() {
        sharedPreferences.edit()
            .remove(KEY_CURRENT_NOTIFICATION_WORD_ID)
            .remove(KEY_CURRENT_NOTIFICATION_ID)
            .apply()
    }
}