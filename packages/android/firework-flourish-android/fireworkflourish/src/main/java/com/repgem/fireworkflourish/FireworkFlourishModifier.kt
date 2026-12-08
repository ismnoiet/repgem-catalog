//
//  FireworkFlourishModifier.kt
//  FireworkFlourish
//
//  Author: ismnoiet
//  Minimum supported: Android 7.0 (API 24)
//
package com.repgem.fireworkflourish

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.delay

/**
 * Plays fireworks over this composable for [duration] seconds each time [trigger] changes
 * (it does not play on first composition).
 *
 *     Card(
 *         Modifier
 *             .clip(RoundedCornerShape(28.dp))
 *             .fireworkFlourish(trigger = levelUps, duration = 2.0, style = FireworkStyle.milestone)
 *     )
 *
 * Modifier order matters in Compose: put `.clip(...)` BEFORE this modifier to keep the effect inside
 * a rounded card. Animations-off aware: [reduceMotion] decides what plays, a brief still fade (default) or nothing.
 *
 * Same names, order and defaults as the iOS `.fireworkFlourish(trigger:duration:style:reduceMotion:)`.
 * Pass `trigger` by name or as the first argument; a [FireworkStyle] as the first argument selects
 * the continuous overload below.
 */
fun Modifier.fireworkFlourish(
    trigger: Any?,
    duration: Double = 2.0,
    style: FireworkStyle = FireworkStyle.card,
    reduceMotion: FireworkReduceMotion = FireworkReduceMotion.Fade,
): Modifier = composed {
    val context = LocalContext.current
    val animationsOff = remember(context) { isReduceMotionEnabled(context) }
    val onLight = LocalFireworkLightBackground.current
    val stillAlpha = remember { Animatable(0f) }
    var start by remember { mutableDoubleStateOf(0.0) }
    var time by remember { mutableDoubleStateOf(0.0) }
    var running by remember { mutableStateOf(false) }
    var firstRun by remember { mutableStateOf(true) }

    // Restarts (and cancels the previous cleanup) every time the trigger changes.
    LaunchedEffect(trigger) {
        if (firstRun) {
            firstRun = false
            return@LaunchedEffect
        }
        if (animationsOff) {
            // Animations are off: a brief still fade instead of rockets and drift.
            if (reduceMotion == FireworkReduceMotion.Fade) {
                start = nowSeconds()
                stillAlpha.animateTo(1f, tween(250))
                delay(150)
                stillAlpha.animateTo(0f, tween(250))
            }
            return@LaunchedEffect
        }
        start = nowSeconds()
        time = start
        running = true
        // Keep the layer until the last particle has faded, then stop drawing so it costs nothing.
        delay(((duration + style.totalLife) * 1000.0).toLong())
        running = false
    }

    // The frame clock only runs while fireworks are on screen.
    LaunchedEffect(running) {
        while (running) {
            withFrameNanos { time = nowSeconds() }
        }
    }

    drawWithContent {
        drawContent()
        if (running) drawFireworks(style, time, start, start + duration, 1f, onLight)
        if (animationsOff && stillAlpha.value > 0f) drawStill(style, start, stillAlpha.value, onLight)
    }
}

/**
 * Continuous fireworks over this composable while [active] is true.
 *
 *     Row(Modifier.clip(RoundedCornerShape(16.dp)).fireworkFlourish(FireworkStyle.subtle, active = isBirthdayToday))
 *
 * Put `.clip(...)` BEFORE this modifier to keep the effect inside a rounded shape.
 */
fun Modifier.fireworkFlourish(
    style: FireworkStyle = FireworkStyle.card,
    active: Boolean = true,
): Modifier = composed {
    val context = LocalContext.current
    val reduceMotion = remember(context) { isReduceMotionEnabled(context) }
    val onLight = LocalFireworkLightBackground.current
    val alpha by animateFloatAsState(if (active) 1f else 0f, tween(400), label = "fireworkAlpha")
    var time by remember { mutableDoubleStateOf(nowSeconds()) }

    LaunchedEffect(active) {
        if (active && !reduceMotion) {
            while (true) {
                withFrameNanos { time = nowSeconds() }
            }
        }
    }

    drawWithContent {
        drawContent()
        if (!reduceMotion) drawFireworks(style, time, 0.0, null, alpha, onLight)
    }
}
