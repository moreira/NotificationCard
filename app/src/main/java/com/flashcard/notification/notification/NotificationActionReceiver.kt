package com.flashcard.notification.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.app.NotificationManager
import android.util.Log
import com.flashcard.notification.data.local.FlashCardDatabase
import com.flashcard.notification.data.repository.SettingsRepository
import com.flashcard.notification.data.repository.WordRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.UUID

class NotificationActionReceiver : BroadcastReceiver() {
    private val TAG = "NotificationAction"

    override fun onReceive(context: Context, intent: Intent) {
        Log.d(TAG, "onReceive action: ${intent.action}")

        val wordIdString = intent.getStringExtra(NotificationHelper.EXTRA_WORD_ID) ?: run {
            Log.d(TAG, "No wordId extra, returning")
            return
        }
        Log.d(TAG, "wordIdString: $wordIdString")

        val wordId = try {
            UUID.fromString(wordIdString)
        } catch (e: IllegalArgumentException) {
            Log.d(TAG, "Invalid UUID: $wordIdString")
            return
        }

        val scope = CoroutineScope(Dispatchers.IO)
        scope.launch {
            val database = FlashCardDatabase.getDatabase(context)
            val repository = WordRepository(database.wordDao())

            val word = repository.getWordById(wordId) ?: run {
                Log.d(TAG, "Word not found for id: $wordId")
                return@launch
            }
            Log.d(TAG, "Found word: ${word.word}")

            val updatedWord = when (intent.action) {
                NotificationHelper.ACTION_SHOW_MORE -> {
                    Log.d(TAG, "Action: SHOW_MORE, incrementing weight")
                    word.withIncrementedWeight()
                }
                NotificationHelper.ACTION_SHOW_LESS -> {
                    Log.d(TAG, "Action: SHOW_LESS, decrementing weight")
                    word.withDecrementedWeight()
                }
                NotificationHelper.ACTION_OK -> {
                    Log.d(TAG, "Action: OK, keeping weight unchanged")
                    word
                }
                else -> {
                    Log.d(TAG, "Unknown action: ${intent.action}")
                    return@launch
                }
            }

            repository.update(updatedWord)
            Log.d(TAG, "Word updated, new weight: ${updatedWord.weight}")

            dismissNotification(context, wordIdString)

            val sharedPreferences = context.getSharedPreferences("flash_card_prefs", Context.MODE_PRIVATE)
            val settingsRepository = SettingsRepository(sharedPreferences)

            if (settingsRepository.getTimerEnabled()) {
                val intervalMinutes = settingsRepository.getInterval()
                Log.d(TAG, "Rescheduling next notification in $intervalMinutes minutes")
                SchedulerHelper.scheduleFlashCardWork(context, intervalMinutes)
            }
        }
    }

    private fun dismissNotification(context: Context, wordIdString: String) {
        Log.d(TAG, "dismissNotification called for wordIdString: $wordIdString")
        val notificationManager = context.getSystemService(NotificationManager::class.java)

        val sharedPreferences = context.getSharedPreferences("flash_card_prefs", Context.MODE_PRIVATE)
        val settingsRepository = SettingsRepository(sharedPreferences)

        val storedNotificationId = settingsRepository.getCurrentNotificationId()
        val notificationId = if (storedNotificationId != 0) {
            storedNotificationId
        } else {
            NotificationHelper.NOTIFICATION_ID_BASE + wordIdString.hashCode()
        }

        notificationManager.cancel(notificationId)
        settingsRepository.clearCurrentNotification()
        Log.d(TAG, "Notification dismissed with id: $notificationId")
    }
}