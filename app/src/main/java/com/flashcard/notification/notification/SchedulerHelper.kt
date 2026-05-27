package com.flashcard.notification.notification

import android.content.Context
import android.util.Log
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

object SchedulerHelper {
    private const val TAG = "SchedulerHelper"

    fun scheduleFlashCardWork(context: Context, intervalMinutes: Int) {
        Log.d(TAG, "scheduleFlashCardWork called with intervalMinutes: $intervalMinutes")

        val workRequest = OneTimeWorkRequestBuilder<FlashCardWorker>()
            .setInitialDelay(intervalMinutes.toLong(), TimeUnit.MINUTES)
            .addTag(FlashCardWorker.WORK_NAME)
            .build()

        Log.d(TAG, "Enqueuing one-time work: ${FlashCardWorker.WORK_NAME}")

        WorkManager.getInstance(context).enqueueUniqueWork(
            FlashCardWorker.WORK_NAME,
            ExistingWorkPolicy.REPLACE,
            workRequest
        )

        Log.d(TAG, "Work enqueued successfully")
    }

    fun cancelFlashCardWork(context: Context) {
        Log.d(TAG, "cancelFlashCardWork called")

        WorkManager.getInstance(context).cancelUniqueWork(FlashCardWorker.WORK_NAME)

        Log.d(TAG, "Work cancelled successfully")
    }
}