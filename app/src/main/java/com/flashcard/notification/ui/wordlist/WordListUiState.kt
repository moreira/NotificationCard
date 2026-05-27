package com.flashcard.notification.ui.wordlist

import com.flashcard.notification.domain.model.Word

data class WordListUiState(
    val words: List<Word> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null,
    val deletedWord: Word? = null
)

sealed class WordListEvent {
    data class DeleteWord(val word: Word) : WordListEvent()
    data object UndoDelete : WordListEvent()
    data object ClearError : WordListEvent()
}