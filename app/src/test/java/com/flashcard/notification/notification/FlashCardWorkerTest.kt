package com.flashcard.notification.notification

import com.flashcard.notification.domain.model.Word
import org.junit.Assert.*
import org.junit.Test
import java.util.UUID

class FlashCardWorkerTest {

    @Test
    fun `WORK_NAME is correct`() {
        assertEquals("flash_card_notification_work", FlashCardWorker.WORK_NAME)
    }

    @Test
    fun `Word withUpdatedLastShown increments timesShown`() {
        val baseTime = System.currentTimeMillis()
        val word = Word(
            id = UUID.randomUUID(),
            word = "test",
            translation = "teste",
            examples = "",
            weight = 20,
            createdAt = baseTime,
            lastShownAt = null,
            timesShown = 5
        )

        val updatedWord = word.withUpdatedLastShown()

        assertEquals(6, updatedWord.timesShown)
        assertNotNull(updatedWord.lastShownAt)
        assertTrue(updatedWord.lastShownAt!! >= baseTime)
    }

    @Test
    fun `Word withIncrementedWeight increases weight by 1`() {
        val word = Word(
            word = "test",
            translation = "teste",
            weight = 20
        )

        val updatedWord = word.withIncrementedWeight()

        assertEquals(21, updatedWord.weight)
    }

    @Test
    fun `Word withDecrementedWeight decreases weight by 1`() {
        val word = Word(
            word = "test",
            translation = "teste",
            weight = 20
        )

        val updatedWord = word.withDecrementedWeight()

        assertEquals(19, updatedWord.weight)
    }
}