package com.jjrapps.aquihaytomate.domain.usecase

import com.jjrapps.aquihaytomate.domain.model.TickSound
import com.jjrapps.aquihaytomate.domain.model.TimerState
import com.jjrapps.aquihaytomate.domain.repository.SettingsRepository
import com.jjrapps.aquihaytomate.domain.repository.SoundEnvironmentMonitor
import com.jjrapps.aquihaytomate.domain.repository.TimerStateRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged

/** The [sound] to tick with and the running slot it belongs to, whose deadline sets the beat. */
data class Tick(val sound: TickSound, val state: TimerState)

/** The tick that should be sounding right now, or null for silence. Emits only when that changes. */
class ObserveTickUseCase @Inject constructor(
    private val timerStateRepository: TimerStateRepository,
    private val settingsRepository: SettingsRepository,
    private val soundEnvironmentMonitor: SoundEnvironmentMonitor,
) {

    operator fun invoke(): Flow<Tick?> = combine(
        timerStateRepository.state,
        settingsRepository.settings,
        soundEnvironmentMonitor.environment,
    ) { state, settings, environment ->
        TickPolicy.soundFor(state, settings, environment)?.let { Tick(it, state) }
    }.distinctUntilChanged()
}
