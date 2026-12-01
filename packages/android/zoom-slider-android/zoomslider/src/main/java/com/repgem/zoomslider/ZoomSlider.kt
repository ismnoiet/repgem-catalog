//
//  ZoomSlider.kt
//  ZoomSlider
//
//  Author: ismnoiet
//  Minimum supported: Android 7.0 (API 24)
//
package com.repgem.zoomslider

import android.content.Context
import android.provider.Settings
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlinx.coroutines.launch

/**
 * A tick-ruler slider with a zoom bubble.
 *
 *  - Idle, it is a compact pill ("8.25k") sitting on a ruler of ticks.
 *  - Press it and the pill springs open into a bubble ("8,250 steps"); the ticks under your
 *    finger spread apart and grow like a magnifying lens.
 *  - Let go and the bubble collapses back into the pill, which settles on the nearest tick.
 *
 *     ZoomSlider(steps, { steps = it })                                          // 2,000..16,000 in steps of 250
 *     ZoomSlider(volume, { volume = it }, bounds = 0..100, step = 1, majorEvery = 10, unit = "%")
 *     ZoomSlider(steps, { steps = it }, onEditingChanged = { editing -> blurTheRest = editing })
 *
 * Same names, order and defaults as the iOS `ZoomSlider`, with Compose's usual value + callback
 * instead of a binding.
 *
 * The slider fills the width you give it and is 100 dp tall. While you press, the bubble rises
 * about 44 dp above the ruler and may hang 20 dp past either end of it.
 *
 * @param bounds smallest and largest value
 * @param step values snap to multiples of this, one tick per step
 * @param majorEvery every Nth tick is taller (1,000 steps with the defaults)
 * @param unit small text next to the big number in the bubble; empty for none
 * @param haptics a tap when the bubble opens and a tick on every step
 * @param accessibilityName the TalkBack label
 * @param compactLabel text in the idle pill
 * @param fullLabel the big number in the bubble
 * @param onEditingChanged `true` when a press starts, `false` when it ends
 */
@Composable
fun ZoomSlider(
    value: Int,
    onValueChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    bounds: IntRange = 2000..16000,
    step: Int = 250,
    majorEvery: Int = 4,
    unit: String = "steps",
    style: ZoomSliderStyle = ZoomSliderStyle.ink,
    timing: ZoomTiming = ZoomTiming(),
    haptics: Boolean = true,
    accessibilityName: String = "Value",
    compactLabel: (Int) -> String = ZoomLabels::compact,
    fullLabel: (Int) -> String = ZoomLabels::grouped,
    onEditingChanged: (Boolean) -> Unit = {},
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val animationsOff = remember { animationsOff(context) }
    val safeStep = max(step, 1)
    val safeMajor = max(majorEvery, 1)
    val ticks = ZoomMath.tickCount(bounds, safeStep)

    // 0 = pill, 1 = bubble; and the position along the ruler (0..1, continuous while dragging).
    val z = remember { Animatable(0f) }
    val pos = remember { Animatable(ZoomMath.progress(value, bounds, safeStep)) }
    var editing by remember { mutableStateOf(false) }
    var widthDp by remember { mutableFloatStateOf(300f) }

    val curValue by rememberUpdatedState(value)
    val changeCallback by rememberUpdatedState(onValueChange)
    val editingCallback by rememberUpdatedState(onEditingChanged)
    val hapticsOn by rememberUpdatedState(haptics)
    val curTiming by rememberUpdatedState(timing)

    // The parent moved the value (a preset, a reset): glide there unless a press is in charge.
    LaunchedEffect(value, bounds.first, bounds.last, safeStep) {
        if (editing) return@LaunchedEffect
        val target = ZoomMath.progress(value, bounds, safeStep)
        if (animationsOff) pos.snapTo(target)
        else pos.animateTo(target, spring(ZoomDamping.CLOSE, ZoomMath.stiffness(curTiming.close)))
    }

    Box(
        modifier
            .fillMaxWidth()
            .height(ZoomMetrics.HEIGHT.dp)
            .onSizeChanged { widthDp = it.width / density.density }
            .pointerInput(bounds.first, bounds.last, safeStep, animationsOff) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    down.consume()
                    val d = this.density
                    val width = size.width / d
                    val startX = down.position.x / d
                    val fingerX = ZoomMath.fingerX(pos.value, width)
                    // Grabbing the pill keeps the value where it is (no jump).
                    val grab = ZoomMath.grabOffset(startX, fingerX, width)
                    var emitted = curValue

                    fun move(xPx: Float) {
                        val p = ZoomMath.progress(xPx / d + grab, width)
                        scope.launch {
                            if (animationsOff) pos.snapTo(p)
                            else pos.animateTo(p, spring(ZoomDamping.FOLLOW, ZoomMath.stiffness(curTiming.follow)))
                        }
                        val v = ZoomMath.value(p, bounds, safeStep)
                        if (v != emitted) {
                            emitted = v
                            if (hapticsOn) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            changeCallback(v)
                        }
                    }

                    editing = true
                    editingCallback(true)
                    if (hapticsOn) haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    scope.launch {
                        if (animationsOff) z.snapTo(1f)
                        else z.animateTo(1f, spring(ZoomDamping.OPEN, ZoomMath.stiffness(curTiming.open)))
                    }
                    try {
                        move(down.position.x)
                        while (true) {
                            val event = awaitPointerEvent()
                            val change = event.changes.firstOrNull { it.id == down.id } ?: break
                            if (!change.pressed) {
                                change.consume()
                                break
                            }
                            if (change.positionChange() != Offset.Zero) change.consume()
                            move(change.position.x)
                        }
                    } finally {
                        editing = false
                        editingCallback(false)
                        val settle = ZoomMath.progress(emitted, bounds, safeStep)
                        scope.launch {
                            if (animationsOff) {
                                z.snapTo(0f)
                                pos.snapTo(settle)
                            } else {
                                val close = spring<Float>(ZoomDamping.CLOSE, ZoomMath.stiffness(curTiming.close))
                                launch { z.animateTo(0f, close) }
                                launch { pos.animateTo(settle, close) }   // settle onto the snapped tick
                            }
                        }
                    }
                }
            }
            .semantics {
                contentDescription = accessibilityName
                stateDescription = if (unit.isEmpty()) fullLabel(value) else "${fullLabel(value)} $unit"
                progressBarRangeInfo = ProgressBarRangeInfo(
                    current = value.toFloat(),
                    range = bounds.first.toFloat()..bounds.last.toFloat(),
                    steps = max(ticks - 2, 0),
                )
                setProgress { target ->
                    changeCallback(ZoomMath.snap(target.roundToInt(), bounds, safeStep))
                    true
                }
            },
    ) {
        // Pill / bubble body and the ruler (drawn on top so the zoomed ticks sit inside the bubble).
        Canvas(Modifier.fillMaxSize()) {
            drawZoomTrack(z.value, pos.value, ticks, safeMajor, style)
        }

        // Labels
        Box(
            Modifier
                .size(ZoomMetrics.BUBBLE_WIDTH.dp, ZoomMetrics.BUBBLE_HEIGHT.dp)
                .graphicsLayer {
                    val zv = z.value
                    val fingerX = ZoomMath.fingerX(pos.value, widthDp)
                    val thumbX = ZoomMath.thumbCenter(fingerX, widthDp, zv)
                    val thumbY = ZoomMetrics.RULER_Y - ZoomMetrics.BUBBLE_LIFT * max(zv, 0f)
                    translationX = (thumbX - ZoomMetrics.BUBBLE_WIDTH / 2f) * this.density
                    translationY = (thumbY - ZoomMetrics.BUBBLE_HEIGHT / 2f) * this.density
                },
            contentAlignment = Alignment.Center,
        ) {
            BasicText(
                text = compactLabel(value),
                modifier = Modifier.graphicsLayer { alpha = max(0f, 1f - max(z.value, 0f) * 3f) },
                style = TextStyle(color = style.pillLabel, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, fontFeatureSettings = "tnum"),
            )
            Row(
                Modifier
                    .wrapContentSize(Alignment.Center, unbounded = true)
                    .graphicsLayer {
                        val zc = max(z.value, 0f)
                        alpha = min(1f, max(0f, (zc - 0.45f) * 2f))
                        translationY = -ZoomMetrics.LABEL_LIFT * zc * this.density   // ticks live in the lower part
                    },
            ) {
                BasicText(
                    text = fullLabel(value),
                    modifier = Modifier.alignByBaseline(),
                    style = TextStyle(color = style.bubbleLabel, fontSize = 20.sp, fontWeight = FontWeight.SemiBold, fontFeatureSettings = "tnum"),
                )
                if (unit.isNotEmpty()) {
                    BasicText(
                        text = " $unit",
                        modifier = Modifier.alignByBaseline(),
                        style = TextStyle(color = style.bubbleSecondary, fontSize = 11.sp, fontWeight = FontWeight.Medium),
                    )
                }
            }
        }
    }
}

/**
 * 0..1 position of [value] on a slider with these bounds, e.g. to drive something that follows
 * the slider (a glow, a progress ring). Same as the iOS `ZoomSlider.progress(of:bounds:step:)`.
 */
fun zoomSliderProgress(value: Int, bounds: IntRange = 2000..16000, step: Int = 250): Float =
    ZoomMath.progress(value, bounds, max(step, 1))

private fun Color.scaleAlpha(k: Float) = copy(alpha = alpha * k)

private fun DrawScope.drawZoomTrack(z: Float, pos: Float, ticks: Int, majorEvery: Int, style: ZoomSliderStyle) {
    val d = density
    val width = size.width / d
    val zc = max(0f, z)
    val p = ZoomMath.clamp01(pos)

    val fingerX = ZoomMath.fingerX(p, width)
    val thumbW = ZoomMath.lerp(ZoomMetrics.PILL_WIDTH, ZoomMetrics.BUBBLE_WIDTH, z)
    val thumbH = ZoomMath.lerp(ZoomMetrics.PILL_HEIGHT, ZoomMetrics.BUBBLE_HEIGHT, z)
    val thumbX = ZoomMath.thumbCenter(fingerX, width, z)
    val thumbY = ZoomMetrics.RULER_Y - ZoomMetrics.BUBBLE_LIFT * zc
    val radius = ZoomMath.lerp(ZoomMetrics.PILL_RADIUS, ZoomMetrics.BUBBLE_RADIUS, z)
    val topLeft = Offset((thumbX - thumbW / 2f) * d, (thumbY - thumbH / 2f) * d)
    val bodySize = Size(thumbW * d, thumbH * d)
    val toBubble = min(1f, zc * 1.4f)           // pill fill gives way to the bubble fill early

    // Soft drop shadow under the bubble (a few growing, fading layers: works on every API level)
    if (zc > 0.01f) {
        val layers = 6
        for (i in 0 until layers) {
            val t = (i + 1f) / layers
            val grow = ZoomMetrics.SHADOW_BLUR * 0.5f * t * zc
            val a = zc * 0.22f * (1f - t * 0.75f)
            drawRoundRect(
                color = style.shadow.scaleAlpha(a),
                topLeft = Offset(topLeft.x - grow * d, topLeft.y + (ZoomMetrics.SHADOW_DY * zc - grow) * d),
                size = Size(bodySize.width + 2f * grow * d, bodySize.height + 2f * grow * d),
                cornerRadius = CornerRadius((radius + grow) * d),
            )
        }
    }

    // Body
    drawRoundRect(style.pill, topLeft, bodySize, CornerRadius(radius * d))
    drawRoundRect(style.bubble.scaleAlpha(toBubble), topLeft, bodySize, CornerRadius(radius * d))
    drawRoundRect(style.bubbleBorder.scaleAlpha(toBubble), topLeft, bodySize, CornerRadius(radius * d), style = Stroke(0.5f * d))

    // Ruler
    val lensRadius = max(1f, ZoomMetrics.LENS_RADIUS * zc)
    val spread = ZoomMetrics.LENS_SPREAD * zc
    val n = max(ticks, 1)
    for (i in 0 until n) {
        val f = if (n > 1) i.toFloat() / (n - 1) else 0f
        val x0 = 1f + f * (width - 2f)
        val m = ZoomMath.lens(x0, fingerX, lensRadius, spread)
        val w = ZoomMath.lensWeight(m.s, zc)
        val major = ZoomMath.isMajor(i, majorEvery)

        val h = (if (major) ZoomMetrics.TICK_MAJOR else ZoomMetrics.TICK_MINOR) * (1f + ZoomMetrics.LENS_HEIGHT_GAIN * w)
        val tw = (if (major) ZoomMetrics.TICK_MAJOR_WIDTH else ZoomMetrics.TICK_MINOR_WIDTH) * (1f + ZoomMetrics.LENS_WIDTH_GAIN * w)
        val left = (m.x - tw / 2f) * d
        val top = (ZoomMetrics.RULER_Y - h / 2f) * d
        val tickSize = Size(tw * d, h * d)
        val corner = CornerRadius(tw / 2f * d)
        val filled = f <= p + 0.0001f

        // Under the idle pill the ticks are hidden; they fade in as the bubble opens.
        val visible = if (kotlin.math.abs(m.x - thumbX) < thumbW / 2f) min(1f, zc * 2.5f) else 1f

        // Subtle colour fringe where the lens meets the ruler
        val edge = ZoomMath.fringe(m.s, zc)
        if (edge > 0.01f) {
            val a = 0.45f * edge * visible
            drawRoundRect(Color(0.35f, 0.55f, 0.95f).scaleAlpha(a), Offset(left - ZoomMetrics.FRINGE_OFFSET * d, top), tickSize, corner)
            drawRoundRect(Color(1.0f, 0.55f, 0.35f).scaleAlpha(a), Offset(left + ZoomMetrics.FRINGE_OFFSET * d, top), tickSize, corner)
        }

        if (filled) {
            drawRoundRect(style.tickOn.scaleAlpha(visible), Offset(left, top), tickSize, corner)
        } else {
            drawRoundRect(style.tickOff.scaleAlpha(visible), Offset(left, top), tickSize, corner)
            if (w > 0.001f) {
                drawRoundRect(style.tickOffZoomed.scaleAlpha(visible * w), Offset(left, top), tickSize, corner)
            }
        }
    }
}

/** Animations off (developer option or battery saver) shows instant moves. */
private fun animationsOff(context: Context): Boolean = try {
    Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
} catch (e: Exception) {
    false
}
