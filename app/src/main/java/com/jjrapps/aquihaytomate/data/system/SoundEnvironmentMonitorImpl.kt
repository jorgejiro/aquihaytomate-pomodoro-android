package com.jjrapps.aquihaytomate.data.system

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.AudioManager
import androidx.core.content.ContextCompat
import com.jjrapps.aquihaytomate.domain.repository.SoundEnvironment
import com.jjrapps.aquihaytomate.domain.repository.SoundEnvironmentMonitor
import com.jjrapps.aquihaytomate.domain.usecase.RingerMode
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.distinctUntilChanged
import timber.log.Timber

/**
 * Ringer and call state, read from [AudioManager].
 *
 * Calls come from the audio mode rather than from telephony: it needs no permission and it also covers
 * calls made by other apps.
 */
@Singleton
class SoundEnvironmentMonitorImpl @Inject constructor(
    @param:ApplicationContext private val context: Context,
) : SoundEnvironmentMonitor {

    override val environment: Flow<SoundEnvironment> = callbackFlow {
        val audioManager = context.getSystemService(AudioManager::class.java)
        if (audioManager == null) {
            trySend(SoundEnvironment())
            awaitClose()
            return@callbackFlow
        }

        fun publish() {
            trySend(audioManager.soundEnvironment())
        }

        val ringerReceiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) = publish()
        }
        val modeListener = AudioManager.OnModeChangedListener { publish() }

        ContextCompat.registerReceiver(
            context,
            ringerReceiver,
            IntentFilter(AudioManager.RINGER_MODE_CHANGED_ACTION),
            ContextCompat.RECEIVER_NOT_EXPORTED,
        )
        audioManager.addOnModeChangedListener(context.mainExecutor, modeListener)
        publish()

        awaitClose {
            audioManager.removeOnModeChangedListener(modeListener)
            runCatching { context.unregisterReceiver(ringerReceiver) }
                .onFailure { Timber.w(it, "Ringer receiver was already gone") }
        }
    }.conflate().distinctUntilChanged()

    private fun AudioManager.soundEnvironment() = SoundEnvironment(
        ringerMode = when (ringerMode) {
            AudioManager.RINGER_MODE_SILENT -> RingerMode.SILENT
            AudioManager.RINGER_MODE_VIBRATE -> RingerMode.VIBRATE
            else -> RingerMode.NORMAL
        },
        inCall = mode != AudioManager.MODE_NORMAL,
    )
}
