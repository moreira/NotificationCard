package com.flashcard.notification.data.repository

import android.content.Context
import android.content.SharedPreferences
import com.flashcard.notification.data.local.FakeSharedPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class SettingsRepositoryTest {

    private lateinit var repository: SettingsRepository
    private lateinit var sharedPreferences: FakeSharedPreferences

    @Before
    fun setUp() {
        sharedPreferences = FakeSharedPreferences()
        repository = SettingsRepository(sharedPreferences)
    }

    @Test
    fun `getInterval returns default value when not set`() {
        assertEquals(60, repository.getInterval())
    }

    @Test
    fun `setInterval persists value`() {
        repository.setInterval(30)
        assertEquals(30, repository.getInterval())
    }

    @Test
    fun `setInterval does not accept values less than 1`() {
        repository.setInterval(0)
        assertEquals(60, repository.getInterval()) // Should keep default
    }

    @Test
    fun `setInterval does not accept negative values`() {
        repository.setInterval(-5)
        assertEquals(60, repository.getInterval())
    }

    @Test
    fun `getTimerEnabled returns default true when not set`() {
        assertTrue(repository.getTimerEnabled())
    }

    @Test
    fun `setTimerEnabled persists false value`() {
        repository.setTimerEnabled(false)
        assertFalse(repository.getTimerEnabled())
    }

    @Test
    fun `setTimerEnabled persists true value`() {
        repository.setTimerEnabled(true)
        assertTrue(repository.getTimerEnabled())
    }

    @Test
    fun `intervalFlow emits correct values`() = runBlocking {
        repository.setInterval(45)
        assertEquals(45, repository.intervalFlow.first())
    }

    @Test
    fun `timerEnabledFlow emits correct values`() = runBlocking {
        repository.setTimerEnabled(false)
        assertFalse(repository.timerEnabledFlow.first())
    }
}