package com.flashcard.notification.notification

import android.content.Context
import android.util.Log

interface TimerScheduler {
    fun schedule(intervalMinutes: Int)
    fun cancel()
}

class SchedulerHelperTimerScheduler(private val context: Context) : TimerScheduler {
    private val TAG = "TimerScheduler"

    override fun schedule(intervalMinutes: Int) {
        Log.d(TAG, "schedule called with intervalMinutes: $intervalMinutes")
        SchedulerHelper.scheduleFlashCardWork(context, intervalMinutes)
        Log.d(TAG, "schedule completed")
    }

    override fun cancel() {
        Log.d(TAG, "cancel called")
        SchedulerHelper.cancelFlashCardWork(context)
        Log.d(TAG, "cancel completed")
    }
}
