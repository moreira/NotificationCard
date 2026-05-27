package com.flashcard.notification.notification

import android.content.Context
import android.content.Intent
import android.app.NotificationManager
import android.app.PendingIntent
import androidx.core.app.NotificationCompat
import com.flashcard.notification.domain.model.Word
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.ArgumentCaptor
import org.mockito.Mock
import org.mockito.Mockito.*
import org.mockito.junit.MockitoJUnitRunner
import java.util.UUID

@RunWith(MockitoJUnitRunner::class)
class NotificationHelperTest {

    @Mock
    private lateinit var context: Context

    @Mock
    private lateinit var notificationManager: NotificationManager

    @Test
    fun `sanitizeForNotification removes newlines and trims`() {
        val input = "  line1\nline2\r\nline3  \n"
        val result = NotificationHelper.sanitizeForNotification(input)
        assertEquals("line1 line2 line3", result)
    }

    @Test
    fun `sanitizeForNotification handles empty string`() {
        val result = NotificationHelper.sanitizeForNotification("")
        assertEquals("", result)
    }

    @Test
    fun `CHANNEL_ID is correct`() {
        assertEquals("flash_cards", NotificationHelper.CHANNEL_ID)
    }

    @Test
    fun `EXTRA_WORD_ID is correct`() {
        assertEquals("wordId", NotificationHelper.EXTRA_WORD_ID)
    }

    @Test
    fun `ACTION_SHOW_MORE has correct value`() {
        assertEquals("com.flashcard.notification.SHOW_MORE", NotificationHelper.ACTION_SHOW_MORE)
    }

    @Test
    fun `ACTION_SHOW_LESS has correct value`() {
        assertEquals("com.flashcard.notification.SHOW_LESS", NotificationHelper.ACTION_SHOW_LESS)
    }

    @Test
    fun `ACTION_OK has correct value`() {
        assertEquals("com.flashcard.notification.ACTION_OK", NotificationHelper.ACTION_OK)
    }
}