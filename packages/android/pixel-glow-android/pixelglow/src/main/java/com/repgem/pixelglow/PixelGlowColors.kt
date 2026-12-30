//
//  PixelGlowColors.kt
//  PixelGlow
//
//  Author: ismnoiet
//  Minimum supported: Android 7.0 (API 24)
//
package com.repgem.pixelglow

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * The colour of the glow on a dark surface and on a light surface.
 *
 *     PixelGlow(colors = PixelGlowColors(dark = Color.Cyan, light = Color(0xFF3F51B5)))
 *     PixelGlow(colors = PixelGlowColors.tint(Color.Magenta))   // one colour for both
 *
 * The glow follows the theme, so each colour is used in its own mode.
 *
 * @param dark The light of the glow on a dark surface. White gives the default look; any other colour tints the glow.
 * @param light The colour of the sheen on a light surface. The default is a light neutral grey; the blue, green and red edges and dots come from the light itself.
 */
data class PixelGlowColors(
    val dark: Color = Color.White,
    val light: Color = Color(0xFFB8B8BD),
) {
    companion object {
        /** The default look: a white glow on dark, a neutral sheen with blue, green and red edges and dots on light. */
        val Default = PixelGlowColors()

        /** One colour for both themes. */
        fun tint(color: Color) = PixelGlowColors(dark = color, light = color)
    }
}

/**
 * Tells the glow which theme it is drawn on. When this is null (the default) the glow follows
 * the system theme. A demo or an app with its own theme switch can provide a value.
 */
val LocalPixelGlowDarkTheme = compositionLocalOf<Boolean?> { null }

@Composable
internal fun resolvePixelGlowDarkTheme(explicit: Boolean?): Boolean =
    explicit ?: LocalPixelGlowDarkTheme.current ?: isSystemInDarkTheme()
