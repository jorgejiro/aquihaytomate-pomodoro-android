package com.jjrapps.aquihaytomate.domain.repository

import com.jjrapps.aquihaytomate.domain.usecase.RingerMode
import kotlinx.coroutines.flow.Flow

/**
 * What the phone is doing that decides whether a continuous sound is welcome.
 *
 * @param inCall a call is ringing or under way, over the network or an app.
 */
data class SoundEnvironment(
    val ringerMode: RingerMode = RingerMode.NORMAL,
    val inCall: Boolean = false,
)

interface SoundEnvironmentMonitor {

    /** Emits the current state immediately and then on every change. Cold, like [ChargingMonitor]. */
    val environment: Flow<SoundEnvironment>
}
