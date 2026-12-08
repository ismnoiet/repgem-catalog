//
//  Stages.kt
//  FireworkFlourishDemo
//
//  Author: ismnoiet
//  Minimum supported: Android 7.0 (API 24)
//
//  Dark stages for the dark theme, pastel stages for the light one. On the light stages the fireworks
//  switch to normal blending and deeper colors, since additive light can't show on a light surface.
//
package com.repgem.fireworkflourish.demo

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.repgem.fireworkflourish.LocalFireworkLightBackground

private fun diagonal(top: Color, bottom: Color): Brush =
    Brush.linearGradient(
        colors = listOf(top, bottom),
        start = Offset(Float.POSITIVE_INFINITY, 0f),    // top trailing
        end = Offset(0f, Float.POSITIVE_INFINITY),      // bottom leading
    )

internal val night = diagonal(Color(0.17f, 0.16f, 0.18f), Color(0.05f, 0.05f, 0.06f))
internal val wine = diagonal(Color(0.30f, 0.10f, 0.25f), Color(0.08f, 0.05f, 0.12f))
internal val midnight = Brush.verticalGradient(listOf(Color(0.06f, 0.06f, 0.07f), Color(0.02f, 0.02f, 0.03f)))

/** Corner radius of the glass cards inside a stage. */
internal val glassShape = RoundedCornerShape(28.dp)

// Light stages, used when the page is light. Fireworks switch to a light-surface look there.
internal val day = diagonal(Color(0.90f, 0.90f, 0.99f), Color(0.97f, 0.96f, 1.00f))
internal val blush = diagonal(Color(0.99f, 0.88f, 0.92f), Color(1.00f, 0.96f, 0.97f))
internal val sky = Brush.verticalGradient(listOf(Color(0.84f, 0.91f, 1.00f), Color(0.95f, 0.97f, 1.00f)))

/** True inside a pastel stage: demo text and chrome use dark ink instead of white. */
internal val LocalStageLight = compositionLocalOf { false }

/** Text and chrome color for the current stage. */
@Composable
internal fun ink(): Color = if (LocalStageLight.current) Color(0.1f, 0.1f, 0.12f) else Color.White

/** Opposite of [ink], for text on an ink-colored chip. */
@Composable
internal fun inkInverse(): Color = if (LocalStageLight.current) Color.White else Color.Black

/** Frosted-glass look: a faint tint plus a hairline, over the stage. */
@Composable
internal fun glassFill(): Color = if (LocalStageLight.current) Color.White.copy(alpha = 0.78f) else Color.White.copy(alpha = 0.10f)

@Composable
internal fun glassLine(): Color = ink().copy(alpha = if (LocalStageLight.current) 0.08f else 0.15f)

/** Subtitle-style title + a rounded stage (dark by default, pastel on a light page) with its own backdrop. */
@Composable
internal fun DemoSection(
    title: String,
    note: String,
    th: Theme,
    modifier: Modifier = Modifier,
    backdrop: Brush = night,
    lightBackdrop: Brush = day,
    height: Dp? = null,
    content: @Composable () -> Unit,
) {
    Column(modifier.fillMaxWidth()) {
        // The title is shown in the subtitle style; `note` is kept for API compatibility but not shown.
        Txt(title, 13f, th.sub, modifier = Modifier.padding(start = 4.dp, end = 4.dp, bottom = 8.dp))
        Box(
            Modifier
                .fillMaxWidth()
                .then(if (height != null) Modifier.height(height) else Modifier)
                .then(if (th.light) Modifier.shadow(12.dp, RoundedCornerShape(24.dp), ambientColor = Color.Black.copy(alpha = 0.12f), spotColor = Color.Black.copy(alpha = 0.12f)) else Modifier)
                .clip(RoundedCornerShape(24.dp))
                .background(if (th.light) lightBackdrop else backdrop)
                .then(if (th.light) Modifier.border(0.75.dp, Color.Black.copy(alpha = 0.06f), RoundedCornerShape(24.dp)) else Modifier),
        ) {
            CompositionLocalProvider(
                LocalStageLight provides th.light,
                LocalFireworkLightBackground provides th.light,
            ) { content() }
        }
    }
}
