package com.flashcard.notification.data.backup

import kotlinx.serialization.Serializable

@Serializable
data class BackupData(
    val version: Int,
    val exportedAt: Long,
    val words: List<WordBackupEntry>
)
