package com.flashcard.notification.ui.wordedit

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.flashcard.notification.data.repository.WordRepository
import com.flashcard.notification.domain.model.Word
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

class WordEditViewModel(
    private val repository: WordRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(WordEditUiState())
    val uiState: StateFlow<WordEditUiState> = _uiState.asStateFlow()

    fun onEvent(event: WordEditEvent) {
        when (event) {
            is WordEditEvent.UpdateWord -> updateWord(event.text)
            is WordEditEvent.UpdateTranslation -> updateTranslation(event.text)
            is WordEditEvent.UpdateExamples -> updateExamples(event.text)
            is WordEditEvent.UpdateWeight -> updateWeight(event.weight)
            is WordEditEvent.Save -> saveWord()
            is WordEditEvent.ResetSaveSuccess -> resetSaveSuccess()
            is WordEditEvent.LoadWord -> loadWord(event.word)
            is WordEditEvent.ClearFields -> clearFields()
        }
    }

    private fun updateWord(text: String) {
        _uiState.update { state ->
            state.copy(
                word = text,
                wordError = if (text.isBlank() && state.isEditing) WordEditUiState.WORD_REQUIRED else null,
                isValid = validate(text, state.translation)
            )
        }
    }

    private fun updateTranslation(text: String) {
        _uiState.update { state ->
            state.copy(
                translation = text,
                translationError = if (text.isBlank() && state.isEditing) WordEditUiState.TRANSLATION_REQUIRED else null,
                isValid = validate(state.word, text)
            )
        }
    }

    private fun updateExamples(text: String) {
        _uiState.update { it.copy(examples = text) }
    }

    private fun updateWeight(weight: Int) {
        _uiState.update { it.copy(weight = weight.coerceIn(Word.MIN_WEIGHT, Word.MAX_WEIGHT)) }
    }

    private fun validate(word: String, translation: String): Boolean {
        return Word.isValidWord(word) && Word.isValidWord(translation)
    }

    private fun saveWord() {
        val state = _uiState.value

        val wordError = if (state.word.isBlank()) WordEditUiState.WORD_REQUIRED else null
        val translationError = if (state.translation.isBlank()) WordEditUiState.TRANSLATION_REQUIRED else null

        if (wordError != null || translationError != null) {
            _uiState.update {
                it.copy(wordError = wordError, translationError = translationError)
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }

            try {
                val wordToSave = if (state.isEditing && state.editingWordId != null) {
                    Word(
                        id = java.util.UUID.fromString(state.editingWordId),
                        word = state.word,
                        translation = state.translation,
                        examples = state.examples,
                        weight = state.weight
                    )
                } else {
                    Word(
                        word = state.word,
                        translation = state.translation,
                        examples = state.examples,
                        weight = state.weight
                    )
                }

                if (state.isEditing) {
                    repository.update(wordToSave)
                } else {
                    repository.insert(wordToSave)
                }

                _uiState.update { it.copy(isSaving = false, saveSuccess = true) }
            } catch (e: Exception) {
                _uiState.update { it.copy(isSaving = false) }
            }
        }
    }

    private fun resetSaveSuccess() {
        _uiState.update { it.copy(saveSuccess = false) }
    }

    private fun loadWord(word: Word) {
        _uiState.update {
            it.copy(
                word = word.word,
                translation = word.translation,
                examples = word.examples,
                weight = word.weight,
                isEditing = true,
                editingWordId = word.id.toString(),
                isValid = true,
                wordError = null,
                translationError = null
            )
        }
    }

    private fun clearFields() {
        _uiState.value = WordEditUiState()
    }

    fun loadWordById(id: UUID) {
        viewModelScope.launch {
            repository.getWordById(id)?.let { word ->
                loadWord(word)
            }
        }
    }

    class Factory(private val repository: WordRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(WordEditViewModel::class.java)) {
                return WordEditViewModel(repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}