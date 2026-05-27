package com.flashcard.notification.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.core.app.NotificationCompat
import com.flashcard.notification.MainActivity
import com.flashcard.notification.R
import com.flashcard.notification.domain.model.Word

object NotificationHelper {
    private const val TAG = "NotificationHelper"

    const val CHANNEL_ID = "flash_cards"
    const val CHANNEL_NAME = "Flash Cards"
    const val CHANNEL_DESCRIPTION = "Notificações de vocabulário para estudo"

    const val EXTRA_WORD_ID = "wordId"

    const val ACTION_SHOW_MORE = "com.flashcard.notification.SHOW_MORE"
    const val ACTION_SHOW_LESS = "com.flashcard.notification.SHOW_LESS"
    const val ACTION_OK = "com.flashcard.notification.ACTION_OK"

    const val NOTIFICATION_ID_BASE = 1000

    fun createNotificationChannel(context: Context) {
        Log.d(TAG, "Creating notification channel: $CHANNEL_ID")
        val channel = NotificationChannel(
            CHANNEL_ID,
            CHANNEL_NAME,
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = CHANNEL_DESCRIPTION
            enableVibration(true)
            setShowBadge(true)
        }

        val notificationManager = context.getSystemService(NotificationManager::class.java)
        notificationManager.createNotificationChannel(channel)
        Log.d(TAG, "Notification channel created successfully")
    }

    fun buildShowMoreIntent(context: Context, wordId: String): PendingIntent {
        val intent = Intent(context, NotificationActionReceiver::class.java).apply {
            action = ACTION_SHOW_MORE
            putExtra(EXTRA_WORD_ID, wordId)
        }
        return PendingIntent.getBroadcast(
            context,
            wordId.hashCode() + 1,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    fun buildShowLessIntent(context: Context, wordId: String): PendingIntent {
        val intent = Intent(context, NotificationActionReceiver::class.java).apply {
            action = ACTION_SHOW_LESS
            putExtra(EXTRA_WORD_ID, wordId)
        }
        return PendingIntent.getBroadcast(
            context,
            wordId.hashCode() + 2,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    fun buildOkIntent(context: Context, wordId: String): PendingIntent {
        val intent = Intent(context, NotificationActionReceiver::class.java).apply {
            action = ACTION_OK
            putExtra(EXTRA_WORD_ID, wordId)
        }
        return PendingIntent.getBroadcast(
            context,
            wordId.hashCode() + 3,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    fun buildContentIntent(context: Context, wordId: String): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_WORD_ID, wordId)
        }
        return PendingIntent.getActivity(
            context,
            wordId.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    fun buildNotification(
        context: Context,
        word: Word,
        notificationId: Int
    ): android.app.Notification {
        Log.d(TAG, "buildNotification called for word: ${word.word}, notificationId: $notificationId")

        val contentIntent = buildContentIntent(context, word.id.toString())
        val showMoreIntent = buildShowMoreIntent(context, word.id.toString())
        val showLessIntent = buildShowLessIntent(context, word.id.toString())
        val okIntent = buildOkIntent(context, word.id.toString())

        val notificationStyle = NotificationCompat.BigTextStyle()
        notificationStyle.setBigContentTitle(word.translation+"\n"+word.examples)

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("Flash Card")
            .setContentText(word.word)
            .setStyle(notificationStyle)
            .setContentIntent(contentIntent)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .addAction(android.R.drawable.btn_minus, "Mostrar menos", showLessIntent)
            .addAction(0, "Ok", okIntent)
            .addAction(android.R.drawable.btn_plus, "Mostrar mais", showMoreIntent)
            .build()

        Log.d(TAG, "Notification built successfully")
        return notification
    }

    fun sanitizeForNotification(text: String): String {
        return text
            .replace("\n", " ")
            .replace("\r", "")
            .trim()
    }
}