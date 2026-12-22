package com.jjrapps.aquihaytomate.domain.repository

import com.jjrapps.aquihaytomate.domain.model.TickSound

/**
 * Plays the ticking of a running pomodoro.
 *
 * Every injection gets its own instance, so stopping the preview in Settings cannot stop the tick of the
 * timer service.
 */
interface TickPlayer {

    /** Starts ticking now, replacing whatever this player was playing, for [durationMs] at most. */
    fun play(sound: TickSound, durationMs: Long)

    fun stop()
}
