package com.flashcard.notification.notification

import android.app.NotificationManager
import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.flashcard.notification.data.local.FlashCardDatabase
import com.flashcard.notification.data.repository.SettingsRepository
import com.flashcard.notification.data.repository.WordRepository

class FlashCardWorker(
    private val context: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        Log.d("FlashCardWorker", "doWork started")

        val sharedPreferences = context.getSharedPreferences("flash_card_prefs", Context.MODE_PRIVATE)
        val settingsRepository = SettingsRepository(sharedPreferences)

        Log.d("FlashCardWorker", "timerEnabled: ${settingsRepository.getTimerEnabled()}")

        if (!settingsRepository.getTimerEnabled()) {
            Log.d("FlashCardWorker", "Timer disabled, skipping")
            return Result.success()
        }

        val database = FlashCardDatabase.getDatabase(context)
        val wordRepository = WordRepository(database.wordDao())

        val randomWord = wordRepository.getRandomWordByWeight()
            ?: run {
                Log.d("FlashCardWorker", "No words in database")
                return Result.success()
            }

        Log.d("FlashCardWorker", "Showing notification for word: ${randomWord.word}")

        val updatedWord = randomWord.withUpdatedLastShown()
        wordRepository.update(updatedWord)

        val notificationId = NotificationHelper.NOTIFICATION_ID_BASE + randomWord.id.toString().hashCode()
        Log.d("FlashCardWorker", "notificationId: $notificationId")

        settingsRepository.setCurrentNotificationWordId(updatedWord.id.toString())
        settingsRepository.setCurrentNotificationId(notificationId)

        val notification = NotificationHelper.buildNotification(context, updatedWord, notificationId)

        val notificationManager = context.getSystemService(NotificationManager::class.java)
        notificationManager.notify(notificationId, notification)

        Log.d("FlashCardWorker", "Notification shown successfully")
        return Result.success()
    }

    companion object {
        const val WORK_NAME = "flash_card_notification_work"
    }
}