package com.jjrapps.aquihaytomate.domain.usecase

import com.jjrapps.aquihaytomate.domain.model.SlotType
import com.jjrapps.aquihaytomate.domain.model.TickSound
import com.jjrapps.aquihaytomate.domain.model.TimerSettings
import com.jjrapps.aquihaytomate.domain.model.TimerState
import com.jjrapps.aquihaytomate.domain.model.TimerStatus
import com.jjrapps.aquihaytomate.domain.repository.SoundEnvironment
import com.jjrapps.aquihaytomate.testing.FakeSettingsRepository
import com.jjrapps.aquihaytomate.testing.FakeSoundEnvironmentMonitor
import com.jjrapps.aquihaytomate.testing.FakeTimerStateRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ObserveTickUseCaseTest {

    private val running = TimerState.EMPTY.copy(
        status = TimerStatus.RUNNING,
        slotType = SlotType.FOCUS,
        endAtElapsedRealtimeMs = 60_000L,
    )
    private val on = TimerSettings(tickEnabled = true, tickSound = TickSound.METRONOME)

    private fun soundFor(
        state: TimerState = running,
        settings: TimerSettings = on,
        environment: SoundEnvironment = SoundEnvironment(),
    ) = TickPolicy.soundFor(state, settings, environment)

    @Test
    fun `a running pomodoro ticks with the chosen sound`() {
        assertEquals(TickSound.METRONOME, soundFor())
    }

    @Test
    fun `nothing ticks with the default settings`() {
        assertNull(soundFor(settings = TimerSettings()))
    }

    @Test
    fun `breaks do not tick`() {
        assertNull(soundFor(state = running.copy(slotType = SlotType.SHORT_BREAK)))
        assertNull(soundFor(state = running.copy(slotType = SlotType.LONG_BREAK)))
    }

    @Test
    fun `only a running timer ticks`() {
        (TimerStatus.entries - TimerStatus.RUNNING).forEach { status ->
            assertNull(status.name, soundFor(state = running.copy(status = status)))
        }
    }

    @Test
    fun `either vibration only switch silences the tick`() {
        assertNull(soundFor(settings = on.copy(vibrationOnly = true)))
        assertNull(soundFor(settings = on.copy(vibrationOnlySession = true)))
    }

    @Test
    fun `a silenced phone or a call silences the tick`() {
        assertNull(soundFor(environment = SoundEnvironment(ringerMode = RingerMode.SILENT)))
        assertNull(soundFor(environment = SoundEnvironment(ringerMode = RingerMode.VIBRATE)))
        assertNull(soundFor(environment = SoundEnvironment(inCall = true)))
    }

    @Test
    fun `changes apply while the slot runs, and unrelated ones do not restart the tick`() = runTest {
        val states = FakeTimerStateRepository(running)
        val settings = FakeSettingsRepository(on)
        val environment = FakeSoundEnvironmentMonitor()
        val seen = mutableListOf<TickSound?>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            ObserveTickUseCase(states, settings, environment)().collect { seen += it?.sound }
        }

        settings.setDailyGoal(3)
        settings.setTickSound(TickSound.SOFT)
        environment.set(SoundEnvironment(inCall = true))
        environment.set(SoundEnvironment())
        states.write(running.copy(status = TimerStatus.PAUSED))

        assertEquals(
            listOf(TickSound.METRONOME, TickSound.SOFT, null, TickSound.SOFT, null),
            seen,
        )
    }
}
