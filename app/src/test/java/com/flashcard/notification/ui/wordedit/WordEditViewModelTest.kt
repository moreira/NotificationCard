package com.flashcard.notification.ui.wordedit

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
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

@OptIn(ExperimentalCoroutinesApi::class)
class WordEditViewModelTest {

    @Mock
    private lateinit var repository: WordRepository

    private lateinit var viewModel: WordEditViewModel

    @Before
    fun setup() {
        MockitoAnnotations.openMocks(this)
        Dispatchers.setMain(Dispatchers.Unconfined)
        viewModel = WordEditViewModel(repository)
    }

    @Test
    fun `initial state has default weight and is not valid`() {
        val state = viewModel.uiState.value

        assertEquals(Word.DEFAULT_WEIGHT, state.weight)
        assertFalse(state.isValid)
        assertFalse(state.isEditing)
        assertNull(state.editingWordId)
    }

    @Test
    fun `UpdateWord updates word and validates`() = runTest {
        viewModel.onEvent(WordEditEvent.UpdateWord("  apple  "))
        viewModel.onEvent(WordEditEvent.UpdateTranslation("maçã"))

        val state = viewModel.uiState.value
        assertEquals("apple", state.word)
        assertTrue(state.isValid)
    }

    @Test
    fun `UpdateWord with blank shows error when editing`() = runTest {
        viewModel.onEvent(WordEditEvent.LoadWord(Word(word = "apple", translation = "maçã")))
        viewModel.onEvent(WordEditEvent.UpdateWord("   "))

        val state = viewModel.uiState.value
        assertNotNull(state.wordError)
        assertFalse(state.isValid)
    }

    @Test
    fun `UpdateTranslation with blank shows error when editing`() = runTest {
        viewModel.onEvent(WordEditEvent.LoadWord(Word(word = "apple", translation = "maçã")))
        viewModel.onEvent(WordEditEvent.UpdateTranslation(""))

        val state = viewModel.uiState.value
        assertNotNull(state.translationError)
        assertFalse(state.isValid)
    }

    @Test
    fun `UpdateWeight clamps value between min and max`() = runTest {
        viewModel.onEvent(WordEditEvent.UpdateWeight(0))
        assertEquals(Word.MIN_WEIGHT, viewModel.uiState.value.weight)

        viewModel.onEvent(WordEditEvent.UpdateWeight(200))
        assertEquals(Word.MAX_WEIGHT, viewModel.uiState.value.weight)

        viewModel.onEvent(WordEditEvent.UpdateWeight(50))
        assertEquals(50, viewModel.uiState.value.weight)
    }

    @Test
    fun `LoadWord populates all fields and sets editing mode`() {
        val word = Word(
            word = "apple",
            translation = "maçã",
            examples = "An apple a day",
            weight = 30
        )
        viewModel.onEvent(WordEditEvent.LoadWord(word))

        val state = viewModel.uiState.value
        assertEquals("apple", state.word)
        assertEquals("maçã", state.translation)
        assertEquals("An apple a day", state.examples)
        assertEquals(30, state.weight)
        assertTrue(state.isEditing)
        assertNotNull(state.editingWordId)
        assertTrue(state.isValid)
    }

    @Test
    fun `Save with valid fields calls repository insert for new word`() = runTest {
        viewModel.onEvent(WordEditEvent.UpdateWord("apple"))
        viewModel.onEvent(WordEditEvent.UpdateTranslation("maçã"))
        viewModel.onEvent(WordEditEvent.Save)

        verify(repository).insert(any<Word>())
    }

    @Test
    fun `Save with blank word shows error`() = runTest {
        viewModel.onEvent(WordEditEvent.UpdateTranslation("maçã"))
        viewModel.onEvent(WordEditEvent.Save)

        assertNotNull(viewModel.uiState.value.wordError)
        verify(repository, org.mockito.kotlin.times(0)).insert(any())
    }

    @Test
    fun `Save with blank translation shows error`() = runTest {
        viewModel.onEvent(WordEditEvent.UpdateWord("apple"))
        viewModel.onEvent(WordEditEvent.Save)

        assertNotNull(viewModel.uiState.value.translationError)
    }

    @Test
    fun `ClearFields resets state to initial`() = runTest {
        viewModel.onEvent(WordEditEvent.UpdateWord("apple"))
        viewModel.onEvent(WordEditEvent.UpdateTranslation("maçã"))
        viewModel.onEvent(WordEditEvent.ClearFields)

        val state = viewModel.uiState.value
        assertEquals("", state.word)
        assertEquals("", state.translation)
        assertEquals("", state.examples)
        assertEquals(Word.DEFAULT_WEIGHT, state.weight)
        assertFalse(state.isEditing)
        assertFalse(state.isValid)
    }

    @Test
    fun `ResetSaveSuccess clears the flag`() = runTest {
        viewModel.onEvent(WordEditEvent.ResetSaveSuccess)

        assertFalse(viewModel.uiState.value.saveSuccess)
    }
}