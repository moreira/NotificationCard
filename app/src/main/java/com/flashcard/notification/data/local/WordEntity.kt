package com.flashcard.notification.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.flashcard.notification.domain.model.Word
import kotlinx.serialization.Serializable
import java.util.UUID

@Entity(tableName = "words")
@Serializable
data class WordEntity(
    @PrimaryKey
    val id: String,
    val word: String,
    val translation: String,
    val examples: String,
    val weight: Int,
    val createdAt: Long,
    val lastShownAt: Long?,
    val timesShown: Int
) {
    fun toDomainModel(): Word = Word(
        id = UUID.fromString(id),
        word = word,
        translation = translation,
        examples = examples,
        weight = weight,
        createdAt = createdAt,
        lastShownAt = lastShownAt,
        timesShown = timesShown
    )

    companion object {
        fun fromDomainModel(word: Word): WordEntity = WordEntity(
            id = word.id.toString(),
            word = word.word,
            translation = word.translation,
            examples = word.examples,
            weight = word.weight,
            createdAt = word.createdAt,
            lastShownAt = word.lastShownAt,
            timesShown = word.timesShown
        )
    }
}