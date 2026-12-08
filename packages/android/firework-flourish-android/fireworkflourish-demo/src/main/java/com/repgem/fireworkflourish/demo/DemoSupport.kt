//
//  DemoSupport.kt
//  FireworkFlourishDemo
//
//  Author: ismnoiet
//  Minimum supported: Android 7.0 (API 24)
//
//  Small helpers shared by the demo screens (plain Compose foundation, no Material needed).
//
package com.repgem.fireworkflourish.demo

import androidx.compose.foundation.background
import androidx.compose.ui.draw.alpha
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// MARK: - Theme

/** Page colors around the (always dark) stages. */
internal class Theme(val bg: Color, val fg: Color, val sub: Color, val light: Boolean = false) {
    companion object {
        val Dark = Theme(bg = Color(0.03f, 0.03f, 0.04f), fg = Color.White, sub = Color.White.copy(alpha = 0.6f))
        val Light = Theme(bg = Color(0.95f, 0.95f, 0.97f), fg = Color.Black, sub = Color.Black.copy(alpha = 0.5f), light = true)
    }
}

// MARK: - Text

/** Text with a size in sp. */
@Composable
internal fun Txt(
    text: String,
    size: Float,
    color: Color = ink(),
    weight: FontWeight = FontWeight.Normal,
    modifier: Modifier = Modifier,
    maxLines: Int = Int.MAX_VALUE,
) {
    BasicText(
        text = text,
        modifier = modifier,
        style = TextStyle(color = color, fontSize = size.sp, fontWeight = weight),
        maxLines = maxLines,
    )
}

// MARK: - Controls

/** Filled pill button. */
@Composable
internal fun PillButton(
    text: String,
    tint: Color,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    // Quiet frosted capsule: white text on a faint white fill with a hairline. `tint` is kept for API compatibility.
    val light = LocalStageLight.current
    Box(
        modifier
            .alpha(if (enabled) 1f else 0.4f)
            .clip(RoundedCornerShape(50))
            .background(if (light) Color.Black.copy(alpha = 0.85f) else Color.White.copy(alpha = 0.12f))
            .then(if (light) Modifier else Modifier.border(0.75.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(50)))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 11.dp),
        contentAlignment = Alignment.Center,
    ) {
        Txt(text, 15f, if (light) Color.White else ink(), FontWeight.Medium)
    }
}

/** Horizontal progress bar, 0..1. */
@Composable
internal fun ProgressBar(progress: Float, tint: Color, modifier: Modifier = Modifier) {
    Box(
        modifier
            .fillMaxWidth()
            .height(6.dp)
            .clip(CircleShape)
            .background(ink().copy(alpha = 0.14f)),
    ) {
        Box(
            Modifier
                .fillMaxWidth(progress.coerceIn(0f, 1f))
                .fillMaxHeight()
                .clip(CircleShape)
                .background(tint),
        )
    }
}

/** Slider with a label and a value read-out. Tap or drag. */
@Composable
internal fun LabeledSlider(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    format: (Float) -> String,
    onChange: (Float) -> Unit,
) {
    Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Txt(label, 13f, ink().copy(alpha = 0.8f), modifier = Modifier.width(76.dp))
        SimpleSlider(value, range, onChange, Modifier.weight(1f))
        Txt(format(value), 13f, ink().copy(alpha = 0.8f), modifier = Modifier.width(54.dp))
    }
}

@Composable
internal fun SimpleSlider(
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = Color(0.45f, 0.5f, 1f),
) {
    var widthPx by remember { mutableIntStateOf(1) }
    val thumb = 22.dp
    val density = LocalDensity.current
    val fraction = ((value - range.start) / (range.endInclusive - range.start)).coerceIn(0f, 1f)
    val currentOnChange by rememberUpdatedState(onChange)

    fun update(x: Float) {
        val f = (x / widthPx.coerceAtLeast(1)).coerceIn(0f, 1f)
        currentOnChange(range.start + f * (range.endInclusive - range.start))
    }

    Box(
        modifier
            .height(thumb)
            .onSizeChanged { widthPx = it.width }
            .pointerInput(range) { detectTapGestures { update(it.x) } }
            .pointerInput(range) {
                detectDragGestures(onDragStart = { update(it.x) }) { change, _ -> update(change.position.x) }
            },
        contentAlignment = Alignment.CenterStart,
    ) {
        Box(Modifier.fillMaxWidth().height(4.dp).clip(CircleShape).background(ink().copy(alpha = 0.18f)))
        Box(Modifier.fillMaxWidth(fraction).height(4.dp).clip(CircleShape).background(tint))
        val thumbX = with(density) { (widthPx * fraction).toDp() - thumb / 2 }
        Box(Modifier.offset(x = thumbX).size(thumb).clip(CircleShape).background(ink()))
    }
}

/** Row of selectable chips that scrolls sideways. */
@Composable
internal fun ChipRow(
    options: List<String>,
    selected: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        options.forEachIndexed { i, name ->
            val on = i == selected
            Box(
                Modifier
                    .clip(RoundedCornerShape(50))
                    .background(if (on) ink() else ink().copy(alpha = 0.12f))
                    .clickable { onSelect(i) }
                    .padding(horizontal = 14.dp, vertical = 8.dp),
            ) {
                Txt(name, 13f, if (on) inkInverse() else ink(), FontWeight.Medium)
            }
        }
    }
}

/** Label with a tap-to-toggle switch. */
@Composable
internal fun LabeledToggle(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Txt(label, 13f, ink().copy(alpha = 0.8f))
        Box(
            Modifier
                .width(46.dp)
                .height(28.dp)
                .clip(CircleShape)
                .background(if (checked) Color(0.3f, 0.8f, 0.45f) else ink().copy(alpha = 0.2f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                ) { onChange(!checked) },
            contentAlignment = if (checked) Alignment.CenterEnd else Alignment.CenterStart,
        ) {
            Box(Modifier.padding(3.dp).size(22.dp).clip(CircleShape).background(ink()))
        }
    }
}
