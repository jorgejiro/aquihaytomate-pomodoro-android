package com.jjrapps.aquihaytomate.domain.usecase

import com.jjrapps.aquihaytomate.domain.repository.SettingsRepository
import com.jjrapps.aquihaytomate.domain.repository.TimerStateRepository
import java.time.Clock
import javax.inject.Inject

/**
 * Abandons the cycle by hand: back to a stopped first pomodoro, with the next start opening a new batch.
 *
 * It only acts on a stopped timer (see `TimerState.canRestartCycle`), so there is never focus time to
 * record here: [ResetTimerUseCase] already did it on the way to `IDLE`. The history is not touched.
 *
 * See docs/decisions/019-nuevo-ciclo-ocupa-el-hueco-de-reiniciar.md.
 */
class RestartCycleUseCase @Inject constructor(
    private val timerStateRepository: TimerStateRepository,
    private val settingsRepository: SettingsRepository,
    private val syncTimerRuntime: SyncTimerRuntimeUseCase,
    private val clock: Clock,
) {

    /** @return true when there was a cycle to leave behind. */
    suspend operator fun invoke(): Boolean {
        val settings = settingsRepository.current()
        val nowEpochMs = clock.millis()

        // Decided inside the update: the widget may have started the timer since the button was drawn.
        val changed = timerStateRepository.update { current ->
            if (current.canRestartCycle) TimerTransitions.freshCycle(settings, nowEpochMs) else null
        }
        if (changed) syncTimerRuntime()
        return changed
    }
}
