package com.jjrapps.aquihaytomate.domain.usecase

import com.jjrapps.aquihaytomate.domain.repository.SettingsRepository
import javax.inject.Inject

/**
 * Ends the vibration-only mode switched on from the Timer screen. Called on a cold launch of the app —
 * the user closed it and opened it again — never from a receiver or the service, which may run in a
 * process Android restarted on its own while the user still considers the app open.
 */
class EndVibrationOnlySessionUseCase @Inject constructor(
    private val settingsRepository: SettingsRepository,
) {
    suspend operator fun invoke() = settingsRepository.setVibrationOnlySession(false)
}
