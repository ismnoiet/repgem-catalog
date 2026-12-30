//
//  PixelGlowShape.kt
//  PixelGlow
//
//  Author: ismnoiet
//  Minimum supported: Android 7.0 (API 24)
//
package com.repgem.pixelglow

import androidx.compose.ui.graphics.Shape

/** The outline the glow is cut to. */
sealed interface PixelGlowShape {
    /** [corner] is a fraction of the shorter half side: 0 = square, 1 = capsule. */
    data class RoundedRect(val corner: Float) : PixelGlowShape

    /** A circle, or an ellipse in a non-square frame. */
    data object Circle : PixelGlowShape

    data object Capsule : PixelGlowShape

    data object Squircle : PixelGlowShape

    /** Any Compose [Shape]. It is clipped to the frame, so the soft edge does not spill. */
    data class Custom(val shape: Shape) : PixelGlowShape

    companion object {
        /** The default look: a softly rounded tile. */
        val Tile: PixelGlowShape = RoundedRect(0.235f)
    }
}

/** What the shader needs: kind, corner and the roundness of the rim lens. */
internal data class ShapeParameters(val kind: Float, val corner: Float, val exponent: Float)

internal fun PixelGlowShape.parameters(): ShapeParameters = when (this) {
    is PixelGlowShape.RoundedRect -> {
        val c = corner.coerceIn(0f, 1f)
        ShapeParameters(0f, c, if (c <= 0.3f) 6f else 6f - (c - 0.3f) / 0.7f * 3f)
    }
    PixelGlowShape.Circle -> ShapeParameters(1f, 0f, 2f)
    PixelGlowShape.Capsule -> ShapeParameters(0f, 1f, 3f)
    PixelGlowShape.Squircle -> ShapeParameters(0f, 0.55f, 4.5f)
    is PixelGlowShape.Custom -> ShapeParameters(2f, 0f, 4f)
}
