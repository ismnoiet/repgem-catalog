//
//  ZoomMath.kt
//  ZoomSlider
//
//  Author: ismnoiet
//  Minimum supported: Android 7.0 (API 24)
//
//  Pure geometry and value math, kept free of Compose state so it can be unit-tested.
//  All lengths are in dp, so the slider looks the same on every density.
//
package com.repgem.zoomslider

import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/** Sizes measured from the reference interaction (dp). Same numbers as the iOS package. */
internal object ZoomMetrics {
    const val HEIGHT = 100f
    const val RULER_Y = 64f                 // vertical centre of the ticks

    const val PILL_WIDTH = 54f
    const val PILL_HEIGHT = 27f
    const val PILL_RADIUS = 9f

    const val BUBBLE_WIDTH = 120f
    const val BUBBLE_HEIGHT = 62f
    const val BUBBLE_RADIUS = 22f
    const val BUBBLE_LIFT = 16f             // the bubble's centre rises this far above the ticks
    const val LABEL_LIFT = 13f              // the big number sits in the upper part of the bubble
    const val BUBBLE_OVERHANG = 20f         // the bubble may hang past either end of the ruler

    const val LENS_RADIUS = 58f             // ticks inside this distance of the finger are magnified
    const val LENS_SPREAD = 0.75f           // ticks move apart by 1 + this at the finger
    const val LENS_HEIGHT_GAIN = 0.5f
    const val LENS_WIDTH_GAIN = 0.35f

    const val TICK_MINOR = 8f
    const val TICK_MAJOR = 13f
    const val TICK_MINOR_WIDTH = 1.2f
    const val TICK_MAJOR_WIDTH = 1.6f

    const val FRINGE_BAND = 0.18f           // how close to the lens edge the colour fringe shows
    const val FRINGE_OFFSET = 1.6f

    const val GRAB_SLOP = 34f               // a touch this close to the pill grabs it
    const val SHADOW_BLUR = 16f
    const val SHADOW_DY = 6f
}

/** Where a tick lands after the zoom lens, and how far from the lens centre it started. */
internal data class ZoomLens(val x: Float, val s: Float)

internal object ZoomMath {

    // Values <-> progress

    /**
     * Number of ticks: one per [step] from the lower to the upper bound.
     * (Bounds that aren't a multiple of [step] apart never reach the last partial step.)
     */
    fun tickCount(bounds: IntRange, step: Int): Int = (bounds.last - bounds.first) / max(step, 1) + 1

    /** 0 at the first tick, 1 at the last. */
    fun progress(value: Int, bounds: IntRange, step: Int): Float {
        val n = tickCount(bounds, step)
        if (n <= 1) return 0f
        val index = (value - bounds.first).toDouble() / max(step, 1)
        return clamp01((index / (n - 1)).toFloat())
    }

    /** The value on the tick nearest to [progress]. */
    fun value(progress: Float, bounds: IntRange, step: Int): Int {
        val n = tickCount(bounds, step)
        if (n <= 1) return bounds.first
        val index = (clamp01(progress) * (n - 1)).roundToInt()
        return bounds.first + index * max(step, 1)
    }

    /** Rounds any value to the nearest tick and clamps it to the bounds. */
    fun snap(value: Int, bounds: IntRange, step: Int): Int {
        val n = tickCount(bounds, step)
        val s = max(step, 1)
        val index = ((value - bounds.first).toDouble() / s).roundToInt()
        return bounds.first + min(max(index, 0), n - 1) * s
    }

    fun isMajor(index: Int, every: Int): Boolean = index % max(every, 1) == 0

    // Positions

    /**
     * x of the finger (and of the zoom lens) for a progress on a track [width] wide: the first
     * tick sits at 1 and the last at `width - 1`, so the finger reaches both ends.
     */
    fun fingerX(progress: Float, width: Float): Float = 1f + clamp01(progress) * max(width - 2f, 0f)

    /** The progress under an x position, clamped to the track. */
    fun progress(x: Float, width: Float): Float = clamp01((x - 1f) / max(width - 2f, 1f))

    /** Centre of the idle pill: it follows the finger but stays inside the ruler. */
    fun pillCenter(fingerX: Float, width: Float): Float {
        val half = ZoomMetrics.PILL_WIDTH / 2f
        return min(max(fingerX, half), width - half)
    }

    /**
     * Centre of the pill / bubble for the current [z] (0 = pill, 1 = bubble). The bubble is
     * wider and may overhang the ends of the ruler a little.
     */
    fun thumbCenter(fingerX: Float, width: Float, z: Float): Float {
        val zc = max(z, 0f)
        val thumbW = lerp(ZoomMetrics.PILL_WIDTH, ZoomMetrics.BUBBLE_WIDTH, z)
        val half = thumbW / 2f
        val overhang = ZoomMetrics.BUBBLE_OVERHANG * zc
        return min(max(fingerX, half - overhang), width - half + overhang)
    }

    /**
     * Offset kept between your finger and the thumb when a drag starts, so grabbing the pill
     * anywhere (even at its edge when it sits at an end) doesn't move the value.
     */
    fun grabOffset(startX: Float, fingerX: Float, width: Float): Float {
        val pill = pillCenter(fingerX, width)
        return if (abs(startX - pill) < ZoomMetrics.GRAB_SLOP) fingerX - startX else 0f
    }

    // Zoom lens

    /**
     * Fisheye: ticks within [radius] of [center] spread apart by `1 + spread` at the centre and
     * ease back to 1 at the edge, so ticks outside the lens never move. `s` is the distance from
     * the centre in lens radii (>= 1 means outside the lens).
     */
    fun lens(x: Float, center: Float, radius: Float, spread: Float): ZoomLens {
        val u = x - center
        val r = max(radius, 1f)
        val s = abs(u) / r
        if (s >= 1f) return ZoomLens(x, s)
        val m = 1f + spread
        val g = m * s - 2f * (m - 1f) * s * s + (m - 1f) * s * s * s
        return ZoomLens(center + (if (u < 0f) -1f else 1f) * r * g, s)
    }

    /** 1 in the middle of the lens, 0 at and beyond its edge. Scaled by [z]. */
    fun lensWeight(s: Float, z: Float): Float {
        if (s >= 1f) return 0f
        val s2 = s * s
        return max(z, 0f) * (1f - s2 * s2)
    }

    /** 1 right at the lens edge, fading to 0 within `FRINGE_BAND` either side. Scaled by [z]. */
    fun fringe(s: Float, z: Float): Float =
        max(z, 0f) * max(0f, 1f - abs(s - 1f) / ZoomMetrics.FRINGE_BAND)

    // Springs

    /** Stiffness of a spring that takes about [response] seconds to catch up. */
    fun stiffness(response: Double): Float {
        val w = 2.0 * Math.PI / max(response, 0.05)
        return (w * w).toFloat()
    }

    fun lerp(a: Float, b: Float, t: Float): Float = a + (b - a) * t
    fun clamp01(v: Float): Float = min(max(v, 0f), 1f)
}

/** Ready-made labels. Pass your own `(Int) -> String` to `ZoomSlider` for anything else. */
object ZoomLabels {

    /** "8k", "8.25k", "13.5k"; values under 1,000 are shown as they are. */
    fun compact(value: Int): String {
        if (abs(value) < 1000) return value.toString()
        val sign = if (value < 0) "-" else ""
        val whole = abs(value) / 1000
        val rem = abs(value) % 1000
        if (rem == 0) return "$sign${whole}k"
        val fraction = rem.toString().padStart(3, '0').trimEnd('0')
        return "$sign$whole.${fraction}k"
    }

    /** "8,250", "16,000", "-1,500" */
    fun grouped(value: Int): String {
        val digits = abs(value).toString()
        val out = StringBuilder()
        digits.reversed().forEachIndexed { i, ch ->
            if (i > 0 && i % 3 == 0) out.append(',')
            out.append(ch)
        }
        return (if (value < 0) "-" else "") + out.reverse().toString()
    }
}
