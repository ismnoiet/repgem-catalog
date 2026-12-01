package com.repgem.zoomslider

import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ZoomMathTest {

    private val bounds = 2000..16000
    private val step = 250

    // Values <-> progress

    @Test
    fun tickCountIsOnePerStep() {
        assertEquals(57, ZoomMath.tickCount(bounds, step))
        assertEquals(101, ZoomMath.tickCount(0..100, 1))
        assertEquals(1, ZoomMath.tickCount(5..5, 1))
    }

    @Test
    fun progressRunsFromZeroToOne() {
        assertEquals(0f, ZoomMath.progress(2000, bounds, step), 1e-6f)
        assertEquals(1f, ZoomMath.progress(16000, bounds, step), 1e-6f)
        assertEquals(0.5f, ZoomMath.progress(9000, bounds, step), 1e-6f)
        assertEquals(1f, ZoomMath.progress(99_999, bounds, step), 1e-6f)      // clamps
    }

    @Test
    fun valueAtProgressSnapsToTheNearestTick() {
        assertEquals(2000, ZoomMath.value(0f, bounds, step))
        assertEquals(16000, ZoomMath.value(1f, bounds, step))
        assertEquals(2000, ZoomMath.value(-3f, bounds, step))
        assertEquals(16000, ZoomMath.value(7f, bounds, step))
        // A hair past a tick still snaps to it.
        val p = ZoomMath.progress(8250, bounds, step)
        assertEquals(8250, ZoomMath.value(p + 0.004f, bounds, step))
    }

    @Test
    fun everyTickRoundTrips() {
        for (v in 2000..16000 step 250) {
            val p = ZoomMath.progress(v, bounds, step)
            assertEquals(v, ZoomMath.value(p, bounds, step))
        }
    }

    @Test
    fun snapRoundsAndClamps() {
        assertEquals(8_000, ZoomMath.snap(8_100, bounds, step))
        assertEquals(8_250, ZoomMath.snap(8_130, bounds, step))
        assertEquals(2_000, ZoomMath.snap(-50, bounds, step))
        assertEquals(16_000, ZoomMath.snap(99_999, bounds, step))
    }

    @Test
    fun majorTicksFallEveryNthStep() {
        val majors = (0 until ZoomMath.tickCount(bounds, step)).filter { ZoomMath.isMajor(it, 4) }
        assertEquals(0, majors.first())
        assertEquals(15, majors.size)                                // every 1,000 from 2,000 to 16,000
        assertTrue(majors.all { (2000 + it * 250) % 1000 == 0 })
        assertTrue(ZoomMath.isMajor(3, 0))                           // a bad `every` can't divide by zero
    }

    // Positions

    @Test
    fun fingerReachesBothEndsOfTheRuler() {
        val width = 300f
        assertEquals(1f, ZoomMath.fingerX(0f, width), 0f)
        assertEquals(width - 1f, ZoomMath.fingerX(1f, width), 0f)
        assertEquals(0f, ZoomMath.progress(1f, width), 1e-6f)
        assertEquals(1f, ZoomMath.progress(width - 1f, width), 1e-6f)
        // ...and dragging past the ends stays pinned to them.
        assertEquals(0f, ZoomMath.progress(-400f, width), 0f)
        assertEquals(1f, ZoomMath.progress(4_000f, width), 0f)
    }

    @Test
    fun positionAndProgressRoundTrip() {
        val width = 300f
        for (i in 0..10) {
            val p = i / 10f
            val x = ZoomMath.fingerX(p, width)
            assertEquals(p, ZoomMath.progress(x, width), 1e-5f)
        }
    }

    @Test
    fun idlePillStaysInsideTheRulerButTheBubbleMayOverhang() {
        val width = 300f
        val pillHalf = ZoomMetrics.PILL_WIDTH / 2f
        val bubbleHalf = ZoomMetrics.BUBBLE_WIDTH / 2f

        // Idle (z = 0): clamped so the pill never leaves the ruler.
        assertEquals(pillHalf, ZoomMath.thumbCenter(1f, width, 0f), 1e-4f)
        assertEquals(width - pillHalf, ZoomMath.thumbCenter(width - 1f, width, 0f), 1e-4f)
        assertEquals(width - pillHalf, ZoomMath.pillCenter(width - 1f, width), 1e-4f)

        // Pressed (z = 1): the bubble hangs BUBBLE_OVERHANG past each end.
        val left = ZoomMath.thumbCenter(1f, width, 1f)
        val right = ZoomMath.thumbCenter(width - 1f, width, 1f)
        assertEquals(-ZoomMetrics.BUBBLE_OVERHANG, left - bubbleHalf, 1e-4f)
        assertEquals(width + ZoomMetrics.BUBBLE_OVERHANG, right + bubbleHalf, 1e-4f)

        // In the middle the thumb is right under the finger.
        assertEquals(150f, ZoomMath.thumbCenter(150f, width, 1f), 1e-4f)
    }

    @Test
    fun grabbingThePillNeverJumpsTheValue() {
        val width = 300f
        // Pill parked at the right end: its centre is 27 dp in from the end, the finger x is the last tick.
        val fingerX = ZoomMath.fingerX(1f, width)
        val pill = ZoomMath.pillCenter(fingerX, width)

        for (start in listOf(pill - 25f, pill, pill + 25f)) {
            val offset = ZoomMath.grabOffset(start, fingerX, width)
            assertEquals(1f, ZoomMath.progress(start + offset, width), 1e-5f)
        }
        // A touch far from the pill is absolute: the thumb goes to the finger.
        assertEquals(0f, ZoomMath.grabOffset(40f, fingerX, width), 0f)
    }

    // Zoom lens

    @Test
    fun lensLeavesTicksOutsideItUntouched() {
        val r = ZoomMath.lens(250f, 100f, 58f, 0.75f)
        assertEquals(250f, r.x, 0f)
        assertTrue(r.s >= 1f)
        // ...and when the lens is closed (spread 0) nothing moves anywhere.
        var x = 90f
        while (x <= 110f) {
            assertEquals(x, ZoomMath.lens(x, 100f, 1f, 0f).x, 1e-4f)
            x += 2.5f
        }
    }

    @Test
    fun lensIsContinuousAtItsEdge() {
        val radius = 58f
        for (side in listOf(-1f, 1f)) {
            val x = 100f + side * (radius - 0.001f)
            assertEquals(x, ZoomMath.lens(x, 100f, radius, 0.75f).x, 0.01f)
        }
    }

    @Test
    fun lensSpreadsTicksAtTheCentreAndKeepsThemOrdered() {
        val spread = 0.75f
        val a = ZoomMath.lens(100f, 100f, 58f, spread).x
        val b = ZoomMath.lens(105f, 100f, 58f, spread).x
        assertEquals(100f, a, 1e-4f)
        assertTrue(b - a > 5f * 1.6f)                                 // ~1.75x at the finger

        var previous = Float.NEGATIVE_INFINITY
        var x = 20f
        while (x <= 180f) {
            val moved = ZoomMath.lens(x, 100f, 58f, spread).x
            assertTrue("ticks must never cross (x=$x)", moved > previous)
            previous = moved
            x += 1f
        }
    }

    @Test
    fun lensIsSymmetric() {
        val l = ZoomMath.lens(70f, 100f, 58f, 0.75f).x
        val r = ZoomMath.lens(130f, 100f, 58f, 0.75f).x
        assertEquals(r - 100f, 100f - l, 1e-4f)
    }

    @Test
    fun lensWeightAndFringe() {
        assertEquals(1f, ZoomMath.lensWeight(0f, 1f), 1e-6f)
        assertEquals(0f, ZoomMath.lensWeight(1f, 1f), 0f)
        assertEquals(0f, ZoomMath.lensWeight(0f, 0f), 0f)               // idle: no zoom at all
        assertTrue(ZoomMath.lensWeight(0.3f, 1f) > ZoomMath.lensWeight(0.8f, 1f))

        assertEquals(1f, ZoomMath.fringe(1f, 1f), 1e-6f)
        assertEquals(0f, ZoomMath.fringe(0.5f, 1f), 0f)
        assertEquals(0f, ZoomMath.fringe(1f, 0f), 0f)
    }

    // Springs

    @Test
    fun stiffnessGrowsAsResponseShrinks() {
        assertTrue(ZoomMath.stiffness(0.14) > ZoomMath.stiffness(0.34))
        assertEquals((4 * Math.PI * Math.PI).toFloat(), ZoomMath.stiffness(1.0), 1e-3f)
    }

    @Test
    fun timingDefaults() {
        assertEquals(ZoomTiming(open = 0.34, close = 0.32, follow = 0.14), ZoomTiming.default)
    }

    // Labels

    @Test
    fun compactLabel() {
        assertEquals("8k", ZoomLabels.compact(8000))
        assertEquals("8.25k", ZoomLabels.compact(8250))
        assertEquals("13.5k", ZoomLabels.compact(13500))
        assertEquals("3.75k", ZoomLabels.compact(3750))
        assertEquals("16k", ZoomLabels.compact(16000))
        assertEquals("1.005k", ZoomLabels.compact(1005))
        assertEquals("-2.5k", ZoomLabels.compact(-2500))
        assertEquals("750", ZoomLabels.compact(750))
        assertEquals("0", ZoomLabels.compact(0))
    }

    @Test
    fun groupedLabel() {
        assertEquals("8,250", ZoomLabels.grouped(8250))
        assertEquals("16,000", ZoomLabels.grouped(16000))
        assertEquals("250", ZoomLabels.grouped(250))
        assertEquals("1,234,567", ZoomLabels.grouped(1_234_567))
        assertEquals("-1,500", ZoomLabels.grouped(-1500))
        assertEquals("0", ZoomLabels.grouped(0))
    }

    // Style

    @Test
    fun presetStylesDiffer() {
        assertNotEquals(ZoomSliderStyle.ink, ZoomSliderStyle.paper)
        assertNotEquals(ZoomSliderStyle.accent(Color.Blue), ZoomSliderStyle.accent(Color.Green))
        assertEquals(ZoomSliderStyle.accent(Color.Blue), ZoomSliderStyle.accent(Color.Blue))
        assertFalse(ZoomSliderStyle.ink == ZoomSliderStyle.accent(Color.Black))
    }
}
