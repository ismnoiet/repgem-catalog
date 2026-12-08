//
//  FireworkLightBackground.kt
//  FireworkFlourish
//
//  Author: ismnoiet
//  Minimum supported: Android 7.0 (API 24)
//
package com.repgem.fireworkflourish

import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb

/**
 * True when fireworks are drawn over a light surface. Same idea as the iOS `.fireworkLightBackground()`.
 *
 * The default look adds light (additive blending), which disappears on a light surface. With this on,
 * bursts are drawn with normal blending in deeper, more saturated colors, with no white glow.
 *
 *     CompositionLocalProvider(LocalFireworkLightBackground provides true) {
 *         Box { Card(); FireworkFlourish(FireworkStyle.card) }
 *     }
 */
val LocalFireworkLightBackground = compositionLocalOf { false }

/** A deeper version of [color] that stays visible on a light surface. Greys become a mid grey. */
internal fun lightSurfaceTone(color: Color): Color {
    val hsv = FloatArray(3)
    android.graphics.Color.colorToHSV(color.toArgb(), hsv)
    if (hsv[1] < 0.08f) return Color(0.3f, 0.3f, 0.3f, color.alpha)
    val s = (maxOf(hsv[1], 0.6f) * 1.15f).coerceAtMost(1f)
    val v = hsv[2].coerceIn(0.55f, 0.85f)
    return Color(android.graphics.Color.HSVToColor(floatArrayOf(hsv[0], s, v))).copy(alpha = color.alpha)
}
