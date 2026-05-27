package com.flashcard.notification.ui.settings

import com.flashcard.notification.data.repository.SettingsRepository
import com.flashcard.notification.notification.TimerScheduler
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.mockito.Mock
import org.mockito.MockitoAnnotations
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

class SettingsViewModelTest {

    @Mock
    private lateinit var repository: SettingsRepository

    @Mock
    private lateinit var timerScheduler: TimerScheduler

    private lateinit var viewModel: SettingsViewModel
    private lateinit var testScope: TestScope

    @Before
    fun setup() {
        MockitoAnnotations.openMocks(this)
        whenever(repository.getInterval()).thenReturn(60)
        whenever(repository.getTimerEnabled()).thenReturn(true)
        testScope = TestScope()
        viewModel = SettingsViewModel(repository, timerScheduler, testScope)
    }

    @Test
    fun `initial state loads from repository`() {
        val state = viewModel.uiState.value

        assertEquals(60, state.intervalMinutes)
        assertTrue(state.timerEnabled)
    }

    @Test
    fun `IncrementInterval increases interval by 1`() = runTest {
        viewModel.onEvent(SettingsEvent.IncrementInterval)

        assertEquals(61, viewModel.uiState.value.intervalMinutes)
    }

    @Test
    fun `DecrementInterval decreases interval when greater than MIN`() = runTest {
        viewModel.onEvent(SettingsEvent.DecrementInterval)

        assertEquals(59, viewModel.uiState.value.intervalMinutes)
    }

    @Test
    fun `DecrementInterval does not go below MIN`() = runTest {
        // Decrement several times from initial 60
        repeat(59) {
            viewModel.onEvent(SettingsEvent.DecrementInterval)
        }
        // Now at 1 (MIN)
        val stateAtMin = viewModel.uiState.value.intervalMinutes
        assertEquals(1, stateAtMin)

        // Decrement should not change value
        viewModel.onEvent(SettingsEvent.DecrementInterval)
        assertEquals(1, viewModel.uiState.value.intervalMinutes)
    }

    @Test
    fun `SetTimerEnabled updates state`() = runTest {
        viewModel.onEvent(SettingsEvent.SetTimerEnabled(false))

        assertFalse(viewModel.uiState.value.timerEnabled)
    }

    @Test
    fun `SetTimerEnabled true sets to enabled`() = runTest {
        viewModel.onEvent(SettingsEvent.SetTimerEnabled(false))
        viewModel.onEvent(SettingsEvent.SetTimerEnabled(true))

        assertTrue(viewModel.uiState.value.timerEnabled)
    }

    @Test
    fun `SetTimerEnabled false cancels timer`() = runTest {
        viewModel.onEvent(SettingsEvent.SetTimerEnabled(false))

        verify(timerScheduler).cancel()
    }

    @Test
    fun `SetTimerEnabled true schedules timer with interval`() = runTest {
        viewModel.onEvent(SettingsEvent.SetTimerEnabled(true))

        verify(timerScheduler).schedule(60)
    }

    @Test
    fun `IncrementInterval reschedules when enabled`() = runTest {
        viewModel.onEvent(SettingsEvent.IncrementInterval)
        // Need to wait for the coroutine started by debounce to complete
        testScope.testScheduler.advanceUntilIdle()

        verify(timerScheduler).schedule(61)
    }

    @Test
    fun `DecrementInterval reschedules when enabled`() = runTest {
        viewModel.onEvent(SettingsEvent.DecrementInterval)
        testScope.testScheduler.advanceUntilIdle()

        verify(timerScheduler).schedule(59)
    }

    @Test
    fun `IncrementInterval debounces multiple rapid changes`() = runTest {
        viewModel.onEvent(SettingsEvent.IncrementInterval)
        viewModel.onEvent(SettingsEvent.IncrementInterval)
        viewModel.onEvent(SettingsEvent.IncrementInterval)
        testScope.testScheduler.advanceUntilIdle()

        // Should only schedule once with final value (63 = 60 + 3)
        verify(timerScheduler).schedule(63)
    }

    @Test
    fun `IncrementInterval does not reschedule when disabled`() = runTest {
        viewModel.onEvent(SettingsEvent.SetTimerEnabled(false))
        viewModel.onEvent(SettingsEvent.IncrementInterval)
        testScope.testScheduler.advanceUntilIdle()

        verify(timerScheduler, org.mockito.Mockito.never()).schedule(org.mockito.ArgumentMatchers.anyInt())
    }
}