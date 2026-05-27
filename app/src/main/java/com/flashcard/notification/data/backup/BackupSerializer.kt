package com.flashcard.notification.data.backup

import com.flashcard.notification.domain.model.Word
import kotlinx.serialization.json.Json
import kotlinx.serialization.encodeToString
import kotlinx.serialization.decodeFromString

object BackupSerializer {

    private val json = Json {
        prettyPrint = true
        prettyPrintIndent = "  "
        ignoreUnknownKeys = true
        isLenient = true
    }

    fun serialize(words: List<Word>): String {
        val entries = words.map { it.toBackupEntry() }
        val data = BackupData(
            version = 1,
            exportedAt = System.currentTimeMillis(),
            words = entries
        )
        return json.encodeToString(data)
    }

    fun deserialize(jsonString: String): BackupData {
        return json.decodeFromString(jsonString)
    }

    private fun Word.toBackupEntry(): WordBackupEntry = WordBackupEntry(
        id = id.toString(),
        word = word,
        translation = translation,
        examples = examples,
        weight = weight,
        createdAt = createdAt,
        lastShownAt = lastShownAt,
        timesShown = timesShown
    )
}
