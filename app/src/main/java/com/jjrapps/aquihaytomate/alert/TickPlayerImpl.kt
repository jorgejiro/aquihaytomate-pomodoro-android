package com.jjrapps.aquihaytomate.alert

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import com.jjrapps.aquihaytomate.domain.model.TickSound
import com.jjrapps.aquihaytomate.domain.repository.TickPlayer
import javax.inject.Inject
import timber.log.Timber

/**
 * Loops a tick from a static [AudioTrack]. See docs/decisions/020-*.
 *
 * - **The mixer does the looping**, so the beat is exact and nothing in this process wakes up per second.
 * - **The loop is counted, never infinite**: it covers the time left in the slot and ends by itself.
 * - **`USAGE_MEDIA`, and no audio focus.** It follows the media volume and the headphones, and mixes with
 *   the user's music instead of pausing it.
 */
class TickPlayerImpl @Inject constructor() : TickPlayer {

    private var track: AudioTrack? = null

    @Synchronized
    override fun play(sound: TickSound, durationMs: Long) {
        stop()
        val plays = TickSynth.playsFor(durationMs)
        if (plays == 0) return

        try {
            val samples = TickSynth.loop(sound)
            val next = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build(),
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(TickSynth.SAMPLE_RATE)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build(),
                )
                .setTransferMode(AudioTrack.MODE_STATIC)
                .setBufferSizeInBytes(samples.size * Short.SIZE_BYTES)
                .build()
            track = next

            check(next.write(samples, 0, samples.size) == samples.size) { "Short write" }
            if (plays > 1) {
                check(next.setLoopPoints(0, samples.size, plays - 1) == AudioTrack.SUCCESS) { "No loop" }
            }
            next.play()
        } catch (e: Exception) {
            // A tick that cannot play must never take the timer down with it.
            Timber.e(e, "Could not play the tick %s", sound.id)
            stop()
        }
    }

    @Synchronized
    override fun stop() {
        track?.let { current ->
            runCatching { current.pause() }
            current.release()
        }
        track = null
    }
}
