//
//  PixelGlowPlaybackTest.kt
//  PixelGlow
//
//  Author: ismnoiet
//  Minimum supported: Android 7.0 (API 24)
//
package com.repgem.pixelglow

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PixelGlowPlaybackTest {
    @Test
    fun automaticHoldsStillWhenAnimationsAreOffOrBatterySaverIsOn() {
        assertFalse(PixelGlowPlayback.Automatic.isStill(reduceMotion = false, powerSave = false))
        assertTrue(PixelGlowPlayback.Automatic.isStill(reduceMotion = true, powerSave = false))
        assertTrue(PixelGlowPlayback.Automatic.isStill(reduceMotion = false, powerSave = true))
    }

    @Test
    fun alwaysAndStillIgnoreTheSystem() {
        assertFalse(PixelGlowPlayback.Always.isStill(reduceMotion = true, powerSave = true))
        assertTrue(PixelGlowPlayback.Still.isStill(reduceMotion = false, powerSave = false))
    }

    @Test
    fun stillTimeIsInsideTheLoop() {
        assertTrue(PixelGlowMotion.STILL_TIME > 0f && PixelGlowMotion.STILL_TIME < PixelGlowMotion.period)
    }
}
