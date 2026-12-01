//
//  DemoSupport.kt
//  ZoomSliderDemo
//
//  Author: ismnoiet
//  Minimum supported: Android 7.0 (API 24)
//
//  Shared pieces for the dark and light demo screens (plain Compose foundation, no Material).
//
package com.repgem.zoomslider.demo

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.repgem.zoomslider.ZoomLabels
import com.repgem.zoomslider.ZoomSlider
import com.repgem.zoomslider.ZoomSliderStyle
import com.repgem.zoomslider.ZoomTiming

/** Colors for one demo theme. */
internal class DemoTheme(val dark: Boolean) {
    val page = if (dark) Color(0.07f, 0.07f, 0.07f) else Color(0.96f, 0.96f, 0.97f)
    val card = if (dark) Color(0.11f, 0.11f, 0.11f) else Color.White
    val ink = if (dark) Color(0.96f, 0.96f, 0.96f) else Color(0.10f, 0.11f, 0.14f)
    val subtle = if (dark) Color.White.copy(alpha = 0.45f) else Color(0.45f, 0.47f, 0.52f)
    val hairline = if (dark) Color.White.copy(alpha = 0.08f) else Color.Black.copy(alpha = 0.06f)
    val chip = if (dark) Color.White.copy(alpha = 0.10f) else Color.Black.copy(alpha = 0.06f)
    val buttonText = if (dark) Color(0.10f, 0.10f, 0.10f) else Color.White
    val style = if (dark) ZoomSliderStyle.paper else ZoomSliderStyle.ink
}

/** Text with a size in sp and tabular digits. */
@Composable
internal fun Txt(
    text: String,
    size: Float,
    color: Color,
    weight: FontWeight = FontWeight.Normal,
    modifier: Modifier = Modifier,
) {
    BasicText(
        text = text,
        modifier = modifier,
        style = TextStyle(
            fontSize = size.sp,
            color = color,
            fontWeight = weight,
            fontFeatureSettings = "tnum",
        ),
    )
}

/** Click with a quick press fade instead of a ripple. */
internal fun Modifier.tappable(onClick: () -> Unit): Modifier = composed {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val alpha by animateFloatAsState(if (pressed) 0.6f else 1f, tween(100), label = "tap")
    this
        .graphicsLayer { this.alpha = alpha }
        .clickable(interactionSource = source, indication = null, onClick = onClick)
}

@Composable
internal fun DemoSection(title: String, theme: DemoTheme, content: @Composable () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Txt(title, 12f, theme.subtle, FontWeight.Medium)
        content()
    }
}

@Composable
internal fun DemoCard(theme: DemoTheme, content: @Composable () -> Unit) {
    val shape = RoundedCornerShape(26.dp)
    Column(
        Modifier
            .width(340.dp)
            .shadow(if (theme.dark) 0.dp else 6.dp, shape, clip = false, ambientColor = Color.Black.copy(alpha = 0.06f), spotColor = Color.Black.copy(alpha = 0.06f))
            .background(theme.card, shape)
            .border(1.dp, theme.hairline, shape)
            .padding(vertical = 20.dp),
    ) { content() }
}

@Composable
internal fun HapticsToggle(theme: DemoTheme, on: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Txt("Haptics", 14f, theme.ink, FontWeight.Medium, Modifier.weight(1f))
        Box(
            Modifier
                .width(46.dp).height(28.dp)
                .background(if (on) theme.ink else theme.chip, CircleShape)
                .tappable { onChange(!on) }
                .padding(3.dp),
            contentAlignment = if (on) Alignment.CenterEnd else Alignment.CenterStart,
        ) {
            Box(Modifier.size(22.dp).background(if (on) theme.buttonText else theme.subtle, CircleShape))
        }
    }
}

/** A titled slider inside a card, with its own state and a live readout. */
@Composable
internal fun UnitDemo(
    title: String,
    theme: DemoTheme,
    initial: Int,
    bounds: IntRange,
    step: Int,
    majorEvery: Int,
    unit: String,
    haptics: Boolean,
    compact: (Int) -> String,
    full: (Int) -> String,
    style: ZoomSliderStyle? = null,
    timing: ZoomTiming = ZoomTiming(),
) {
    var value by remember { mutableIntStateOf(initial) }
    DemoCard(theme) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 26.dp), verticalAlignment = Alignment.CenterVertically) {
            Txt(title, 13f, theme.ink, FontWeight.Medium, Modifier.weight(1f))
            Txt("${full(value)} $unit", 12f, theme.subtle)
        }
        ZoomSlider(
            value = value,
            onValueChange = { value = it },
            modifier = Modifier.fillMaxWidth().padding(horizontal = 26.dp).padding(top = 6.dp),
            bounds = bounds,
            step = step,
            majorEvery = majorEvery,
            unit = unit,
            style = style ?: theme.style,
            timing = timing,
            haptics = haptics,
            accessibilityName = title,
            compactLabel = compact,
            fullLabel = full,
        )
    }
}

/** Preset chips that drive the slider from code: the pill glides to the chosen value. */
@Composable
internal fun PresetsCard(theme: DemoTheme, haptics: Boolean) {
    var steps by remember { mutableIntStateOf(8000) }
    DemoCard(theme) {
        Row(Modifier.padding(horizontal = 26.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            for (p in listOf(4000, 8000, 12000, 16000)) {
                val selected = steps == p
                Box(
                    Modifier
                        .height(30.dp)
                        .background(if (selected) theme.ink else theme.chip, CircleShape)
                        .tappable { steps = p }
                        .padding(horizontal = 14.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Txt(ZoomLabels.compact(p), 12f, if (selected) theme.buttonText else theme.ink, FontWeight.Medium)
                }
            }
        }
        ZoomSlider(
            value = steps,
            onValueChange = { steps = it },
            modifier = Modifier.fillMaxWidth().padding(horizontal = 26.dp).padding(top = 6.dp),
            style = theme.style,
            haptics = haptics,
            accessibilityName = "Daily step goal",
        )
    }
}

/** Label formatters for the demo units. Integer maths only, so they match the iOS demo exactly. */
internal object DemoLabels {
    fun degrees(v: Int): String = "$v°"

    /** 450 minutes -> "7.5h" (compact), "7h 30m" (full). */
    fun hoursCompact(minutes: Int): String {
        val h = minutes / 60
        val r = minutes % 60
        return if (r == 0) "${h}h" else "$h.${r * 10 / 60}h"
    }

    fun hoursFull(minutes: Int): String {
        val h = minutes / 60
        val r = minutes % 60
        return if (r == 0) "${h}h" else "${h}h ${r}m"
    }

    fun dollarsCompact(v: Int): String = "$" + ZoomLabels.compact(v)
    fun dollarsFull(v: Int): String = "$" + ZoomLabels.grouped(v)
}

/** Everything the dark and light showcases have in common. */
@Composable
internal fun ExampleStack(theme: DemoTheme) {
    var haptics by remember { mutableStateOf(true) }
    Column(
        Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(30.dp),
    ) {
        HapticsToggle(theme, haptics) { haptics = it }

        DemoSection("Daily step goal · press and drag", theme) {
            StepGoalCard(theme, haptics)
        }

        DemoSection("Same slider, other units", theme) {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                UnitDemo(
                    "Volume", theme, 64, bounds = 0..100, step = 1, majorEvery = 10, unit = "%", haptics = haptics,
                    compact = { "$it%" }, full = { it.toString() },
                )
                UnitDemo(
                    "Thermostat", theme, 21, bounds = 10..32, step = 1, majorEvery = 5, unit = "°C", haptics = haptics,
                    compact = DemoLabels::degrees, full = { it.toString() },
                )
                UnitDemo(
                    "Sleep goal", theme, 450, bounds = 240..720, step = 15, majorEvery = 4, unit = "hours", haptics = haptics,
                    compact = DemoLabels::hoursCompact, full = DemoLabels::hoursFull,
                )
                UnitDemo(
                    "Budget", theme, 1500, bounds = 0..10000, step = 250, majorEvery = 4, unit = "/ month", haptics = haptics,
                    compact = DemoLabels::dollarsCompact, full = DemoLabels::dollarsFull,
                )
            }
        }

        DemoSection("Drive it from code", theme) {
            PresetsCard(theme, haptics)
        }

        DemoSection("Your colors", theme) {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                UnitDemo(
                    "Blue", theme, 6000, bounds = 2000..16000, step = 250, majorEvery = 4, unit = "steps", haptics = haptics,
                    compact = ZoomLabels::compact, full = ZoomLabels::grouped, style = ZoomSliderStyle.accent(Color(0.04f, 0.52f, 1f)),
                )
                UnitDemo(
                    "Green", theme, 9000, bounds = 2000..16000, step = 250, majorEvery = 4, unit = "steps", haptics = haptics,
                    compact = ZoomLabels::compact, full = ZoomLabels::grouped, style = ZoomSliderStyle.accent(Color(0.20f, 0.78f, 0.35f)),
                )
                UnitDemo(
                    "Orange", theme, 12000, bounds = 2000..16000, step = 250, majorEvery = 4, unit = "steps", haptics = haptics,
                    compact = ZoomLabels::compact, full = ZoomLabels::grouped, style = ZoomSliderStyle.accent(Color(1f, 0.58f, 0f)),
                )
            }
        }

        DemoSection("Heavy springs", theme) {
            UnitDemo(
                "Slower timing", theme, 8000, bounds = 2000..16000, step = 250, majorEvery = 4, unit = "steps", haptics = haptics,
                compact = ZoomLabels::compact, full = ZoomLabels::grouped, timing = ZoomTiming(open = 0.6, close = 0.55, follow = 0.28),
            )
        }
        Spacer(Modifier.height(8.dp))
    }
}
