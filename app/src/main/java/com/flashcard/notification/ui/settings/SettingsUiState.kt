package com.flashcard.notification.ui.settings

data class SettingsUiState(
    val intervalMinutes: Int = 60,
    val timerEnabled: Boolean = true
)