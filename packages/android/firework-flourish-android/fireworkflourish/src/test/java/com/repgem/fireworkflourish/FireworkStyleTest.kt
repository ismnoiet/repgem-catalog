package com.repgem.fireworkflourish

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FireworkStyleTest {

    @Test
    fun defaultsMatchTheCardPreset() {
        assertEquals(FireworkStyle(), FireworkStyle.card)
        assertEquals(0.30, FireworkStyle.card.interval, 1e-9)
        assertEquals(64, FireworkStyle.card.particles)
    }

    @Test
    fun totalLifeCoversRocketAndFade() {
        val s = FireworkStyle(rocketTime = 0.5, burstLife = 2.0)
        assertEquals(2.7, s.totalLife, 1e-9)
    }

    @Test
    fun everyPresetHasAUniqueNameAndUsableValues() {
        val names = FireworkStyle.all.map { it.first }
        assertEquals(13, names.size)
        assertEquals(names.size, names.toSet().size)
        for ((name, style) in FireworkStyle.all) {
            assertTrue("$name needs a positive interval", style.interval > 0.0)
            assertTrue("$name needs particles", style.particles > 0)
            assertTrue("$name needs palettes", style.palettes.isNotEmpty())
            assertTrue("$name yRange is a fraction", style.yRange.start >= 0.0 && style.yRange.endInclusive <= 1.0)
            assertTrue("$name xRange is a fraction", style.xRange.start >= 0.0 && style.xRange.endInclusive <= 1.0)
        }
    }

    @Test
    fun everyPaletteHasColors() {
        assertEquals(9, FireworkPalette.all.size)
        for ((name, colors) in FireworkPalette.all) {
            assertTrue("$name is empty", colors.isNotEmpty())
        }
    }

    @Test
    fun hashIsDeterministicAndInRange() {
        for (i in 0 until 500) {
            val a = hash01(i, 7)
            assertEquals(a, hash01(i, 7), 0.0)
            assertTrue(a >= 0.0 && a < 1.0)
        }
        // different inputs should not all collapse to one value
        assertTrue((0 until 50).map { hash01(it, 3) }.toSet().size > 40)
    }

    /** Golden values, also asserted in the iOS package's tests, so both platforms draw the same fireworks. */
    @Test
    fun hashMatchesGoldenValues() {
        val golden = listOf(
            Triple(0, 0, 0.607535),
            Triple(1, 1, 0.015792),
            Triple(7, 3, 0.033577),
            Triple(42, 100, 0.50922),
            Triple(123456, 600, 0.93989),
            Triple(99_999_000, 2, 0.99009),
        )
        for ((seed, k, expected) in golden) {
            assertEquals("hash01($seed, $k)", expected, hash01(seed, k), 1e-9)
        }
    }

    @Test
    fun presetNamesMatchTheIosPackage() {
        assertEquals(
            listOf(
                "card", "subtle", "milestone", "grand", "tap", "romance", "neonPop",
                "embers", "sparkle", "pastelBloom", "newYear", "like", "frost",
            ),
            FireworkStyle.all.map { it.first },
        )
    }

    @Test
    fun embersRiseAndHaveNoRockets() {
        assertTrue(FireworkStyle.embers.gravity.value < 0f)
        assertTrue(!FireworkStyle.embers.showRockets)
    }

    @Test
    fun newYearMixesRainbowAndGold() {
        assertEquals(
            FireworkPalette.rainbow.size + FireworkPalette.gold.size,
            FireworkStyle.newYear.palettes.size,
        )
    }

    @Test
    fun burstOriginIsDeterministicAndInsideTheStyleRanges() {
        val s = FireworkStyle.card
        for (id in 0 until 200) {
            val a = burstOrigin(s, id, 300f, 200f)
            val b = burstOrigin(s, id, 300f, 200f)
            assertEquals(a.cx, b.cx, 0f)
            assertEquals(a.cy, b.cy, 0f)
            assertTrue(a.cx >= 300f * s.xRange.start.toFloat() - 0.001f && a.cx <= 300f * s.xRange.endInclusive.toFloat() + 0.001f)
            assertTrue(a.cy >= 200f * s.yRange.start.toFloat() - 0.001f && a.cy <= 200f * s.yRange.endInclusive.toFloat() + 0.001f)
            assertTrue(a.scale in 0.7f..1.3f)
        }
    }

    @Test
    fun reduceMotionCasesAreDistinct() {
        assertTrue(FireworkReduceMotion.Fade != FireworkReduceMotion.None)
    }
}
