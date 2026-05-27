package com.flashcard.notification.data.backup

import com.flashcard.notification.data.repository.WordRepository
import com.flashcard.notification.domain.model.Word
import java.util.UUID

class BackupRepository(
    private val wordRepository: WordRepository
) {

    suspend fun export(): List<Word> {
        return wordRepository.getAllWords()
    }

    suspend fun import(json: String): Int {
        val backupData = BackupSerializer.deserialize(json)
        val existingWords = wordRepository.getAllWords()

        val normalizedMap = existingWords.associateBy { it.word.trim().lowercase() }

        val processedWords = backupData.words.map { entry ->
            val normalizedKey = entry.word.trim().lowercase()
            val existing = normalizedMap[normalizedKey]

            if (existing != null) {
                existing.copy(
                    word = entry.word,
                    translation = entry.translation,
                    examples = entry.examples,
                    weight = entry.weight,
                    createdAt = entry.createdAt,
                    lastShownAt = entry.lastShownAt,
                    timesShown = entry.timesShown
                )
            } else {
                Word(
                    id = UUID.randomUUID(),
                    word = entry.word,
                    translation = entry.translation,
                    examples = entry.examples,
                    weight = entry.weight,
                    createdAt = entry.createdAt,
                    lastShownAt = entry.lastShownAt,
                    timesShown = entry.timesShown
                )
            }
        }

        wordRepository.upsertAll(processedWords)
        return processedWords.size
    }
}
