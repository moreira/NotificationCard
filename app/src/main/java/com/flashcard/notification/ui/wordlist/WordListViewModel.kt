package com.flashcard.notification.ui.wordlist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.flashcard.notification.data.repository.WordRepository
import com.flashcard.notification.domain.model.Word
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class WordListViewModel(
    private val repository: WordRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(WordListUiState())
    val uiState: StateFlow<WordListUiState> = _uiState.asStateFlow()

    init {
        loadWords()
    }

    fun onEvent(event: WordListEvent) {
        when (event) {
            is WordListEvent.DeleteWord -> deleteWord(event.word)
            is WordListEvent.UndoDelete -> undoDelete()
            is WordListEvent.ClearError -> clearError()
        }
    }

    private fun loadWords() {
        viewModelScope.launch {
            repository.getAll()
                .catch { error ->
                    _uiState.update { it.copy(isLoading = false, error = error.message) }
                }
                .collect { words ->
                    _uiState.update { it.copy(words = words, isLoading = false) }
                }
        }
    }

    private fun deleteWord(word: Word) {
        viewModelScope.launch {
            try {
                repository.delete(word)
                _uiState.update { it.copy(deletedWord = word) }
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message) }
            }
        }
    }

    private fun undoDelete() {
        val deletedWord = _uiState.value.deletedWord ?: return
        viewModelScope.launch {
            try {
                repository.insert(deletedWord)
                _uiState.update { it.copy(deletedWord = null) }
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message) }
            }
        }
    }

    private fun clearError() {
        _uiState.update { it.copy(error = null) }
    }

    class Factory(private val repository: WordRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(WordListViewModel::class.java)) {
                return WordListViewModel(repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}