package com.jjrapps.aquihaytomate.domain.usecase

import com.jjrapps.aquihaytomate.domain.model.SlotType
import com.jjrapps.aquihaytomate.domain.model.TickSound
import com.jjrapps.aquihaytomate.domain.model.TimerSettings
import com.jjrapps.aquihaytomate.domain.model.TimerState
import com.jjrapps.aquihaytomate.domain.model.TimerStatus
import com.jjrapps.aquihaytomate.domain.repository.SoundEnvironment

/** Decides whether the timer ticks, and with which sound. See docs/decisions/020-*. */
object TickPolicy {

    /** The sound that should be ticking, or null for silence. Only focus slots tick: a break is a rest. */
    fun soundFor(
        state: TimerState,
        settings: TimerSettings,
        environment: SoundEnvironment,
    ): TickSound? = settings.tickSound.takeIf {
        settings.tickEnabled &&
            !settings.vibrationOnlyActive &&
            state.status == TimerStatus.RUNNING &&
            state.slotType == SlotType.FOCUS &&
            isWelcome(environment)
    }

    /**
     * Silent and vibrate mode mute it, as they do the end-of-slot alert, although the framework would let
     * media through. So does a call.
     */
    fun isWelcome(environment: SoundEnvironment): Boolean =
        environment.ringerMode == RingerMode.NORMAL && !environment.inCall
}
