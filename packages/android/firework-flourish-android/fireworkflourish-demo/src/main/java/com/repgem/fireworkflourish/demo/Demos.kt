//
//  Demos.kt
//  FireworkFlourishDemo
//
//  Author: ismnoiet
//  Minimum supported: Android 7.0 (API 24)
//
//  The nine demos. Each one fills the stage that `DemoSection` gives it.
//
package com.repgem.fireworkflourish.demo

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.repgem.fireworkflourish.FireworkFlourish
import com.repgem.fireworkflourish.FireworkPalette
import com.repgem.fireworkflourish.FireworkStyle
import com.repgem.fireworkflourish.fireworkFlourish
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val indigo = Color(0.35f, 0.34f, 0.84f)
private val pinkTint = Color(1f, 0.25f, 0.55f)

// MARK: - 1. Anniversary (continuous)

@Composable
internal fun AnniversaryDemo() {
    Box(
        Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .height(110.dp)
            .clip(glassShape)
            .background(glassFill())
            .border(0.75.dp, ink().copy(alpha = 0.18f), glassShape),
    ) {
        Column(Modifier.align(Alignment.CenterStart).padding(horizontal = 24.dp)) {
            Txt("Anniversary · Alex & Sam", 12f, ink().copy(alpha = 0.55f), FontWeight.Medium)
            Txt("5 years today", 34f, ink(), FontWeight.Bold)
        }
        FireworkFlourish(FireworkStyle.romance)
    }
}

// MARK: - 2. Scoreboard (one-shot per goal)

@Composable
internal fun ScoreboardDemo() {
    var home by remember { mutableIntStateOf(1) }
    var away by remember { mutableIntStateOf(1) }
    val haptics = LocalHapticFeedback.current

    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Row(
            Modifier
                .fillMaxWidth()
                .clip(glassShape)
                .background(glassFill())
                .border(0.75.dp, glassLine(), glassShape)
                .fireworkFlourish(trigger = home, duration = 1.8, style = FireworkStyle.neonPop)
                .fireworkFlourish(trigger = away, duration = 1.8, style = FireworkStyle.neonPop)
                .padding(vertical = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Team("HOME", home)
            Txt("–", 26f, ink().copy(alpha = 0.4f))
            Team("AWAY", away)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            PillButton("Home scores", pinkTint) { home += 1; haptics.performHapticFeedback(HapticFeedbackType.LongPress) }
            PillButton("Away scores", pinkTint) { away += 1; haptics.performHapticFeedback(HapticFeedbackType.LongPress) }
        }
    }
}

@Composable
private fun RowScope.Team(name: String, score: Int) {
    Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
        Txt(name, 12f, ink().copy(alpha = 0.5f), FontWeight.SemiBold)
        Txt("$score", 52f, ink(), FontWeight.Black)
    }
}

// MARK: - 3. Achievement toast

@Composable
internal fun AchievementToastDemo() {
    var showing by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current

    Box(Modifier.fillMaxSize()) {
        PillButton("Unlock achievement", Color(1f, 0.58f, 0.1f), Modifier.align(Alignment.Center)) {
            scope.launch {
                showing = true
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                delay(3500)
                showing = false
            }
        }
        AnimatedVisibility(
            visible = showing,
            modifier = Modifier.align(Alignment.TopCenter),
            enter = slideInVertically { -it } + fadeIn(),
            exit = slideOutVertically { -it } + fadeOut(),
        ) {
            Box(
                Modifier
                    .padding(start = 16.dp, end = 16.dp, top = 12.dp)
                    .fillMaxWidth()
                    .height(72.dp)
                    .clip(CircleShape)
                    .background(glassFill())
                    .border(0.75.dp, Color(1f, 0.85f, 0.2f, 0.4f), CircleShape),
            ) {
                Row(
                    Modifier.align(Alignment.CenterStart).padding(horizontal = 18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Txt("🏆", 28f)
                    Column {
                        Txt("Achievement unlocked", 11f, ink().copy(alpha = 0.55f), FontWeight.Medium)
                        Txt("First 100 sales", 20f, ink(), FontWeight.Bold)
                    }
                }
                FireworkFlourish(FireworkStyle.milestone)
            }
        }
    }
}

// MARK: - 4. New Year countdown (3 → 0, then a finale)

@Composable
internal fun CountdownDemo() {
    var count by remember { mutableStateOf<Int?>(null) }
    var fire by remember { mutableIntStateOf(0) }
    var running by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current

    val c = count
    val label = when {
        c == null -> "2027"
        c == 0 -> "Happy New Year!"
        else -> "$c"
    }

    Column(
        Modifier
            .fillMaxWidth()
            .height(300.dp)
            .fireworkFlourish(trigger = fire, duration = 7.0, style = FireworkStyle.newYear),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Txt(label, if (c == 0) 34f else 80f, ink(), FontWeight.Black)
        Spacer(Modifier.height(16.dp))
        PillButton("Start countdown", indigo, Modifier.alpha(if (running) 0f else 1f), enabled = !running) {   // hidden until the year is back
            running = true
            scope.launch {
                for (n in 3 downTo 1) {
                    count = n
                    delay(400)
                }
                count = 0
                fire += 1
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                delay(8000)
                count = null
                running = false
            }
        }
    }
}

// MARK: - 5. Calendar today sparkle

@Composable
internal fun CalendarSparkleDemo() {
    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Txt("March", 26f, ink(), FontWeight.Bold)
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            (1..31).chunked(7).forEach { week ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    week.forEach { day -> DayCell(day, Modifier.weight(1f)) }
                    repeat(7 - week.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
    }
}

@Composable
private fun DayCell(day: Int, modifier: Modifier) {
    val isToday = day == 13
    Box(
        modifier
            .aspectRatio(1f)
            .clip(CircleShape)
            .background(if (isToday) indigo.copy(alpha = 0.6f) else ink().copy(alpha = 0.05f))
            .then(if (isToday) Modifier.border(1.dp, ink().copy(alpha = 0.5f), CircleShape) else Modifier),
        contentAlignment = Alignment.Center,
    ) {
        if (isToday) FireworkFlourish(FireworkStyle.sparkle)
        Txt("$day", 15f, ink(), if (isToday) FontWeight.Bold else FontWeight.Normal)
    }
}

// MARK: - 6. Style lab

@Composable
internal fun StyleLabDemo() {
    val presets = FireworkStyle.all
    val palettes = FireworkPalette.all

    var presetIndex by remember { mutableIntStateOf(0) }
    var paletteIndex by remember { mutableIntStateOf(0) }
    var interval by remember { mutableFloatStateOf(FireworkStyle.card.interval.toFloat()) }
    var particles by remember { mutableFloatStateOf(FireworkStyle.card.particles.toFloat()) }
    var radius by remember { mutableFloatStateOf(FireworkStyle.card.maxRadius.value) }
    var gravity by remember { mutableFloatStateOf(FireworkStyle.card.gravity.value) }
    var life by remember { mutableFloatStateOf(FireworkStyle.card.burstLife.toFloat()) }
    var rockets by remember { mutableStateOf(true) }

    val style = presets[presetIndex].second.copy(
        interval = interval.toDouble(),
        particles = particles.toInt(),
        maxRadius = radius.dp,
        gravity = gravity.dp,
        burstLife = life.toDouble(),
        showRockets = rockets,
        palettes = palettes[paletteIndex].second,
    )

    fun load(index: Int) {
        val s = presets[index].second
        presetIndex = index
        interval = s.interval.toFloat()
        particles = s.particles.toFloat()
        radius = s.maxRadius.value
        gravity = s.gravity.value
        life = s.burstLife.toFloat()
        rockets = s.showRockets
    }

    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(240.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Color.Black.copy(alpha = 0.25f)),
        ) {
            key(presetIndex, paletteIndex) { FireworkFlourish(style) }   // restart on big changes
        }

        Txt("Preset", 13f, ink().copy(alpha = 0.6f))
        ChipRow(presets.map { it.first }, presetIndex, onSelect = { load(it) })
        Txt("Palette", 13f, ink().copy(alpha = 0.6f))
        ChipRow(palettes.map { it.first }, paletteIndex, onSelect = { paletteIndex = it })

        LabeledSlider("Interval", interval, 0.05f..1.2f, { "%.2fs".format(it) }) { interval = it }
        LabeledSlider("Particles", particles, 8f..140f, { "%.0f".format(it) }) { particles = it }
        LabeledSlider("Radius", radius, 8f..100f, { "%.0fdp".format(it) }) { radius = it }
        LabeledSlider("Gravity", gravity, -25f..35f, { "%.0f".format(it) }) { gravity = it }
        LabeledSlider("Fade time", life, 0.8f..4f, { "%.1fs".format(it) }) { life = it }
        LabeledToggle("Rockets", rockets) { rockets = it }
    }
}

// MARK: - 7. Like button

@Composable
internal fun LikeButtonDemo() {
    var liked by remember { mutableStateOf(false) }
    var bursts by remember { mutableIntStateOf(0) }
    val haptics = LocalHapticFeedback.current
    val scale by animateFloatAsState(
        targetValue = if (liked) 1.15f else 1f,
        animationSpec = spring(dampingRatio = 0.4f, stiffness = Spring.StiffnessMedium),
        label = "heartScale",
    )

    Column(
        Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            Modifier
                .size(160.dp)
                .fireworkFlourish(trigger = bursts, duration = 0.3, style = FireworkStyle.like)
                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {
                    liked = !liked
                    if (liked) {
                        bursts += 1
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    }
                },
            contentAlignment = Alignment.Center,
        ) {
            Txt(
                if (liked) "♥" else "♡",
                64f,
                if (liked) pinkTint else ink(),
                modifier = Modifier.graphicsLayer { scaleX = scale; scaleY = scale },
            )
        }
        Txt(if (liked) "Liked" else "Tap to like", 13f, ink().copy(alpha = 0.6f))
    }
}

// MARK: - 8. Level up

@Composable
internal fun LevelUpDemo() {
    var xp by remember { mutableIntStateOf(60) }
    var level by remember { mutableIntStateOf(4) }
    var levelUps by remember { mutableIntStateOf(0) }
    val haptics = LocalHapticFeedback.current
    val progress by animateFloatAsState(xp / 100f, label = "xp")

    Column(
        Modifier.padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .clip(glassShape)
                .background(glassFill())
                .border(0.75.dp, glassLine(), glassShape)
                .fireworkFlourish(trigger = levelUps, duration = 2.2, style = FireworkStyle.milestone)
                .padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Txt("Explorer", 12f, ink().copy(alpha = 0.5f), FontWeight.Medium)
            Txt("Level $level", 34f, ink(), FontWeight.Bold)
            ProgressBar(progress, Color(1f, 0.85f, 0.2f))
            Txt("$xp / 100 XP", 13f, ink().copy(alpha = 0.6f))
        }
        PillButton("+25 XP", indigo) {
            xp += 25
            if (xp >= 100) {
                xp -= 100
                level += 1
                levelUps += 1
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
            }
        }
    }
}

// MARK: - 9. Progress ring

@Composable
internal fun ProgressRingDemo() {
    var progress by remember { mutableFloatStateOf(0.7f) }
    var fire by remember { mutableIntStateOf(0) }
    val reached = progress >= 1f
    LaunchedEffect(reached) { if (reached) fire += 1 }

    Column(
        Modifier.fillMaxWidth().padding(bottom = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        Box(
            Modifier
                .size(252.dp)
                .fireworkFlourish(trigger = fire, duration = 2.2, style = FireworkStyle.pastelBloom),
            contentAlignment = Alignment.Center,
        ) {
            val tint = if (reached) Color(0.3f, 0.85f, 0.45f) else Color(0.2f, 0.8f, 0.95f)
            val track = ink().copy(alpha = 0.12f)
            Canvas(Modifier.size(180.dp)) {
                val stroke = 14.dp.toPx()
                val inset = Offset(stroke / 2f, stroke / 2f)
                val arc = Size(size.width - stroke, size.height - stroke)
                drawArc(
                    color = track, startAngle = 0f, sweepAngle = 360f,
                    useCenter = false, topLeft = inset, size = arc, style = Stroke(stroke),
                )
                drawArc(
                    color = tint, startAngle = -90f, sweepAngle = 360f * progress,
                    useCenter = false, topLeft = inset, size = arc,
                    style = Stroke(stroke, cap = StrokeCap.Round),
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Txt("${(progress * 100).toInt()}%", 40f, ink(), FontWeight.Bold)
                Txt(if (reached) "Goal reached!" else "of \$10,000", 13f, ink().copy(alpha = 0.6f))
            }
        }
        SimpleSlider(progress, 0f..1f, { progress = it }, Modifier.fillMaxWidth().padding(horizontal = 32.dp), tint = Color(0.2f, 0.8f, 0.95f))
    }
}
