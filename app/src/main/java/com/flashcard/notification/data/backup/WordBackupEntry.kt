package com.flashcard.notification.data.backup

import kotlinx.serialization.Serializable

@Serializable
data class WordBackupEntry(
    val id: String? = null,
    val word: String,
    val translation: String,
    val examples: String = "",
    val weight: Int = 20,
    val createdAt: Long = System.currentTimeMillis(),
    val lastShownAt: Long? = null,
    val timesShown: Int = 0
)
