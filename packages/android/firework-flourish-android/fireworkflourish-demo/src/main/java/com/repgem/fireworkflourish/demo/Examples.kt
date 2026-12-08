//
//  Examples.kt
//  FireworkFlourishDemo
//
//  Author: ismnoiet
//  Minimum supported: Android 7.0 (API 24)
//
//  One long scrolling screen that shows the range of FireworkFlourish. Tap things, drag the sliders.
//
//    New Year countdown    3 → 0, then a full-stage finale
//    Anniversary card      continuous, romance palette (just watch)
//    Scoreboard goal       neon one-shot on whichever team scores
//    Achievement toast     slides in, celebrates inside the capsule, leaves
//    Calendar sparkle      quiet twinkle marking today's date
//    Style lab             every preset and palette with live sliders
//
package com.repgem.fireworkflourish.demo

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

/** The showcase screen. */
@Composable
fun FireworkFlourishExamples(modifier: Modifier = Modifier, dark: Boolean = true, onBack: (() -> Unit)? = null) {
    val th = if (dark) Theme.Dark else Theme.Light

    DemoScreen(
        title = "Firework Flourish",
        background = th.bg,
        titleColor = th.fg,
        modifier = modifier,
        onBack = onBack,
    ) {
        Column(
            Modifier.fillMaxWidth().padding(horizontal = DemoLayout.side).padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(28.dp),
        ) {
            DemoSection("Scoreboard goal", "Neon one-shot on whichever team scores.", th) {
                ScoreboardDemo()
            }
            DemoSection("Anniversary card", "Continuous romance palette, just watch.", th, backdrop = wine, lightBackdrop = blush) {
                AnniversaryDemo()
            }
            DemoSection("Achievement toast", "Slides in, celebrates inside the capsule, leaves.", th, height = 220.dp) {
                AchievementToastDemo()
            }
            DemoSection("New Year countdown", "3 → 0, then a full-stage finale.", th, backdrop = midnight, lightBackdrop = sky) {
                CountdownDemo()
            }
            DemoSection("Calendar today sparkle", "Quiet twinkle marking today's date.", th) {
                CalendarSparkleDemo()
            }
            DemoSection("Style lab", "Every preset and palette with live sliders. Tune your own look.", th) {
                StyleLabDemo()
            }
        }
    }
}

@Preview(widthDp = 390, heightDp = 844)
@Composable
private fun FireworkFlourishExamplesPreview() = FireworkFlourishExamples()
