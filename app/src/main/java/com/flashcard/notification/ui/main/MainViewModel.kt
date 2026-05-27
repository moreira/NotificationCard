package com.flashcard.notification.ui.main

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
import java.util.UUID

class MainViewModel(
    private val repository: WordRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(MainUiState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    fun loadRandomCard() {
        _uiState.update { it.copy(isLoading = true, isRevealed = false) }
        viewModelScope.launch {
            try {
                val word = repository.getRandomWordByWeight()
                _uiState.update {
                    it.copy(
                        flashCardWord = word,
                        isLoading = false,
                        isEmpty = word == null,
                        isRevealed = false
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = e.message
                    )
                }
            }
        }
    }

    fun loadCardById(wordId: UUID) {
        _uiState.update { it.copy(isLoading = true, isRevealed = false) }
        viewModelScope.launch {
            try {
                val word = repository.getWordById(wordId)
                _uiState.update {
                    it.copy(
                        flashCardWord = word,
                        isLoading = false,
                        isEmpty = word == null,
                        isRevealed = false
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = e.message
                    )
                }
            }
        }
    }

    fun onEvent(event: MainEvent) {
        when (event) {
            is MainEvent.ToggleReveal -> toggleReveal()
            is MainEvent.RefreshCard -> loadRandomCard()
            is MainEvent.ClearError -> clearError()
            is MainEvent.ShowMore -> showMore()
            is MainEvent.ShowLess -> showLess()
        }
    }

    private fun showMore() {
        val currentWord = _uiState.value.flashCardWord ?: return
        if (currentWord.weight >= Word.MAX_WEIGHT) return
        val newWeight = currentWord.weight + 1
        val updatedWord = currentWord.withNewWeight(newWeight)
        _uiState.update { it.copy(flashCardWord = updatedWord) }
        viewModelScope.launch {
            repository.update(updatedWord)
        }
    }

    private fun showLess() {
        val currentWord = _uiState.value.flashCardWord ?: return
        if (currentWord.weight <= Word.MIN_WEIGHT) return
        val newWeight = currentWord.weight - 1
        val updatedWord = currentWord.withNewWeight(newWeight)
        _uiState.update { it.copy(flashCardWord = updatedWord) }
        viewModelScope.launch {
            repository.update(updatedWord)
        }
    }

    private fun toggleReveal() {
        _uiState.update { it.copy(isRevealed = !it.isRevealed) }
    }

    private fun clearError() {
        _uiState.update { it.copy(error = null) }
    }

    class Factory(private val repository: WordRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(MainViewModel::class.java)) {
                return MainViewModel(repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}