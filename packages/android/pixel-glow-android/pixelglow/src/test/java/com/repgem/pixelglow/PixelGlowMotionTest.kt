//
//  PixelGlowMotionTest.kt
//  PixelGlow
//
//  Author: ismnoiet
//  Minimum supported: Android 7.0 (API 24)
//
package com.repgem.pixelglow

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PixelGlowMotionTest {
    @Test
    fun sweepsHaveThreeTracksOfTwelveValues() {
        assertEquals(36, PixelGlowMotion.sweeps(0f).size)
    }

    @Test
    fun amplitudeStaysInUnitRange() {
        for (step in 0 until 200) {
            val values = PixelGlowMotion.sweeps(step * PixelGlowMotion.period / 200f)
            for (track in 0 until 3) {
                val amplitude = values[track * 12 + 11]
                assertTrue("amplitude $amplitude", amplitude in 0f..1f)
            }
        }
    }

    @Test
    fun motionLoopsSeamlessly() {
        var time = 0f
        while (time < PixelGlowMotion.period) {
            val a = PixelGlowMotion.sweeps(time)
            val b = PixelGlowMotion.sweeps(time + PixelGlowMotion.period)
            for (i in a.indices) assertEquals(a[i], b[i], 0.001f)
            time += 0.37f
        }
    }

    @Test
    fun atLeastOneSweepIsVisibleAtSomeMoment() {
        var peak = 0f
        for (step in 0 until 100) {
            val v = PixelGlowMotion.sweeps(step * PixelGlowMotion.period / 100f)
            peak = maxOf(peak, v[11], v[23], v[35])
        }
        assertTrue(peak > 0.5f)
    }
}
