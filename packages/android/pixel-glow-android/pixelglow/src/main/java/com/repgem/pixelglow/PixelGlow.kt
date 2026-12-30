//
//  PixelGlow.kt
//  PixelGlow
//
//  Author: ismnoiet
//  Minimum supported: Android 7.0 (API 24)
//
package com.repgem.pixelglow

import android.annotation.SuppressLint
import android.graphics.RenderEffect
import android.graphics.RuntimeShader
import androidx.annotation.RequiresApi
import android.os.Build
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** The glow needs AGSL runtime shaders, which exist on Android 13 (API 33) and up. */
val isPixelGlowSupported: Boolean get() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU

/**
 * A soft light that sweeps across a shape, over a fine RGB dot grid.
 *
 *     PixelGlow(shape = PixelGlowShape.Circle, modifier = Modifier.size(120.dp))
 *
 * The shape fills the frame. The soft edge glow spills slightly past it.
 *
 * @param speed Playback speed. 1 is the original loop (about 5 seconds).
 * @param dotAmount 0 = smooth light, 1 = full dot grid.
 * @param frozenTime Set to show one fixed moment of the loop, in seconds.
 * @param colors The glow colour on dark and on light surfaces. White on dark and a neutral sheen with blue, green and red edges and dots on light by default.
 * @param darkTheme Which theme to draw for. Null follows [LocalPixelGlowDarkTheme], then the system theme.
 * @param playback [PixelGlowPlayback.Automatic] (the default) holds a calm still frame when animations are off or Battery Saver is on.
 *
 * The glow is decorative: it adds nothing to the accessibility tree, so TalkBack skips it.
 */
@Composable
fun PixelGlow(
    modifier: Modifier = Modifier,
    shape: PixelGlowShape = PixelGlowShape.Tile,
    speed: Float = 1f,
    dotAmount: Float = 1f,
    frozenTime: Float? = null,
    colors: PixelGlowColors = PixelGlowColors.Default,
    darkTheme: Boolean? = null,
    playback: PixelGlowPlayback = PixelGlowPlayback.Automatic,
) {
    Box(modifier.pixelGlowBackground(shape, speed, dotAmount, frozenTime, colors, darkTheme, playback))
}

/** Puts the glow behind any content, cut to [shape]. */
@SuppressLint("NewApi")
fun Modifier.pixelGlowBackground(
    shape: PixelGlowShape = PixelGlowShape.Tile,
    speed: Float = 1f,
    dotAmount: Float = 1f,
    frozenTime: Float? = null,
    colors: PixelGlowColors = PixelGlowColors.Default,
    darkTheme: Boolean? = null,
    playback: PixelGlowPlayback = PixelGlowPlayback.Automatic,
): Modifier = composed {
    if (!isPixelGlowSupported) return@composed this
    val dark = resolvePixelGlowDarkTheme(darkTheme)
    val reduceMotion by rememberReduceMotion()
    val powerSave by rememberPowerSave()
    val still = playback.isStill(reduceMotion, powerSave)
    val held = frozenTime ?: if (still) PixelGlowMotion.STILL_TIME else null
    val clock = rememberGlowClock(speed, held, running = held == null)
    val renderer = remember { GlowRenderer() }
    val clipped = if (shape is PixelGlowShape.Custom) Modifier.clip(shape.shape) else Modifier
    this
        .then(clipped)
        .drawBehind { renderer.draw(this, shape, dotAmount, clock.value, dark = dark, colors = colors) }
}

/**
 * Sweeps the glow over this view while [isActive], for example while something is generating.
 * [shape] should match the view's own shape.
 *
 * When the work finishes, set [isActive] to false and show the result with [pixelGlowReveal] at
 * the same moment. The glow is not faded out: the result develops along the same diagonal front
 * and the light is used up behind it, so there is never a hard cut or an empty frame.
 *
 * TalkBack skips the glow. While it is active the view gets [loadingLabel] as its state description.
 * With animations off or Battery Saver on, the glow holds still and fades instead of sweeping.
 */
@SuppressLint("NewApi")
fun Modifier.pixelGlowLoading(
    isActive: Boolean,
    shape: PixelGlowShape = PixelGlowShape.RoundedRect(0.19f),
    dotAmount: Float = 0.8f,
    colors: PixelGlowColors = PixelGlowColors.Default,
    darkTheme: Boolean? = null,
    playback: PixelGlowPlayback = PixelGlowPlayback.Automatic,
    loadingLabel: String = "Loading",
): Modifier = composed {
    if (!isPixelGlowSupported) return@composed this
    val dark = resolvePixelGlowDarkTheme(darkTheme)
    val reduceMotion by rememberReduceMotion()
    val powerSave by rememberPowerSave()
    val still = playback.isStill(reduceMotion, powerSave)
    val appear = remember { Animatable(0f) }
    val handoff = remember { Animatable(0f) }
    var present by remember { mutableStateOf(false) }
    LaunchedEffect(isActive) {
        if (isActive) {
            handoff.snapTo(0f)
            present = true
            appear.animateTo(1f, tween(450))
        } else if (present) {
            if (reduceMotion) {
                appear.animateTo(0f, tween(300))   // no sweep out: the glow just fades
            } else {
                handoff.animateTo(1f, tween(PIXEL_GLOW_DEVELOP_MS, easing = PixelGlowDevelopEasing))
            }
            present = false
            appear.snapTo(0f)
        }
    }
    val clock = rememberGlowClock(1f, if (still) PixelGlowMotion.STILL_TIME else null, running = present && !still)
    val renderer = remember { GlowRenderer() }
    this.semantics { if (isActive) stateDescription = loadingLabel }.drawWithContent {
        drawContent()
        if (present) {
            renderer.draw(
                this, shape, dotAmount, clock.value, alpha = appear.value,
                blendMode = if (dark) BlendMode.Plus else BlendMode.Multiply,   // light adds, shade multiplies
                handoff = handoff.value, dark = dark, colors = colors,
            )
        }
    }
}

/**
 * Develops content along the glow's diagonal: a coarse dot grid appears at a soft front, sharpens
 * into the real pixels and leaves the plain image behind it. Flip [revealed]; the animation is
 * built in. [maxBlur] sets how coarse the dots start (about half of it). Needs Android 13 (API 33);
 * older versions get a plain fade. With animations off, the result simply appears.
 */
fun Modifier.pixelGlowReveal(revealed: Boolean, maxBlur: Dp = 34.dp): Modifier = composed {
    val reduceMotion by rememberReduceMotion()
    val progress by animateFloatAsState(
        if (revealed) 1f else 0f,
        if (reduceMotion) snap<Float>() else tween(PIXEL_GLOW_DEVELOP_MS, easing = PixelGlowDevelopEasing),
        label = "pixelGlowReveal",
    )
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        val shader = remember { createResolveShader() }
        this.graphicsLayer {
            if (progress >= 1f) {
                renderEffect = null
            } else {
                renderEffect = resolveEffect(shader, size.width, size.height, progress, maxOf(4.dp.toPx(), maxBlur.toPx() * 0.5f))
            }
        }
    } else {
        this.graphicsLayer { alpha = progress }
    }
}

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
private fun createResolveShader() = RuntimeShader(PIXEL_GLOW_RESOLVE_AGSL)

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
private fun resolveEffect(shader: RuntimeShader, width: Float, height: Float, progress: Float, maxCell: Float) =
    shader.run {
        setFloatUniform("uSize", width, height)
        setFloatUniform("uProgress", progress)
        setFloatUniform("uMaxCell", maxCell)
        RenderEffect.createRuntimeShaderEffect(this, "content").asComposeRenderEffect()
    }

// MARK: - Internals

/** The curve shared by the reveal and the glow hand-off, so they stay in step. */
internal const val PIXEL_GLOW_DEVELOP_MS = 1100
internal val PixelGlowDevelopEasing = CubicBezierEasing(0.3f, 0f, 0.2f, 1f)

/** Seconds since the glow started, read in the draw phase so only drawing is redone each frame. */
@Composable
internal fun rememberGlowClock(speed: Float, frozenTime: Float?, running: Boolean): State<Float> {
    val clock = remember { mutableFloatStateOf(0f) }
    val frozen = rememberUpdatedState(frozenTime)
    LaunchedEffect(speed, running) {
        if (!running) return@LaunchedEffect
        clock.floatValue = 0f
        var last = androidx.compose.runtime.withFrameNanos { it }
        while (true) {
            val now = androidx.compose.runtime.withFrameNanos { it }
            clock.floatValue += (now - last) / 1_000_000_000f * speed
            last = now
        }
    }
    return remember { derivedStateOf { frozen.value ?: clock.floatValue } }
}

/** Owns one runtime shader and draws it. */
@RequiresApi(Build.VERSION_CODES.TIRAMISU)
internal class GlowRenderer {
    private val shader = RuntimeShader(PIXEL_GLOW_AGSL)
    private val brush = ShaderBrush(shader)

    fun draw(
        scope: DrawScope,
        shape: PixelGlowShape,
        dotAmount: Float,
        time: Float,
        alpha: Float = 1f,
        blendMode: BlendMode = BlendMode.SrcOver,
        handoff: Float = 0f,
        dark: Boolean = true,
        colors: PixelGlowColors = PixelGlowColors.Default,
    ) = with(scope) {
        val inset = 1.16f
        val big = Size(size.width * inset, size.height * inset)
        if (big.width <= 0f || big.height <= 0f) return@with

        val p = shape.parameters()
        shader.setFloatUniform("uSize", big.width / density, big.height / density)
        shader.setFloatUniform("uDensity", density)
        shader.setFloatUniform("uKind", p.kind)
        shader.setFloatUniform("uCorner", p.corner)
        shader.setFloatUniform("uExponent", p.exponent)
        shader.setFloatUniform("uDots", dotAmount)
        shader.setFloatUniform("uHandoff", handoff)
        shader.setFloatUniform("uLight", if (dark) 0f else 1f)
        val tint = if (dark) colors.dark else colors.light
        shader.setFloatUniform("uTint", tint.red, tint.green, tint.blue)

        val s = PixelGlowMotion.sweeps(time)
        for (j in 0 until 3) {
            val o = j * 12
            shader.setFloatUniform("head$j", s[o], s[o + 8], s[o + 9], s[o + 10])
            shader.setFloatUniform("amp$j", s[o + 11])
            shader.setFloatUniform("ca$j", s[o + 1], s[o + 2], s[o + 3], s[o + 4])
            shader.setFloatUniform("cb$j", s[o + 5], s[o + 6], s[o + 7])
        }

        translate(-(big.width - size.width) / 2f, -(big.height - size.height) / 2f) {
            drawRect(brush, size = big, alpha = alpha, blendMode = blendMode)
        }
    }
}
