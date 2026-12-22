package com.jjrapps.aquihaytomate.domain.model

import androidx.annotation.StringRes
import com.jjrapps.aquihaytomate.R

/**
 * The ticking sounds a running pomodoro can make. All of them beat once per second.
 *
 * [id] is the stable key written to DataStore, like [AlertSound.id]. How each one sounds lives in
 * `alert/TickSynth`.
 */
enum class TickSound(val id: String, @param:StringRes val labelRes: Int) {
    CLOCK("clock", R.string.tick_sound_clock),
    WATCH("watch", R.string.tick_sound_watch),
    METRONOME("metronome", R.string.tick_sound_metronome),
    SOFT("soft", R.string.tick_sound_soft),
    ;

    companion object {
        val DEFAULT = CLOCK

        fun fromId(id: String?): TickSound = entries.firstOrNull { it.id == id } ?: DEFAULT
    }
}
