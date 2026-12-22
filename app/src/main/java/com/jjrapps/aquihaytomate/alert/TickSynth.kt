package com.jjrapps.aquihaytomate.alert

import com.jjrapps.aquihaytomate.domain.model.TickSound
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

/**
 * Builds the ticking sounds as PCM, with no Android and no audio files.
 *
 * A tick is a few damped resonances plus a very short burst of noise for the strike. Each loop holds two
 * beats, one per second, so a clock can go tick-**tock**, and lasts exactly [LOOP_SECONDS]: the rhythm
 * then depends on the audio hardware and not on a coroutine waking up on time.
 */
object TickSynth {

    const val SAMPLE_RATE = 48_000
    const val LOOP_SECONDS = 2
    private const val LOOP_MS = LOOP_SECONDS * 1_000L

    /** Every beat is over by then, faded to zero so the cut is not heard. */
    private const val BEAT_SECONDS = 0.2
    private const val FADE_SECONDS = 0.05
    private const val ATTACK_SECONDS = 0.0004

    private class Partial(val hz: Double, val gain: Double, val decaySeconds: Double)

    private class Beat(
        val peak: Double,
        val partials: List<Partial>,
        val noiseGain: Double,
        val noiseDecaySeconds: Double,
    )

    /** How many times the loop has to play to cover [durationMs]. */
    fun playsFor(durationMs: Long): Int =
        ((durationMs.coerceAtLeast(0L) + LOOP_MS - 1) / LOOP_MS).toInt()

    /** Mono 16-bit samples of the two beats, ready to be looped without a gap. */
    fun loop(sound: TickSound): ShortArray {
        val samples = ShortArray(SAMPLE_RATE * LOOP_SECONDS)
        beatsOf(sound).forEachIndexed { second, beat ->
            render(beat).copyInto(samples, destinationOffset = second * SAMPLE_RATE)
        }
        return samples
    }

    private fun beatsOf(sound: TickSound): List<Beat> = when (sound) {
        TickSound.CLOCK -> listOf(
            Beat(
                peak = 0.50,
                partials = listOf(
                    Partial(2_350.0, 1.0, 0.012),
                    Partial(3_900.0, 0.6, 0.007),
                    Partial(900.0, 0.5, 0.020),
                ),
                noiseGain = 0.8,
                noiseDecaySeconds = 0.002,
            ),
            Beat(
                peak = 0.45,
                partials = listOf(
                    Partial(1_750.0, 1.0, 0.014),
                    Partial(2_900.0, 0.5, 0.008),
                    Partial(700.0, 0.6, 0.024),
                ),
                noiseGain = 0.7,
                noiseDecaySeconds = 0.002,
            ),
        )

        TickSound.WATCH -> List(LOOP_SECONDS) {
            Beat(
                peak = 0.30,
                partials = listOf(
                    Partial(5_200.0, 1.0, 0.005),
                    Partial(7_400.0, 0.5, 0.003),
                    Partial(3_300.0, 0.4, 0.006),
                ),
                noiseGain = 0.5,
                noiseDecaySeconds = 0.001,
            )
        }

        TickSound.METRONOME -> List(LOOP_SECONDS) {
            Beat(
                peak = 0.50,
                partials = listOf(
                    Partial(1_050.0, 1.0, 0.022),
                    Partial(2_700.0, 0.35, 0.008),
                ),
                noiseGain = 0.25,
                noiseDecaySeconds = 0.0015,
            )
        }

        TickSound.SOFT -> List(LOOP_SECONDS) {
            Beat(
                // Its beat rings the longest, so at the peak of the others it would sound the loudest.
                peak = 0.11,
                partials = listOf(
                    Partial(420.0, 1.0, 0.025),
                    Partial(840.0, 0.3, 0.012),
                ),
                noiseGain = 0.0,
                noiseDecaySeconds = 0.001,
            )
        }
    }

    private fun render(beat: Beat): ShortArray {
        // Seeded, so a sound is the same every time it is built.
        val random = Random(1)
        val raw = DoubleArray((BEAT_SECONDS * SAMPLE_RATE).toInt()) { index ->
            val t = index.toDouble() / SAMPLE_RATE
            val tone = beat.partials.sumOf { partial ->
                partial.gain * exp(-t / partial.decaySeconds) * sin(2 * PI * partial.hz * t)
            }
            val noise = beat.noiseGain * exp(-t / beat.noiseDecaySeconds) * random.nextDouble(-1.0, 1.0)
            val attack = min(1.0, t / ATTACK_SECONDS)
            val fade = min(1.0, (BEAT_SECONDS - t) / FADE_SECONDS)
            (tone + noise) * attack * fade
        }
        val scale = beat.peak * Short.MAX_VALUE / raw.maxOf { kotlin.math.abs(it) }
        return ShortArray(raw.size) { (raw[it] * scale).toInt().toShort() }
    }
}
