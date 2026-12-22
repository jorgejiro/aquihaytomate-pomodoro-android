package com.jjrapps.aquihaytomate.alert

import com.jjrapps.aquihaytomate.domain.model.TickSound
import kotlin.math.abs
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TickSynthTest {

    private val rate = TickSynth.SAMPLE_RATE

    private fun peak(samples: ShortArray, from: Int, to: Int): Int =
        (from until to).maxOf { abs(samples[it].toInt()) }

    @Test
    fun `every loop lasts exactly two seconds, or the tick would drift off the clock`() {
        TickSound.entries.forEach { assertEquals(it.id, 2 * rate, TickSynth.loop(it).size) }
    }

    @Test
    fun `there is one beat per second and silence between them`() {
        TickSound.entries.forEach { sound ->
            val loop = TickSynth.loop(sound)
            repeat(2) { second ->
                val start = second * rate
                assertTrue(sound.id, peak(loop, start, start + rate / 50) > 3_000)
                assertEquals(sound.id, 0, peak(loop, start + rate / 4, start + rate))
            }
        }
    }

    @Test
    fun `no sound clips or starts on a step, which would be heard as a click`() {
        TickSound.entries.forEach { sound ->
            val loop = TickSynth.loop(sound)
            assertTrue(sound.id, peak(loop, 0, loop.size) < Short.MAX_VALUE)
            assertEquals(sound.id, 0, loop.first().toInt())
        }
    }

    @Test
    fun `the soft sound peaks lower than all the others`() {
        val peaks = TickSound.entries.associateWith { sound -> TickSynth.loop(sound).let { peak(it, 0, it.size) } }
        val soft = peaks.getValue(TickSound.SOFT)
        (peaks - TickSound.SOFT).forEach { (sound, other) -> assertTrue(sound.id, soft < other) }
    }

    @Test
    fun `the sounds differ from each other`() {
        val loops = TickSound.entries.map { TickSynth.loop(it) }
        for (a in loops.indices) for (b in 0 until a) assertFalse(loops[a].contentEquals(loops[b]))
    }

    @Test
    fun `the number of plays covers the time left and no more than one extra loop`() {
        assertEquals(1, TickSynth.playsFor(1L))
        assertEquals(1, TickSynth.playsFor(2_000L))
        assertEquals(2, TickSynth.playsFor(2_001L))
        assertEquals(750, TickSynth.playsFor(25 * 60_000L))
        assertEquals(0, TickSynth.playsFor(0L))
    }
}
