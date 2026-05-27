package com.flashcard.notification.data.repository

import com.flashcard.notification.data.local.WordDao
import com.flashcard.notification.data.local.WordEntity
import com.flashcard.notification.domain.model.Word
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID

class WordRepository(
    private val wordDao: WordDao
) {

    fun getAll(): Flow<List<Word>> {
        return wordDao.getAll().map { entities ->
            entities.map { it.toDomainModel() }
        }
    }

    fun getById(id: UUID): Flow<Word?> {
        return wordDao.getById(id.toString()).map { it?.toDomainModel() }
    }

    suspend fun getWordById(id: UUID): Word? {
        return wordDao.getWordById(id.toString())?.toDomainModel()
    }

    fun getRandom(): Flow<Word?> {
        return wordDao.getRandom().map { it?.toDomainModel() }
    }

    suspend fun insert(word: Word) {
        wordDao.insert(WordEntity.fromDomainModel(word))
    }

    suspend fun upsertAll(words: List<Word>) {
        wordDao.insertAll(words.map { WordEntity.fromDomainModel(it) })
    }

    suspend fun update(word: Word) {
        wordDao.update(WordEntity.fromDomainModel(word))
    }

    suspend fun delete(word: Word) {
        wordDao.delete(WordEntity.fromDomainModel(word))
    }

    suspend fun deleteAll() {
        wordDao.deleteAll()
    }

    suspend fun getRandomWordByWeight(): Word? {
        val words = wordDao.getAllWords()
        if (words.isEmpty()) return null

        val totalWeight = words.sumOf { it.weight }
        if (totalWeight == 0) {
            return words.random().toDomainModel()
        }

        var randomValue = (0 until totalWeight).random()
        for (entity in words) {
            randomValue -= entity.weight
            if (randomValue < 0) {
                return entity.toDomainModel()
            }
        }
        return words.random().toDomainModel()
    }

    suspend fun hasWords(): Boolean {
        return wordDao.getWordCount() > 0
    }

    suspend fun getAllWords(): List<Word> {
        return wordDao.getAllWords().map { it.toDomainModel() }
    }
}