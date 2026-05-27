package com.flashcard.notification

import android.app.Application
import android.content.Context
import com.flashcard.notification.data.local.FlashCardDatabase

class FlashCardApp : Application() {

    val database: FlashCardDatabase by lazy {
        FlashCardDatabase.getDatabase(this)
    }

    val sharedPreferences: android.content.SharedPreferences by lazy {
        getSharedPreferences("flash_card_prefs", Context.MODE_PRIVATE)
    }
}