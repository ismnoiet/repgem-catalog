//
//  StepGoalCard.kt
//  ZoomSliderDemo
//
//  Author: ismnoiet
//  Minimum supported: Android 7.0 (API 24); the blur needs API 31+ and is skipped below that.
//
//  The hero demo: an onboarding card. While you press the slider the rest of the card blurs and
//  dims, and the glow in the tile grid follows the value.
//
package com.repgem.zoomslider.demo

import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.repgem.zoomslider.ZoomSlider
import com.repgem.zoomslider.zoomSliderProgress
import java.util.Locale
import kotlin.math.ceil
import kotlin.math.exp

/** Step-goal numbers behind the caption ("About 6.3 km · 1 hr 25 min of walking"). */
internal object StepGoalMath {
    val bounds = 2000..16000
    const val step = 250

    fun km(steps: Int): String = String.format(Locale.US, "%.1f km", steps * 0.00076)

    /** About 100 steps a minute, rounded up to 5 minutes. */
    fun walking(steps: Int): String {
        val m = ceil(steps / 100.0 / 5.0).toInt() * 5
        val h = m / 60
        val r = m % 60
        return when {
            h == 0 -> "$r min"
            r == 0 -> "$h hr"
            else -> "$h hr $r min"
        }
    }
}

/** A grid of rounded tiles with a glow that slides left to right with the slider. */
@Composable
internal fun HeroGrid(pos: Float, dark: Boolean, modifier: Modifier = Modifier) {
    val green = Color(0.30f, 0.84f, 0.34f)
    val lime = Color(0.78f, 0.96f, 0.22f)
    val pale = if (dark) Color(0.16f, 0.21f, 0.16f) else Color(0.90f, 0.98f, 0.90f)
    val glow = lerp(green, lime, pos)
    Canvas(modifier) {
        val tile = 46.dp.toPx()
        val gap = 6.dp.toPx()
        val pitch = tile + gap
        val top = 28.dp.toPx()
        val w = size.width
        val h = size.height
        val cols = (w / pitch).toInt() + 2
        val rows = 4
        val x0 = (w - (cols * pitch - gap)) / 2f
        val glowX = 0.12f + 0.76f * pos
        for (r in 0 until rows) {
            for (c in 0 until cols) {
                val cx = (x0 + c * pitch + tile / 2f) / w
                val cy = (top + r * pitch + tile / 2f) / h
                val dx = (cx - glowX) / 0.30f
                val dy = (cy - 0.40f) / 0.45f
                val i = exp(-(dx * dx + dy * dy))
                val color = lerp(pale, glow, i).copy(alpha = 0.50f + 0.50f * i)
                val tl = Offset(x0 + c * pitch, top + r * pitch)
                val radius = CornerRadius(12.dp.toPx())
                drawRoundRect(color, tl, Size(tile, tile), radius)
                drawRoundRect(
                    Color.White.copy(alpha = if (dark) 0.10f else 0.65f), tl, Size(tile, tile), radius,
                    style = Stroke(1.2.dp.toPx()),
                )
            }
        }
    }
}

@Composable
internal fun StepGoalCard(theme: DemoTheme, haptics: Boolean = true) {
    var steps by remember { mutableIntStateOf(8000) }
    var active by remember { mutableStateOf(false) }

    val progress = zoomSliderProgress(steps, StepGoalMath.bounds, StepGoalMath.step)
    val glowPos by animateFloatAsState(progress, tween(220, easing = LinearOutSlowInEasing), label = "glow")

    val blurMs = if (active) 300 else 400
    val ease = if (active) LinearOutSlowInEasing else FastOutSlowInEasing
    val heroBlur: Dp by animateDpAsState(if (active) 16.dp else 0.dp, tween(blurMs, easing = ease), label = "heroBlur")
    val copyBlur: Dp by animateDpAsState(if (active) 10.dp else 0.dp, tween(blurMs, easing = ease), label = "copyBlur")
    val actionBlur: Dp by animateDpAsState(if (active) 7.dp else 0.dp, tween(blurMs, easing = ease), label = "actionBlur")
    val copyAlpha by animateFloatAsState(if (active) 0.7f else 1f, tween(blurMs, easing = ease), label = "copyAlpha")
    val actionAlpha by animateFloatAsState(if (active) 0.72f else 1f, tween(blurMs, easing = ease), label = "actionAlpha")

    val shape = RoundedCornerShape(28.dp)
    Column(
        Modifier
            .width(340.dp)
            .height(500.dp)
            .shadow(if (theme.dark) 0.dp else 12.dp, shape, clip = false, ambientColor = Color.Black.copy(alpha = 0.08f), spotColor = Color.Black.copy(alpha = 0.08f))
            .clip(shape)
            .background(theme.card)
            .border(1.dp, theme.hairline, shape),
    ) {
        // Hero
        Box(Modifier.fillMaxWidth().height(190.dp).blur(heroBlur)) {
            HeroGrid(
                glowPos, theme.dark,
                Modifier
                    .fillMaxSize()
                    .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                    .drawWithContent {
                        drawContent()
                        drawRect(
                            Brush.verticalGradient(0.55f to Color.Black, 1f to Color.Transparent),
                            blendMode = BlendMode.DstIn,
                        )
                    },
            )
            Row(
                Modifier.align(Alignment.TopCenter).padding(top = 12.dp),
                horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(4.dp),
            ) {
                for (i in 0 until 4) {
                    Box(
                        Modifier.size(14.dp, 2.dp)
                            .background(theme.ink.copy(alpha = if (i < 2) 0.85f else 0.14f), CircleShape),
                    )
                }
            }
        }

        // Copy
        Column(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 26.dp)
                .offset(y = (-22).dp)
                .blur(copyBlur)
                .alpha(copyAlpha),
            verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp),
        ) {
            Txt("Set a daily step goal", 20f, theme.ink, FontWeight.SemiBold)
            Txt("Pick a number you can reach most days. You can change it anytime in Settings.", 12.5f, theme.subtle)
        }

        // The slider stays sharp
        ZoomSlider(
            value = steps,
            onValueChange = { steps = it },
            modifier = Modifier.fillMaxWidth().padding(horizontal = 26.dp).offset(y = (-10).dp),
            bounds = StepGoalMath.bounds,
            step = StepGoalMath.step,
            style = theme.style,
            haptics = haptics,
            accessibilityName = "Daily step goal",
            onEditingChanged = { active = it },
        )

        Box(Modifier.fillMaxWidth().offset(y = (-22).dp), contentAlignment = Alignment.Center) {
            BasicText(
                buildAnnotatedString {
                    append("About ")
                    withStyle(SpanStyle(color = theme.ink)) { append(StepGoalMath.km(steps)) }
                    append(" · ${StepGoalMath.walking(steps)} of walking")
                },
                style = TextStyle(fontSize = 11.5.sp, color = theme.subtle, fontFeatureSettings = "tnum"),
            )
        }

        Box(Modifier.weight(1f))

        // Actions
        Column(
            Modifier
                .fillMaxWidth()
                .padding(start = 26.dp, end = 26.dp, bottom = 24.dp)
                .blur(actionBlur)
                .alpha(actionAlpha),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(14.dp),
        ) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .background(theme.ink, RoundedCornerShape(10.dp))
                    .tappable { },
                contentAlignment = Alignment.Center,
            ) { Txt("Continue", 13f, theme.buttonText, FontWeight.Medium) }
            Txt("Skip for now", 11.5f, theme.subtle)
        }
    }
}
