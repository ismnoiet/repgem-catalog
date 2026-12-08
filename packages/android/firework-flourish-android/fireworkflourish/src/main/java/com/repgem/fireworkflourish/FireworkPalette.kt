//
//  FireworkPalette.kt
//  FireworkFlourish
//
//  Author: ismnoiet
//  Minimum supported: Android 7.0 (API 24)
//
package com.repgem.fireworkflourish

import androidx.compose.ui.graphics.Color

/** Two colors a burst mixes between, e.g. `Color.Cyan to Color.Green`. */
typealias FireworkColors = Pair<Color, Color>

/**
 * Ready-made color sets. Every entry is a list of color pairs; a burst picks one pair and mixes
 * its particles between the two colors.
 */
object FireworkPalette {
    /** Cyan/green, magenta/violet, blue/purple, orange/yellow, green/lime, white/ice (default). */
    val rainbow: List<FireworkColors> = listOf(
        Color(0.25f, 0.95f, 0.85f) to Color(0.30f, 0.90f, 0.45f),
        Color(1.00f, 0.30f, 0.80f) to Color(0.85f, 0.35f, 0.95f),
        Color(0.35f, 0.55f, 1.00f) to Color(0.55f, 0.40f, 1.00f),
        Color(1.00f, 0.60f, 0.25f) to Color(1.00f, 0.85f, 0.30f),
        Color(0.45f, 1.00f, 0.40f) to Color(0.85f, 1.00f, 0.45f),
        Color(0.95f, 0.95f, 1.00f) to Color(0.55f, 0.65f, 1.00f),
    )
    val gold: List<FireworkColors> = listOf(
        Color(1.00f, 0.85f, 0.40f) to Color(1.00f, 0.65f, 0.20f),
        Color(1.00f, 0.95f, 0.70f) to Color(1.00f, 0.78f, 0.30f),
    )
    val success: List<FireworkColors> = listOf(
        Color(0.35f, 1.00f, 0.65f) to Color(0.30f, 0.85f, 0.95f),
        Color(0.70f, 1.00f, 0.50f) to Color(0.95f, 1.00f, 0.70f),
    )
    val pink: List<FireworkColors> = listOf(
        Color(1.00f, 0.35f, 0.55f) to Color(1.00f, 0.60f, 0.75f),
        Color(1.00f, 0.45f, 0.45f) to Color(0.95f, 0.30f, 0.65f),
    )
    val neon: List<FireworkColors> = listOf(
        Color(0.10f, 1.00f, 0.80f) to Color(0.95f, 0.20f, 1.00f),
        Color(0.70f, 1.00f, 0.10f) to Color(0.10f, 0.80f, 1.00f),
    )
    val ice: List<FireworkColors> = listOf(
        Color(0.75f, 0.90f, 1.00f) to Color.White,
        Color(0.55f, 0.75f, 1.00f) to Color(0.85f, 0.95f, 1.00f),
    )
    val fire: List<FireworkColors> = listOf(
        Color(1.00f, 0.45f, 0.10f) to Color(1.00f, 0.80f, 0.25f),
        Color(1.00f, 0.25f, 0.15f) to Color(1.00f, 0.60f, 0.20f),
    )
    val pastel: List<FireworkColors> = listOf(
        Color(1.00f, 0.75f, 0.85f) to Color(0.75f, 0.85f, 1.00f),
        Color(0.80f, 1.00f, 0.85f) to Color(1.00f, 0.95f, 0.75f),
    )
    val mono: List<FireworkColors> = listOf(Color.White to Color(0.8f, 0.8f, 0.8f))

    /** Every palette with its name, handy for pickers. */
    val all: List<Pair<String, List<FireworkColors>>> = listOf(
        "Rainbow" to rainbow, "Gold" to gold, "Success" to success, "Pink" to pink,
        "Neon" to neon, "Ice" to ice, "Fire" to fire, "Pastel" to pastel, "Mono" to mono,
    )
}
