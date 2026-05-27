package com.flashcard.notification

import android.Manifest
import android.app.NotificationManager
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import com.flashcard.notification.data.repository.SettingsRepository
import com.flashcard.notification.notification.NotificationHelper
import com.flashcard.notification.notification.SchedulerHelper
import com.flashcard.notification.ui.theme.FlashCardTheme

class MainActivity : ComponentActivity() {

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { _ -> }

    private var initialWordId: String? = null
    private var onWordIdFromNotification: ((String?) -> Unit)? = null

    private fun extractWordIdFromIntent(): String? {
        return intent.getStringExtra(NotificationHelper.EXTRA_WORD_ID)
            ?: SettingsRepository(getSharedPreferences("flash_card_prefs", MODE_PRIVATE))
                .getCurrentNotificationWordId()
    }

    private fun handleNotificationAndClear() {
        val settingsRepository = SettingsRepository(getSharedPreferences("flash_card_prefs", MODE_PRIVATE))
        val currentNotificationId = settingsRepository.getCurrentNotificationId()
        if (currentNotificationId != 0) {
            val notificationManager = getSystemService(NotificationManager::class.java)
            notificationManager.cancel(currentNotificationId)
            settingsRepository.clearCurrentNotification()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        NotificationHelper.createNotificationChannel(this)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED
            ) {
                requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }

        initialWordId = extractWordIdFromIntent()
        handleNotificationAndClear()

        val timerEnabled = SettingsRepository(getSharedPreferences("flash_card_prefs", MODE_PRIVATE)).getTimerEnabled()
        if (timerEnabled) {
            SchedulerHelper.scheduleFlashCardWork(this, SettingsRepository(getSharedPreferences("flash_card_prefs", MODE_PRIVATE)).getInterval())
        }

        setContent {
            FlashCardTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    var wordIdFromNotification by remember { mutableStateOf(initialWordId) }

                    // Register callback for when onNewIntent is called
                    onWordIdFromNotification = { newWordId ->
                        wordIdFromNotification = newWordId
                    }

                    FlashCardNavHost(
                        initialWordId = wordIdFromNotification
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: android.content.Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        val newWordId = extractWordIdFromIntent()
        handleNotificationAndClear()
        onWordIdFromNotification?.invoke(newWordId)
    }
}