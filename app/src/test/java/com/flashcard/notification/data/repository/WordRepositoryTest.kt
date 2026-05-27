package com.flashcard.notification.data.repository

import com.flashcard.notification.data.local.WordDao
import com.flashcard.notification.data.local.WordEntity
import com.flashcard.notification.domain.model.Word
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.mockito.Mock
import org.mockito.MockitoAnnotations
import org.mockito.kotlin.any
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import java.util.UUID

class WordRepositoryTest {

    @Mock
    private lateinit var wordDao: WordDao

    private lateinit var repository: WordRepository

    @Before
    fun setup() {
        MockitoAnnotations.openMocks(this)
        repository = WordRepository(wordDao)
    }

    @Test
    fun `getAll returns flow of words mapped from entities`() = runTest {
        val id1 = UUID.randomUUID()
        val id2 = UUID.randomUUID()
        val entities = listOf(
            WordEntity(id1.toString(), "apple", "maçã", "", 20, 0, null, 0),
            WordEntity(id2.toString(), "banana", "banana", "", 15, 0, null, 0)
        )
        whenever(wordDao.getAll()).thenReturn(flowOf(entities))

        val words = repository.getAll().first()

        assertEquals(2, words.size)
        assertEquals("apple", words[0].word)
        assertEquals("banana", words[1].word)
    }

    @Test
    fun `getById returns word when exists`() = runTest {
        val id = UUID.randomUUID()
        val entity = WordEntity(id.toString(), "apple", "maçã", "", 20, 0, null, 0)
        whenever(wordDao.getById(id.toString())).thenReturn(flowOf(entity))

        val word = repository.getById(id).first()

        assertNotNull(word)
        assertEquals("apple", word?.word)
    }

    @Test
    fun `getById returns null when not exists`() = runTest {
        val id = UUID.randomUUID()
        whenever(wordDao.getById(id.toString())).thenReturn(flowOf(null))

        val word = repository.getById(id).first()

        assertNull(word)
    }

    @Test
    fun `getRandom returns word`() = runTest {
        val id = UUID.randomUUID()
        val entity = WordEntity(id.toString(), "apple", "maçã", "", 20, 0, null, 0)
        whenever(wordDao.getRandom()).thenReturn(flowOf(entity))

        val word = repository.getRandom().first()

        assertNotNull(word)
        assertEquals("apple", word?.word)
    }

    @Test
    fun `insert delegates to dao`() = runTest {
        val word = Word(word = "apple", translation = "maçã")

        repository.insert(word)

        verify(wordDao).insert(any<WordEntity>())
    }

    @Test
    fun `update delegates to dao`() = runTest {
        val word = Word(word = "apple", translation = "maçã")

        repository.update(word)

        verify(wordDao).update(any<WordEntity>())
    }

    @Test
    fun `delete delegates to dao`() = runTest {
        val word = Word(word = "apple", translation = "maçã")

        repository.delete(word)

        verify(wordDao).delete(any<WordEntity>())
    }

    @Test
    fun `deleteAll delegates to dao`() = runTest {
        repository.deleteAll()

        verify(wordDao).deleteAll()
    }

    @Test
    fun `getWordById returns word when exists`() = runTest {
        val id = UUID.randomUUID()
        val entity = WordEntity(id.toString(), "apple", "maçã", "", 20, 0, null, 0)
        whenever(wordDao.getWordById(id.toString())).thenReturn(entity)

        val word = repository.getWordById(id)

        assertNotNull(word)
        assertEquals("apple", word?.word)
    }

    @Test
    fun `getWordById returns null when not exists`() = runTest {
        val id = UUID.randomUUID()
        whenever(wordDao.getWordById(id.toString())).thenReturn(null)

        val word = repository.getWordById(id)

        assertNull(word)
    }
}