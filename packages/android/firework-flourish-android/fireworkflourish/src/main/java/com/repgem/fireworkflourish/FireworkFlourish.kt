//
//  FireworkFlourish.kt
//  FireworkFlourish
//
//  Author: ismnoiet
//  Minimum supported: Android 7.0 (API 24)
//
package com.repgem.fireworkflourish

import android.content.Context
import android.provider.Settings
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

// MARK: - Stateless randomness

/**
 * A hash instead of stored particle state: every rocket and particle is a pure function of its
 * index, so nothing is allocated or kept between frames and the loop never repeats a fixed clip.
 * Returns a value in [0, 1). Same hash as the iOS version.
 */
internal fun hash01(seed: Int, k: Int): Double {
    var z: ULong = (seed.toLong() * 7919L + k.toLong() * 104729L).toULong() + 0x9E3779B97F4A7C15uL
    z = (z xor (z shr 30)) * 0xBF58476D1CE4E5B9uL
    z = (z xor (z shr 27)) * 0x94D049BB133111EBuL
    z = z xor (z shr 31)
    return (z % 1_000_000uL).toDouble() / 1_000_000.0
}

/** Seconds on a monotonic clock. Rocket start and end times use this base. */
internal fun nowSeconds(): Double = System.nanoTime() / 1_000_000_000.0

/** True when the user turned animations off (the Android equivalent of Reduce Motion). */
internal fun isReduceMotionEnabled(context: Context): Boolean =
    Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f

// MARK: - Burst geometry

/**
 * Where a burst happens and how it looks. A pure function of the burst id, shared by the full effect
 * and the Reduce Motion fade, so both pick the same spots and colors. Same math as iOS `burstOrigin`.
 */
internal class BurstOrigin(val cx: Float, val cy: Float, val palette: FireworkColors, val scale: Float)

internal fun burstOrigin(s: FireworkStyle, id: Int, w: Float, h: Float): BurstOrigin = BurstOrigin(
    cx = w * (s.xRange.start + (s.xRange.endInclusive - s.xRange.start) * hash01(id, 2)).toFloat(),
    cy = h * (s.yRange.start + (s.yRange.endInclusive - s.yRange.start) * hash01(id, 3)).toFloat(),
    palette = s.palettes[(hash01(id, 4) * s.palettes.size).toInt() % s.palettes.size],
    scale = (0.7 + 0.6 * hash01(id, 5)).toFloat(),
)

// MARK: - Layer

/**
 * A layer of fireworks that fills its parent. Rockets rise, flash and burst into twinkling dots
 * that fade out. Put it in a [androidx.compose.foundation.layout.Box] over any content, clipped to
 * the shape that should hold the effect:
 *
 *     Box(Modifier.clip(RoundedCornerShape(28.dp))) {
 *         CardContent()
 *         FireworkFlourish(FireworkStyle.card)
 *     }
 *
 *     FireworkFlourish(FireworkStyle.milestone, active = isToday)
 *
 * For a one-shot celebration use `Modifier.fireworkFlourish(trigger = …)` instead.
 * Animations-off aware: the continuous layer draws nothing (the one-shot modifier plays a brief still
 * fade, see [FireworkReduceMotion]).
 *
 * Same names, order and defaults as the iOS `FireworkFlourish`.
 *
 * @param active fades the layer in/out and pauses the frame clock, so an idle layer costs nothing
 */
@Composable
fun FireworkFlourish(
    style: FireworkStyle = FireworkStyle.card,
    modifier: Modifier = Modifier,
    active: Boolean = true,
) {
    FireworkLayer(style = style, modifier = modifier, active = active, start = 0.0, end = null)
}

/** Shared by the public layer and the one-shot modifier's layer. */
@Composable
internal fun FireworkLayer(
    style: FireworkStyle,
    modifier: Modifier,
    active: Boolean,
    start: Double,
    end: Double?,
) {
    val context = LocalContext.current
    val reduceMotion = remember(context) { isReduceMotionEnabled(context) }
    val onLight = LocalFireworkLightBackground.current
    if (reduceMotion) return

    val alpha by animateFloatAsState(if (active) 1f else 0f, tween(400), label = "fireworkAlpha")
    var time by remember { mutableDoubleStateOf(nowSeconds()) }

    // The frame clock only runs while active, so an idle layer costs nothing.
    LaunchedEffect(active) {
        if (active) {
            while (true) {
                androidx.compose.runtime.withFrameNanos { time = nowSeconds() }
            }
        }
    }

    // `time` and `alpha` are read while drawing, so only the draw phase re-runs each frame.
    Canvas(modifier.fillMaxSize()) {
        drawFireworks(style, time, start, end, alpha, onLight)
    }
}

// MARK: - Reduce Motion

/** A frozen frame of three bursts, partway through their spread. Used instead of the animation. */
internal fun DrawScope.drawStill(s: FireworkStyle, start: Double, alpha: Float, onLight: Boolean) {
    if (s.palettes.isEmpty() || alpha <= 0f) return
    val seedBase = ((start * 1000.0) % 100_000.0).toInt() * 1000
    val ease = (1.0 - exp(-4.2 * 0.5)).toFloat()
    val maxRadius = s.maxRadius.toPx()
    val blend = if (onLight) BlendMode.SrcOver else BlendMode.Plus
    for (i in 0 until 3) {
        val id = seedBase + i
        val o = burstOrigin(s, id, size.width, size.height)
        val pal: FireworkColors = if (onLight) lightSurfaceTone(o.palette.first) to lightSurfaceTone(o.palette.second) else o.palette
        for (k in 0 until s.particles) {
            val ang = hash01(id, 100 + k) * 2.0 * PI
            val reach = maxRadius * o.scale * sqrt(hash01(id, 200 + k)).toFloat()
            val col = if (hash01(id, 500 + k) < 0.5) pal.first else pal.second
            val d = (1.3f + 0.5f * hash01(id, 600 + k).toFloat()).dp.toPx() * (if (onLight) 1.9f else 1f)
            drawCircle(
                color = col.copy(alpha = (if (onLight) 0.9f else 0.7f) * alpha),
                radius = d / 2f,
                center = Offset(o.cx + cos(ang).toFloat() * reach * ease, o.cy + sin(ang).toFloat() * reach * ease),
                blendMode = blend,
            )
        }
    }
}

// MARK: - Drawing

/**
 * Draws every live rocket at time [t] (seconds, see [nowSeconds]). Rockets launch from [start];
 * once [end] is passed no new rocket launches and the live ones finish. [layerAlpha] fades everything.
 */
internal fun DrawScope.drawFireworks(
    s: FireworkStyle,
    t: Double,
    start: Double,
    end: Double?,
    layerAlpha: Float = 1f,
    onLight: Boolean = false,
) {
    if (s.palettes.isEmpty() || s.interval <= 0.0 || layerAlpha <= 0f) return

    // Each one-shot gets its own seed, so two celebrations never look identical.
    val seedBase = ((start * 1000.0) % 100_000.0).toInt() * 1000
    val first = max(0, floor((t - s.totalLife - start) / s.interval).toInt())
    val last = floor((t - start) / s.interval).toInt()
    if (first > last) return

    val w = size.width
    val h = size.height
    val maxRadius = s.maxRadius.toPx()
    val gravity = s.gravity.toPx()
    val hairline = 0.7f.dp.toPx()

    for (i in first..last) {
        val spawn = start + i * s.interval + hash01(i, 1) * 0.12 * s.interval
        if (end != null && spawn > end) continue
        val age = t - spawn
        if (age < 0.0 || age > s.totalLife) continue
        val id = seedBase + i

        val origin = burstOrigin(s, id, w, h)
        val cx = origin.cx
        val cy = origin.cy
        val rawPal = origin.palette
        val pal: FireworkColors = if (onLight) lightSurfaceTone(rawPal.first) to lightSurfaceTone(rawPal.second) else rawPal
        val blend = if (onLight) BlendMode.SrcOver else BlendMode.Plus
        val scale = origin.scale

        // 1. Rocket trail
        if (s.showRockets && age < s.rocketTime) {
            val p = age / s.rocketTime
            val e = (1.0 - (1.0 - p).pow(2.2)).toFloat()
            val sx = cx + ((hash01(id, 6) - 0.5) * 50.0).toFloat().dp.toPx()
            val sy = h + 6f.dp.toPx()
            val head = Offset(sx + (cx - sx) * e, sy + (cy - sy) * e)
            val tp = max(0f, e - 0.16f)
            val tail = Offset(sx + (cx - sx) * tp, sy + (cy - sy) * tp)
            drawLine(
                color = (if (onLight) pal.first else Color.White)
                    .copy(alpha = ((if (onLight) 0.6 else 0.75) * (1.0 - p * 0.4)).toFloat() * layerAlpha),
                start = tail,
                end = head,
                strokeWidth = if (onLight) hairline * 1.3f else hairline,
            )
        }

        // 2. Glow ball: white, then tinted, fading as it bursts
        val flashStart = s.rocketTime * 0.8
        if (age >= flashStart && age < s.rocketTime + s.flashTime) {
            val p = (age - flashStart) / (s.flashTime + s.rocketTime * 0.2)
            val rDp = ((5.0 + 3.0 * sin(p * PI)) * max(0.8f, scale)).toFloat()
            val r = rDp.dp.toPx()
            val fade = (1.0 - p.pow(3)).toFloat() * layerAlpha
            val center = Offset(cx, cy)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = if (onLight) listOf(
                        pal.first.copy(alpha = 0.45f * fade),
                        pal.first.copy(alpha = 0.15f * fade),
                        Color.Transparent,
                    ) else listOf(
                        Color.White.copy(alpha = 0.55f * fade),
                        pal.first.copy(alpha = 0.18f * fade),
                        Color.Transparent,
                    ),
                    center = center,
                    radius = r * 3f,
                ),
                radius = r * 3f,
                center = center,
                blendMode = blend,
            )
            drawCircle(
                color = (if (p < 0.5 && !onLight) Color.White else pal.first).copy(alpha = fade),
                radius = r * 0.55f,
                center = center,
                blendMode = blend,
            )
        }

        // 3. Particles: fast out, then drift, twinkle and fade
        val ba = age - s.rocketTime
        if (ba > 0.0 && ba < s.burstLife) {
            val life = ba / s.burstLife
            val baseFade = (1.0 - life).pow(1.4)
            val ease = (1.0 - exp(-4.2 * ba)).toFloat()
            val drop = (0.5 * gravity * ba * ba).toFloat()
            for (k in 0 until s.particles) {
                val ang = hash01(id, 100 + k) * 2.0 * PI
                val reach = maxRadius * scale * sqrt(hash01(id, 200 + k)).toFloat()   // fills the disc
                val px = cx + cos(ang).toFloat() * reach * ease
                val py = cy + sin(ang).toFloat() * reach * ease + drop
                val tw = 0.55 + 0.45 * sin(ba * (9.0 + 10.0 * hash01(id, 300 + k)) + hash01(id, 400 + k) * 6.28)
                // On a light surface a steadier, stronger dot reads better than a faint twinkle.
                val o = if (onLight) minOf(1.0, baseFade * (0.65 + 0.35 * tw) * 1.5) else baseFade * tw
                if (o < 0.02) continue
                val col = if (hash01(id, 500 + k) < 0.5) pal.first else pal.second
                val d = (1.3f + 0.5f * hash01(id, 600 + k).toFloat()).dp.toPx() * (if (onLight) 1.9f else 1f)
                drawCircle(
                    color = col.copy(alpha = (o * layerAlpha).toFloat()),
                    radius = d / 2f,
                    center = Offset(px, py),
                    blendMode = blend,
                )
            }
        }
    }
}
