package com.jjrapps.aquihaytomate.domain.usecase

import com.jjrapps.aquihaytomate.domain.repository.SettingsRepository
import javax.inject.Inject

/**
 * The "vibration" button of the Timer screen: switches vibration-only mode for this session, until the
 * app is closed and opened again.
 *
 * When the mode is on from Settings the button does nothing: Settings owns it until Settings turns it
 * off, and the button shows it as on so the screen never contradicts what will happen.
 */
class ToggleVibrationOnlyUseCase @Inject constructor(
    private val settingsRepository: SettingsRepository,
) {
    suspend operator fun invoke() {
        val settings = settingsRepository.current()
        if (settings.vibrationOnly) return
        settingsRepository.setVibrationOnlySession(!settings.vibrationOnlySession)
    }
}
