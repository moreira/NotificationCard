package com.flashcard.notification.domain.model

import java.util.UUID

data class Word(
    val id: UUID = UUID.randomUUID(),
    val word: String,
    val translation: String,
    val examples: String = "",
    val weight: Int = 20,
    val createdAt: Long = System.currentTimeMillis(),
    val lastShownAt: Long? = null,
    val timesShown: Int = 0
) {
    companion object {
        const val MIN_WEIGHT = 1
        const val MAX_WEIGHT = 100
        const val DEFAULT_WEIGHT = 20

        fun isValidWord(text: String): Boolean = text.isNotBlank()

        fun sanitize(text: String): String = text.trim()
    }

    fun isValid(): Boolean = isValidWord(word) && isValidWord(translation)

    fun withIncrementedWeight(): Word = copy(weight = (weight + 1).coerceAtMost(MAX_WEIGHT))

    fun withDecrementedWeight(): Word = copy(weight = (weight - 1).coerceAtLeast(MIN_WEIGHT))

    fun withUpdatedLastShown(): Word = copy(
        lastShownAt = System.currentTimeMillis(),
        timesShown = timesShown + 1
    )

    fun withNewWeight(newWeight: Int): Word = copy(
        weight = newWeight.coerceIn(MIN_WEIGHT, MAX_WEIGHT)
    )

    fun withSanitizedFields(): Word = copy(
        word = sanitize(word),
        translation = sanitize(translation),
        examples = examples.trim()
    )
}