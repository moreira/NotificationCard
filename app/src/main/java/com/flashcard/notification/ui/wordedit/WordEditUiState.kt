package com.flashcard.notification.ui.wordedit

import com.flashcard.notification.domain.model.Word

data class WordEditUiState(
    val word: String = "",
    val translation: String = "",
    val examples: String = "",
    val weight: Int = Word.DEFAULT_WEIGHT,
    val isEditing: Boolean = false,
    val editingWordId: String? = null,
    val isSaving: Boolean = false,
    val isValid: Boolean = false,
    val wordError: String? = null,
    val translationError: String? = null,
    val saveSuccess: Boolean = false
) {
    companion object {
        const val WORD_REQUIRED = "Palavra é obrigatória"
        const val TRANSLATION_REQUIRED = "Tradução é obrigatória"
    }
}

sealed class WordEditEvent {
    data class UpdateWord(val text: String) : WordEditEvent()
    data class UpdateTranslation(val text: String) : WordEditEvent()
    data class UpdateExamples(val text: String) : WordEditEvent()
    data class UpdateWeight(val weight: Int) : WordEditEvent()
    data object Save : WordEditEvent()
    data object ResetSaveSuccess : WordEditEvent()

    data class LoadWord(val word: Word) : WordEditEvent()
    data object ClearFields : WordEditEvent()
}