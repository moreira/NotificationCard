package com.flashcard.notification.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.flashcard.notification.data.repository.SettingsRepository

class BootReceiver : BroadcastReceiver() {
    private val TAG = "BootReceiver"

    override fun onReceive(context: Context, intent: Intent) {
        Log.d(TAG, "onReceive received action: ${intent.action}")

        if (intent.action != Intent.ACTION_BOOT_COMPLETED) {
            Log.d(TAG, "Ignoring non-BOOT_COMPLETED action")
            return
        }

        Log.d(TAG, "BOOT_COMPLETED received, checking timer settings")

        val sharedPreferences = context.getSharedPreferences("flash_card_prefs", Context.MODE_PRIVATE)
        val settingsRepository = SettingsRepository(sharedPreferences)

        val timerEnabled = settingsRepository.getTimerEnabled()
        Log.d(TAG, "timerEnabled: $timerEnabled")

        if (settingsRepository.getTimerEnabled()) {
            val intervalMinutes = settingsRepository.getInterval()
            Log.d(TAG, "Rescheduling work with interval: $intervalMinutes minutes")
            SchedulerHelper.scheduleFlashCardWork(context, intervalMinutes)
            Log.d(TAG, "Rescheduling complete")
        } else {
            Log.d(TAG, "Timer disabled, not rescheduling")
        }
    }
}