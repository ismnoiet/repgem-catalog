//
//  ZoomSliderConfiguration.kt
//  ZoomSlider
//
//  Author: ismnoiet
//  Minimum supported: Android 7.0 (API 24)
//
package com.repgem.zoomslider

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/**
 * Colors of the slider. Use a preset or build your own.
 *
 *     ZoomSlider(..., style = ZoomSliderStyle.ink)             // dark pill, white bubble, for light surfaces (default)
 *     ZoomSlider(..., style = ZoomSliderStyle.paper)           // light pill, dark bubble, for dark surfaces
 *     ZoomSlider(..., style = ZoomSliderStyle.accent(Color.Green))
 *
 * Same names as the iOS `ZoomSliderStyle`.
 *
 * @param pill fill of the idle pill
 * @param pillLabel text color inside the idle pill
 * @param bubble fill of the bubble that opens while you press
 * @param bubbleLabel the big number inside the bubble
 * @param bubbleSecondary the unit next to the big number ("steps")
 * @param bubbleBorder hairline around the bubble
 * @param tickOn ticks up to the current value
 * @param tickOff ticks after the current value
 * @param tickOffZoomed ticks after the current value, while they are under the zoom lens
 * @param shadow drop shadow under the bubble
 */
@Immutable
data class ZoomSliderStyle(
    val pill: Color,
    val pillLabel: Color,
    val bubble: Color,
    val bubbleLabel: Color,
    val bubbleSecondary: Color,
    val bubbleBorder: Color = Color.Black.copy(alpha = 0.06f),
    val tickOn: Color,
    val tickOff: Color,
    val tickOffZoomed: Color,
    val shadow: Color = Color.Black.copy(alpha = 0.14f),
) {
    companion object {
        /** Near-black pill and ticks with a white bubble, for light surfaces. */
        val ink = ZoomSliderStyle(
            pill = Color(0.09f, 0.09f, 0.09f),
            pillLabel = Color.White,
            bubble = Color.White,
            bubbleLabel = Color(0.08f, 0.08f, 0.08f),
            bubbleSecondary = Color(0.45f, 0.45f, 0.45f),
            tickOn = Color.Black.copy(alpha = 0.85f),
            tickOff = Color.Black.copy(alpha = 0.17f),
            tickOffZoomed = Color.Black.copy(alpha = 0.30f),
        )

        /** Near-white pill and ticks with a graphite bubble, for dark surfaces. */
        val paper = ZoomSliderStyle(
            pill = Color(0.96f, 0.96f, 0.96f),
            pillLabel = Color(0.10f, 0.10f, 0.10f),
            bubble = Color(0.17f, 0.17f, 0.17f),
            bubbleLabel = Color(0.97f, 0.97f, 0.97f),
            bubbleSecondary = Color.White.copy(alpha = 0.55f),
            bubbleBorder = Color.White.copy(alpha = 0.10f),
            tickOn = Color.White.copy(alpha = 0.90f),
            tickOff = Color.White.copy(alpha = 0.20f),
            tickOffZoomed = Color.White.copy(alpha = 0.34f),
            shadow = Color.Black.copy(alpha = 0.50f),
        )

        /** A colored pill with white text; the ticks and the bubble number follow the color. */
        fun accent(color: Color) = ZoomSliderStyle(
            pill = color,
            pillLabel = Color.White,
            bubble = Color.White,
            bubbleLabel = color,
            bubbleSecondary = Color(0.45f, 0.45f, 0.45f),
            bubbleBorder = color.copy(alpha = 0.14f),
            tickOn = color,
            tickOff = color.copy(alpha = 0.22f),
            tickOffZoomed = color.copy(alpha = 0.38f),
            shadow = color.copy(alpha = 0.30f),
        )
    }
}

/**
 * How the slider moves. Every value is a spring *response* in seconds: roughly how long the
 * element takes to catch up. Smaller is snappier.
 *
 * @param open the pill opening into the bubble when you press
 * @param close the bubble collapsing back into the pill when you let go
 * @param follow the thumb and the zoom lens chasing your finger while you drag
 */
@Immutable
data class ZoomTiming(
    val open: Double = 0.34,
    val close: Double = 0.32,
    val follow: Double = 0.14,
) {
    companion object {
        val default = ZoomTiming()
    }
}

/** Spring damping used for the three motions. Under 1 so the bubble pops open with a little overshoot. */
internal object ZoomDamping {
    const val OPEN = 0.72f
    const val CLOSE = 0.82f
    const val FOLLOW = 0.85f
}
