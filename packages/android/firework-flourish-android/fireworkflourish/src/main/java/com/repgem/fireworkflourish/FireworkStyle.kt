//
//  FireworkStyle.kt
//  FireworkFlourish
//
//  Author: ismnoiet
//  Minimum supported: Android 7.0 (API 24)
//
package com.repgem.fireworkflourish

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Everything tweakable about the effect. Use a preset (`FireworkStyle.card`, `.grand`, ...) or
 * build your own:
 *
 *     FireworkStyle(interval = 0.2, particles = 90, maxRadius = 60.dp, palettes = FireworkPalette.gold)
 *
 * Same names, order and defaults as the iOS `FireworkStyle` (points become dp).
 *
 * @param interval seconds between rockets
 * @param rocketTime rise duration of the rocket trail
 * @param flashTime duration of the white glow ball before it bursts
 * @param burstLife how long the particles take to fade out
 * @param particles particles per burst
 * @param maxRadius burst spread
 * @param gravity downward drift in dp/s². Negative values make the particles rise (embers)
 * @param showRockets draw the thin rocket trail before each burst
 * @param yRange where bursts happen, as a fraction of the height
 * @param xRange where bursts happen, as a fraction of the width
 * @param palettes color pairs; every burst picks one pair
 */
data class FireworkStyle(
    val interval: Double = 0.30,
    val rocketTime: Double = 0.34,
    val flashTime: Double = 0.30,
    val burstLife: Double = 2.8,
    val particles: Int = 64,
    val maxRadius: Dp = 24.dp,
    val gravity: Dp = 5.dp,
    val showRockets: Boolean = true,
    val yRange: ClosedFloatingPointRange<Double> = 0.08..0.78,
    val xRange: ClosedFloatingPointRange<Double> = 0.04..0.96,
    val palettes: List<FireworkColors> = FireworkPalette.rainbow,
) {
    /** How long one burst stays on screen, from launch to the last fading particle. */
    internal val totalLife: Double get() = rocketTime + burstLife + 0.2

    companion object {
        /** Small bursts inside a card. The default. */
        val card = FireworkStyle()

        /** Quiet and sparse, for banners and list rows. */
        val subtle = FireworkStyle(interval = 0.7, particles = 40, maxRadius = 18.dp)

        /** Gold sparkle for milestones. */
        val milestone = FireworkStyle(interval = 0.5, particles = 48, maxRadius = 20.dp, palettes = FireworkPalette.gold)

        /** Full-screen celebration. */
        val grand = FireworkStyle(
            interval = 0.20, rocketTime = 0.55, burstLife = 3.2, particles = 90,
            maxRadius = 70.dp, gravity = 18.dp, yRange = 0.10..0.55,
        )

        /** Tight burst for button taps. */
        val tap = FireworkStyle(
            interval = 0.12, rocketTime = 0.25, burstLife = 1.8, particles = 40,
            maxRadius = 34.dp, gravity = 12.dp, yRange = 0.0..0.6, palettes = FireworkPalette.success,
        )

        /** Pink bursts for anniversaries and love. */
        val romance = FireworkStyle(
            interval = 0.45, burstLife = 3.2, particles = 56, maxRadius = 22.dp,
            gravity = 8.dp, palettes = FireworkPalette.pink,
        )

        /** Fast, saturated bursts for scoreboards and games. */
        val neonPop = FireworkStyle(
            interval = 0.16, rocketTime = 0.28, burstLife = 1.6, particles = 54,
            maxRadius = 30.dp, gravity = 6.dp, palettes = FireworkPalette.neon,
        )

        /** Embers rising instead of falling. No rockets. */
        val embers = FireworkStyle(
            interval = 0.22, rocketTime = 0.05, flashTime = 0.1, burstLife = 3.0,
            particles = 26, maxRadius = 14.dp, gravity = (-16).dp, showRockets = false,
            yRange = 0.5..1.0, palettes = FireworkPalette.fire,
        )

        /** Tiny twinkles, great as a "today" marker on a calendar cell. */
        val sparkle = FireworkStyle(
            interval = 0.35, rocketTime = 0.05, flashTime = 0.1, burstLife = 1.4,
            particles = 14, maxRadius = 10.dp, gravity = 0.dp, showRockets = false,
            yRange = 0.1..0.9, palettes = FireworkPalette.mono,
        )

        /** Wide, slow, pastel bursts for gentle celebrations. */
        val pastelBloom = FireworkStyle(
            interval = 0.35, rocketTime = 0.45, burstLife = 3.4, particles = 80,
            maxRadius = 55.dp, gravity = 10.dp, yRange = 0.1..0.6, palettes = FireworkPalette.pastel,
        )

        /** Big finale for countdowns. */
        val newYear = FireworkStyle(
            interval = 0.12, rocketTime = 0.6, burstLife = 3.4, particles = 110,
            maxRadius = 85.dp, gravity = 20.dp, yRange = 0.08..0.5,
            palettes = FireworkPalette.rainbow + FireworkPalette.gold,
        )

        /** Tiny burst centred on a button (use it inside a ~150dp square). */
        val like = FireworkStyle(
            interval = 0.10, rocketTime = 0.05, flashTime = 0.1, burstLife = 1.1,
            particles = 22, maxRadius = 36.dp, gravity = 10.dp, showRockets = false,
            yRange = 0.35..0.65, xRange = 0.35..0.65, palettes = FireworkPalette.pink,
        )

        /** Cold and calm, for winter or "cool" states. */
        val frost = FireworkStyle(
            interval = 0.6, burstLife = 3.6, particles = 50, maxRadius = 26.dp,
            gravity = 14.dp, palettes = FireworkPalette.ice,
        )

        /** Every preset with its name, handy for pickers. */
        val all: List<Pair<String, FireworkStyle>> = listOf(
            "card" to card, "subtle" to subtle, "milestone" to milestone, "grand" to grand, "tap" to tap,
            "romance" to romance, "neonPop" to neonPop, "embers" to embers, "sparkle" to sparkle,
            "pastelBloom" to pastelBloom, "newYear" to newYear, "like" to like, "frost" to frost,
        )
    }
}
