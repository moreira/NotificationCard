package com.flashcard.notification.ui.main

import com.flashcard.notification.domain.model.Word

data class MainUiState(
    val flashCardWord: Word? = null,
    val isLoading: Boolean = true,
    val isEmpty: Boolean = false,
    val isRevealed: Boolean = false,
    val error: String? = null
)

sealed class MainEvent {
    data object ToggleReveal : MainEvent()
    data object RefreshCard : MainEvent()
    data object ClearError : MainEvent()
    data object ShowMore : MainEvent()
    data object ShowLess : MainEvent()
}