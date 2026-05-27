package com.flashcard.notification.domain.model

import org.junit.Assert.*
import org.junit.Test

class WordTest {

    @Test
    fun `default values are correct`() {
        val word = Word(word = "apple", translation = "maçã")

        assertEquals(20, word.weight)
        assertEquals(0, word.timesShown)
        assertNull(word.lastShownAt)
        assertEquals("", word.examples)
    }

    @Test
    fun `isValid returns true when word and translation are not blank`() {
        val word = Word(word = "apple", translation = "maçã")

        assertTrue(word.isValid())
    }

    @Test
    fun `isValid returns false when word is blank`() {
        val word = Word(word = "   ", translation = "maçã")

        assertFalse(word.isValid())
    }

    @Test
    fun `isValid returns false when translation is blank`() {
        val word = Word(word = "apple", translation = "")

        assertFalse(word.isValid())
    }

    @Test
    fun `sanitize trims whitespace from word and translation`() {
        val word = Word(word = "  apple  ", translation = "  maçã  ", examples = "  text  ")
        val sanitized = word.withSanitizedFields()

        assertEquals("apple", sanitized.word)
        assertEquals("maçã", sanitized.translation)
        assertEquals("text", sanitized.examples)
    }

    @Test
    fun `withIncrementedWeight increases weight up to MAX_WEIGHT`() {
        val word = Word(word = "apple", translation = "maçã", weight = 100)

        val incremented = word.withIncrementedWeight()

        assertEquals(100, incremented.weight)
    }

    @Test
    fun `withDecrementedWeight decreases weight down to MIN_WEIGHT`() {
        val word = Word(word = "apple", translation = "maçã", weight = 1)

        val decremented = word.withDecrementedWeight()

        assertEquals(1, decremented.weight)
    }

    @Test
    fun `withUpdatedLastShown updates timestamp and increments timesShown`() {
        val word = Word(word = "apple", translation = "maçã", timesShown = 5)

        val updated = word.withUpdatedLastShown()

        assertNotNull(updated.lastShownAt)
        assertEquals(6, updated.timesShown)
    }

    @Test
    fun `withNewWeight clamps value between MIN and MAX`() {
        val word = Word(word = "apple", translation = "maçã")

        val tooLow = word.withNewWeight(0)
        val tooHigh = word.withNewWeight(200)

        assertEquals(Word.MIN_WEIGHT, tooLow.weight)
        assertEquals(Word.MAX_WEIGHT, tooHigh.weight)
    }

    @Test
    fun `isValidWord returns true for non-blank strings`() {
        assertTrue(Word.isValidWord("hello"))
        assertTrue(Word.isValidWord("a"))
    }

    @Test
    fun `isValidWord returns false for blank strings`() {
        assertFalse(Word.isValidWord(""))
        assertFalse(Word.isValidWord("   "))
        assertFalse(Word.isValidWord("\t"))
        assertFalse(Word.isValidWord("\n"))
    }
}