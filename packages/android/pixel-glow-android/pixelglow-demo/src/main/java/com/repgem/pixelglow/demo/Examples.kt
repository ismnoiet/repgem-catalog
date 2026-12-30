//
//  PixelGlowExamples.kt
//  PixelGlowDemo
//
//  Author: ismnoiet
//  Minimum supported: Android 7.0 (API 24)
//
package com.repgem.pixelglow.demo

import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.ui.graphics.toArgb
import com.repgem.pixelglow.PixelGlowColors
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.text.BasicText
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.IntSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import com.repgem.pixelglow.LocalPixelGlowDarkTheme
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.repgem.pixelglow.PixelGlow
import com.repgem.pixelglow.PixelGlowMotion
import com.repgem.pixelglow.PixelGlowPlayback
import com.repgem.pixelglow.PixelGlowShape
import com.repgem.pixelglow.pixelGlowBackground
import com.repgem.pixelglow.pixelGlowLoading
import com.repgem.pixelglow.pixelGlowReveal
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.sin

/**
 * The demo: the classic tile, rewrite text and generate image, then a playground, on one scrolling
 * page. Pass `onBack` to show a back chevron (an app that opens the demo does).
 */
@Composable
fun PixelGlowExamples(dark: Boolean = true, onBack: (() -> Unit)? = null) {
    CompositionLocalProvider(LocalDemoDark provides dark, LocalPixelGlowDarkTheme provides dark) {
        DemoScreen("Pixel Glow", if (dark) Color.Black else Color.White, if (dark) Color.White else Color(0xFF1A1A1A), onBack = onBack) {
            ShowcaseExample()
        }
    }
}

// Colours for the demo, so the same examples read well on a dark or a light page.
private val LocalDemoDark = compositionLocalOf { true }
private val ink: Color @Composable get() = if (LocalDemoDark.current) Color.White else Color(0xFF1A1A1A)
private val page: Color @Composable get() = if (LocalDemoDark.current) Color.Black else Color.White
private val card: Color @Composable get() = if (LocalDemoDark.current) Color(0xFF1A1A1A) else Color(0xFFF2F2F2)
private val chip: Color @Composable get() = if (LocalDemoDark.current) Color(0xFF2A2A2A) else Color(0xFFE6E6E6)

/** Plain text, so the demo needs no material dependency. */
@Composable
private fun Text(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = ink,
    fontSize: TextUnit = 14.sp,
    fontWeight: FontWeight? = null,
) {
    BasicText(text, modifier, style = TextStyle(color = color, fontSize = fontSize, fontWeight = fontWeight))
}

/** A minimal slider, drawn by hand. */
@Composable
private fun Slider(value: Float, onChange: (Float) -> Unit, valueRange: ClosedFloatingPointRange<Float>, modifier: Modifier = Modifier) {
    var width by remember { mutableStateOf(1f) }
    val fraction = ((value - valueRange.start) / (valueRange.endInclusive - valueRange.start)).coerceIn(0f, 1f)
    fun set(x: Float) = onChange(valueRange.start + (x / width).coerceIn(0f, 1f) * (valueRange.endInclusive - valueRange.start))
    Box(
        modifier
            .height(32.dp)
            .onSizeChanged { width = it.width.toFloat().coerceAtLeast(1f) }
            .pointerInput(valueRange) { detectTapGestures { set(it.x) } }
            .pointerInput(valueRange) { detectHorizontalDragGestures { change, _ -> set(change.position.x) } },
        contentAlignment = Alignment.CenterStart,
    ) {
        Box(Modifier.fillMaxWidth().height(4.dp).clip(CircleShape).background(ink.copy(alpha = 0.25f)))
        Box(Modifier.fillMaxWidth(fraction).height(4.dp).clip(CircleShape).background(ink))
    }
}

// MARK: - Examples

/** Generating an image: old image blurs away, the glow runs and fully fades, then the new image develops. */
@Composable
private fun GenerateExample() {
    var image by remember { mutableStateOf<Int?>(null) }
    var revealed by remember { mutableStateOf(false) }
    var glow by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    val palettes = listOf(
        listOf(Color(0xFFFF9500), Color(0xFFFF2D55), Color(0xFFAF52DE)),
        listOf(Color(0xFF32ADE6), Color(0xFF007AFF), Color(0xFF5856D6)),
        listOf(Color(0xFF63E6BE), Color(0xFF00C7BE), Color(0xFF34C759)),
        listOf(Color(0xFFFFCC00), Color(0xFFFF9500), Color(0xFFFF3B30)),
    )

    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Box(
            Modifier
                .size(300.dp)
                .pixelGlowLoading(glow, PixelGlowShape.RoundedRect(0.19f)),
            contentAlignment = Alignment.Center,
        ) {
            Box(Modifier.fillMaxSize().clip(RoundedCornerShape(28.dp)).background(card))
            if (image == null && !busy) Text("Describe an image", color = ink.copy(alpha = 0.45f))
            image?.let { index ->
                Box(
                    Modifier
                        .fillMaxSize()
                        .pixelGlowReveal(revealed)
                        .clip(RoundedCornerShape(28.dp))
                        .background(Brush.linearGradient(palettes[index % palettes.size])),
                )
            }
        }
        Spacer(Modifier.height(28.dp))
        ActionButton("Generate", "Generating…", busy) {
            busy = true
            scope.launch {
                if (image != null) {                      // 1. previous image blurs away
                    revealed = false
                    delay(550)
                    image = null
                }
                glow = true                               // 2. the glow runs
                delay(2600)
                glow = false                              // 3. the glow starts fading; the image develops through it
                delay(120)
                image = (image ?: -1) + 1 + (0..2).random()   // 4. the new image develops
                delay(40)
                revealed = true
                busy = false
            }
        }
    }
}

/** The first screen: the everyday examples, then the playground, on one scrolling page. */
@Composable
private fun ShowcaseExample() {
    Column(Modifier.fillMaxWidth().background(page)) {
        SectionHeader("Classic", first = true)
        Box(Modifier.fillMaxWidth().padding(vertical = 8.dp), contentAlignment = Alignment.Center) { PixelGlow(Modifier.size(292.dp), PixelGlowShape.Tile) }
        SectionHeader("Rewrite text")
        Box(Modifier.fillMaxWidth().padding(vertical = 8.dp)) { RewriteExample() }
        SectionHeader("Generate image")
        Box(Modifier.fillMaxWidth().padding(vertical = 8.dp)) { GenerateExample() }
        SectionHeader("Playground")
        ScrubExample(embedded = true)
        Spacer(Modifier.height(32.dp))
    }
}

@Composable
private fun SectionHeader(title: String, first: Boolean = false) {
    Column {
        if (!first) Box(Modifier.fillMaxWidth().height(1.dp).background(ink.copy(alpha = 0.08f)))
        Text(
            title,
            color = ink.copy(alpha = 0.45f),
            fontSize = 13.sp,
            modifier = Modifier.padding(start = DemoLayout.side, end = DemoLayout.side, top = if (first) 4.dp else 18.dp, bottom = 4.dp),
        )
    }
}

/** Rewriting text: the card shimmers while the text changes. */
@Composable
private fun RewriteExample() {
    var text by remember { mutableStateOf("Our new update is faster, simpler and packed with improvements to how you work every day.") }
    var working by remember { mutableStateOf(false) }
    var glow by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val rewrites = listOf(
        "Shorter" to "Faster and simpler, every day.",
        "Friendlier" to "Good news! Everything's snappier, and your day just got easier.",
        "Formal" to "This release delivers improved performance and a streamlined workflow.",
    )
    Column(Modifier.fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Box(Modifier.fillMaxWidth().pixelGlowLoading(glow, PixelGlowShape.RoundedRect(0.35f))) {
            Text(
                text,
                fontSize = 20.sp,
                color = ink.copy(alpha = if (working) 0.35f else 1f),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 120.dp)
                    .clip(RoundedCornerShape(26.dp))
                    .background(card)
                    .padding(22.dp),
            )
        }
        Spacer(Modifier.height(22.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            rewrites.forEach { (label, replacement) ->
                Text(
                    label,
                    color = ink.copy(alpha = if (working) 0.4f else 1f),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(chip)
                        .clickable(enabled = !working) {
                            working = true
                            glow = true
                            scope.launch {
                                delay(1800)
                                glow = false                 // the glow starts fading; the text changes through it
                                delay(120)
                                text = replacement
                                working = false
                            }
                        }
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                )
            }
        }
    }
}

private enum class ShapeKind(val label: String) { Tile("Tile"), Rounded("Rounded"), Circle("Circle"), Capsule("Capsule"), Squircle("Squircle") }

/** A playground: change every option and copy the matching code. */
@Composable
private fun ScrubExample(embedded: Boolean = false) {
    var kind by remember { mutableStateOf(ShapeKind.Tile) }
    var corner by remember { mutableStateOf(0.3f) }
    var width by remember { mutableStateOf(240f) }
    var height by remember { mutableStateOf(240f) }
    var dots by remember { mutableStateOf(1f) }
    var speed by remember { mutableStateOf(1f) }
    var playback by remember { mutableStateOf(PixelGlowPlayback.Automatic) }
    var tint by remember { mutableStateOf<Color?>(null) }   // null = the default colours
    var playing by remember { mutableStateOf(false) }   // starts paused, so the glow is still until you press Play
    var time by remember { mutableStateOf(0.5f) }
    var copied by remember { mutableStateOf(false) }
    val clipboard = LocalClipboardManager.current
    val scope = rememberCoroutineScope()

    val shape = when (kind) {
        ShapeKind.Tile -> PixelGlowShape.Tile
        ShapeKind.Rounded -> PixelGlowShape.RoundedRect(corner)
        ShapeKind.Circle -> PixelGlowShape.Circle
        ShapeKind.Capsule -> PixelGlowShape.Capsule
        ShapeKind.Squircle -> PixelGlowShape.Squircle
    }
    val shapeCode = when (kind) {
        ShapeKind.Tile -> "PixelGlowShape.Tile"
        ShapeKind.Rounded -> "PixelGlowShape.RoundedRect(%.2ff)".format(corner)
        ShapeKind.Circle -> "PixelGlowShape.Circle"
        ShapeKind.Capsule -> "PixelGlowShape.Capsule"
        ShapeKind.Squircle -> "PixelGlowShape.Squircle"
    }
    val args = buildList {
        add("shape = $shapeCode")
        if (kotlin.math.abs(speed - 1f) > 0.01f) add("speed = %.1ff".format(speed))
        if (kotlin.math.abs(dots - 1f) > 0.01f) add("dotAmount = %.2ff".format(dots))
        if (playback == PixelGlowPlayback.Always) add("playback = PixelGlowPlayback.Always")
        if (playback == PixelGlowPlayback.Still) add("playback = PixelGlowPlayback.Still")
        if (!playing) add("frozenTime = %.2ff".format(time))
        tint?.let { add("colors = PixelGlowColors(dark = Color(0x%08X), light = Color(0x%08X))".format(it.toArgb().toLong() and 0xFFFFFFFFL, it.toArgb().toLong() and 0xFFFFFFFFL)) }
    }
    val glowColors = tint?.let { PixelGlowColors(dark = it, light = it) } ?: PixelGlowColors.Default
    val code = "PixelGlow(\n    Modifier.size(${width.toInt()}.dp, ${height.toInt()}.dp),\n" +
        args.joinToString(",\n") { "    $it" } + ",\n)"

    Column(
        (if (embedded) Modifier.fillMaxWidth() else Modifier.fillMaxSize().verticalScroll(rememberScrollState())).padding(horizontal = 24.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        Box(Modifier.fillMaxWidth().height(330.dp), contentAlignment = Alignment.Center) {
            PixelGlow(Modifier.size(width.dp, height.dp), shape, speed, dots, if (playing) null else time, colors = glowColors, playback = playback)
        }
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            Text(
                if (playing) "❚❚  Pause" else "▶  Play",
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(chip)
                    .clickable { playing = !playing }
                    .padding(horizontal = 26.dp, vertical = 12.dp),
            )
        }
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Colour", Modifier.width(64.dp), fontSize = 14.sp)
            Row(Modifier.weight(1f).horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            // A small palette that looks good on both a dark and a light page.
            listOf<Color?>(null, Color(0xFF5C9EFF), Color(0xFF40C7D9), Color(0xFF54D694), Color(0xFFFFB347), Color(0xFFFF786B), Color(0xFFFF6BAD), Color(0xFF9E80FF)).forEach { c ->
                val on = c == tint
                Box(
                    Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(c ?: ink.copy(alpha = 0.15f))
                        .border(if (on) 2.dp else 0.dp, ink, CircleShape)
                        .clickable { tint = c },
                    contentAlignment = Alignment.Center,
                ) { if (c == null) Text("A", fontSize = 12.sp) }
            }
            }
        }
        if (!playing) Control("Time", time, 0f..PixelGlowMotion.period, "%.2fs") { time = it }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ShapeKind.values().forEach { option ->
                val on = option == kind
                Text(
                    option.label,
                    color = if (on) page else ink,
                    fontSize = 13.sp,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(if (on) ink else chip)
                        .clickable { kind = option }
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                )
            }
        }
        if (kind == ShapeKind.Rounded) Control("Corner", corner, 0f..1f, "%.2f") { corner = it }
        Control("Width", width, 80f..320f, "%.0f") { width = it }
        Control("Height", height, 80f..320f, "%.0f") { height = it }
        Control("Dots", dots, 0f..1f, "%.2f") { dots = it }
        Control("Speed", speed, 0.2f..3f, "%.1f×") { speed = it }
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Motion", Modifier.width(64.dp), fontSize = 14.sp)
            listOf(PixelGlowPlayback.Automatic to "Automatic", PixelGlowPlayback.Always to "Always moves", PixelGlowPlayback.Still to "Hold still").forEach { (option, label) ->
                val on = option == playback
                Text(
                    label,
                    color = if (on) page else ink,
                    fontSize = 13.sp,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(if (on) ink else chip)
                        .clickable { playback = option }
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                )
            }
        }
        Text(
            "Hold still shows what people with animations off or Battery Saver on will see. Automatic follows the real system settings.",
            color = ink.copy(alpha = 0.55f),
            fontSize = 12.sp,
        )
        Text(
            code,
            color = ink.copy(alpha = 0.85f),
            fontSize = 12.sp,
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(ink.copy(alpha = 0.08f)).padding(14.dp),
        )
        Text(
            if (copied) "Copied" else "Copy code",
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.clickable {
                clipboard.setText(AnnotatedString(code))
                copied = true
                scope.launch { delay(1200); copied = false }
            },
        )
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun Control(title: String, value: Float, range: ClosedFloatingPointRange<Float>, format: String, onChange: (Float) -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(title, Modifier.width(64.dp), fontSize = 14.sp)
        Slider(value, onChange, range, Modifier.weight(1f))
        Text(format.format(value), Modifier.width(56.dp), color = ink.copy(alpha = 0.6f), fontSize = 13.sp)
    }
}

/** Shared button for the examples: a quiet pill, so it never competes with the effect. */
@Composable
private fun ActionButton(title: String, busyTitle: String, busy: Boolean, onClick: () -> Unit) {
    Text(
        if (busy) busyTitle else title,
        color = ink.copy(alpha = if (busy) 0.5f else 1f),
        fontSize = 15.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier
            .clip(CircleShape)
            .background(if (busy) card else chip)
            .clickable(enabled = !busy, onClick = onClick)
            .padding(horizontal = 26.dp, vertical = 12.dp),
    )
}
