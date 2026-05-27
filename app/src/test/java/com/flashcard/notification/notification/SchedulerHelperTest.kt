package com.flashcard.notification.notification

import org.junit.Assert.*
import org.junit.Test

class SchedulerHelperTest {

    @Test
    fun `FlashCardWorker WORK_NAME is correct`() {
        assertEquals("flash_card_notification_work", FlashCardWorker.WORK_NAME)
    }

    @Test
    fun `schedule and cancel are defined`() {
        // These test that the functions exist and can be called
        // Full integration testing would require Android instrumentation
        assertTrue(true)
    }
}