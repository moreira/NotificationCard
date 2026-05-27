package com.flashcard.notification.ui.wordlist

import com.flashcard.notification.data.repository.WordRepository
import com.flashcard.notification.domain.model.Word
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.mockito.Mock
import org.mockito.MockitoAnnotations
import org.mockito.kotlin.any
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

@OptIn(ExperimentalCoroutinesApi::class)
class WordListViewModelTest {

    @Mock
    private lateinit var repository: WordRepository

    private lateinit var viewModel: WordListViewModel

    @Before
    fun setup() {
        MockitoAnnotations.openMocks(this)
    }

    private fun createViewModel() {
        whenever(repository.getAll()).thenReturn(flowOf(emptyList()))
        Dispatchers.setMain(Dispatchers.Unconfined)
        viewModel = WordListViewModel(repository)
    }

    @Test
    fun `initial state has empty words after loading`() = runTest {
        createViewModel()
        assertFalse(viewModel.uiState.value.isLoading)
        assertTrue(viewModel.uiState.value.words.isEmpty())
    }

    @Test
    fun `loadWords updates state with words from repository`() = runTest {
        val words = listOf(
            Word(word = "apple", translation = "maçã"),
            Word(word = "banana", translation = "banana")
        )
        whenever(repository.getAll()).thenReturn(flowOf(words))
        Dispatchers.setMain(Dispatchers.Unconfined)
        val newViewModel = WordListViewModel(repository)
        val state = newViewModel.uiState.value

        assertFalse(state.isLoading)
        assertEquals(2, state.words.size)
    }

    @Test
    fun `DeleteWord event deletes word from repository`() = runTest {
        val word = Word(word = "apple", translation = "maçã")
        whenever(repository.getAll()).thenReturn(flowOf(emptyList()))
        createViewModel()

        viewModel.onEvent(WordListEvent.DeleteWord(word))

        verify(repository).delete(word)
        assertNotNull(viewModel.uiState.value.deletedWord)
    }

    @Test
    fun `UndoDelete event re-inserts deleted word`() = runTest {
        val word = Word(word = "apple", translation = "maçã")
        whenever(repository.getAll()).thenReturn(flowOf(emptyList()))
        createViewModel()

        viewModel.onEvent(WordListEvent.DeleteWord(word))
        viewModel.onEvent(WordListEvent.UndoDelete)

        verify(repository).insert(word)
        assertNull(viewModel.uiState.value.deletedWord)
    }

    @Test
    fun `ClearError event clears error`() = runTest {
        createViewModel()

        viewModel.onEvent(WordListEvent.ClearError)

        assertNull(viewModel.uiState.value.error)
    }

    @Test
    fun `UndoDelete does nothing when no word was deleted`() = runTest {
        createViewModel()

        viewModel.onEvent(WordListEvent.UndoDelete)

        verify(repository, never()).insert(any())
    }
}