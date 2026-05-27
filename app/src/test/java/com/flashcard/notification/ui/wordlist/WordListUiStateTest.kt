package com.flashcard.notification.ui.wordlist

import com.flashcard.notification.domain.model.Word
import org.junit.Assert.*
import org.junit.Test

class WordListUiStateTest {

    @Test
    fun `default state has empty words and is loading`() {
        val state = WordListUiState()

        assertTrue(state.words.isEmpty())
        assertTrue(state.isLoading)
        assertNull(state.error)
        assertNull(state.deletedWord)
    }

    @Test
    fun `WordListEvent DeleteWord contains word`() {
        val word = Word(word = "apple", translation = "maçã")
        val event = WordListEvent.DeleteWord(word)

        assertEquals(word, (event as WordListEvent.DeleteWord).word)
    }

    @Test
    fun `WordListEvent UndoDelete is singleton`() {
        val event1 = WordListEvent.UndoDelete
        val event2 = WordListEvent.UndoDelete

        assertSame(event1, event2)
    }

    @Test
    fun `WordListEvent ClearError is singleton`() {
        val event1 = WordListEvent.ClearError
        val event2 = WordListEvent.ClearError

        assertSame(event1, event2)
    }
}