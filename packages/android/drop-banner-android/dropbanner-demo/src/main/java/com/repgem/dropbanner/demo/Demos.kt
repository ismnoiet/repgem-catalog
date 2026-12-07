//
//  Demos.kt
//  DropBannerDemo
//
//  Author: ismnoiet
//  Minimum supported: Android 7.0 (API 24)
//
//  Six example banners, all of the full-width "drop down" kind (pinned: joined to the top edge, the screen
//  slides down). Three use the standard layout (icon, title, message, button) and three are fully custom composables
//  with very different shapes: a choice card, an undo bar and a thin reconnecting strip. All names, amounts and
//  files are fictional. Icons are emoji. The colours come from DemoTones.kt: the library itself has none,
//  so you can paint a banner however you like.
//
package com.repgem.dropbanner.demo

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.repgem.dropbanner.DropBannerAction
import com.repgem.dropbanner.DropBannerContent
import com.repgem.dropbanner.DropBannerContext
import com.repgem.dropbanner.DropBannerHaptic
import com.repgem.dropbanner.DropBannerItem
import com.repgem.dropbanner.DropBannerPill
import com.repgem.dropbanner.DropBannerPlacement
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.seconds

enum class DropBannerExample(val label: String, val glyph: String) {
    Region("Region", "🌍"), Success("Success", "✅"), Error("Error", "📡"),
    Choice("Choice", "🔔"),
    Undo("Undo", "↩️"),
    Reconnect("Reconnect", "🔄");

    /** Builds the banner. [report] receives the name of whatever the user tapped. */
    internal fun makeItem(darkTheme: Boolean, report: (String) -> Unit): DropBannerItem = when (this) {
        Region -> demoItem(DemoTone.Light) { banner ->
            DropBannerContent(
                "Not available in your region", banner,
                message = "You can still browse markets.\nTrading, deposits and sign-in are off here.",
                icon = "🌍", badge = "FR", action = DropBannerAction("Learn more") { report("Learn more") },
            )
        }
        Success -> demoStandard(
            "You're all set", "Your account has been verified.\nTrading and deposits are now enabled.",
            "✅", DropBannerAction("Start trading") { report("Start trading") }, DemoTone.Success,
        )
        Error -> demoStandard(
            "Connection lost", "We couldn't reach the server.\nCheck your connection and try again.",
            "📡", DropBannerAction("Retry") { report("Retry") }, DemoTone.Error,
        )
        Choice -> demoItem(DemoTone.Automatic) { banner -> ChoiceBanner(banner, report) }
        Undo -> demoItem(DemoTone.Automatic, autoDismiss = 5.seconds, isDismissible = false) { banner ->
            UndoBanner(banner, DemoTone.Automatic.accent) { report("Undo") }
        }
        Reconnect -> {
            val tone = DemoTone.warning(darkTheme)
            demoItem(tone, autoDismiss = 8.seconds, isDismissible = false) { banner ->
                ReconnectBanner(banner, tone.accent) { report("Retry now") }
            }
        }
    }
}

/** Seconds since the banner appeared, updated every frame. */
@Composable
private fun rememberElapsed(): State<Float> = produceState(0f) {
    val start = withFrameNanos { it }
    while (true) withFrameNanos { value = (it - start) / 1_000_000_000f }
}

// region Custom content

@Composable
private fun ChoiceBanner(banner: DropBannerContext, report: (String) -> Unit) {
    // the "Allow" button swaps roles: ink as its fill, and the opposite shade for its text
    val onInk = if (banner.contentColor.luminance() > 0.5f) Color.Black else Color.White
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            T("🔔", 26f, Color(0xFFFFCC00))
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                T("Turn on notifications?", 14f, banner.contentColor, FontWeight.SemiBold)
                T("Get alerts for price moves and order fills.", 12f, banner.secondary)
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            choice("Not now", banner.chip, banner.contentColor, Modifier.weight(1f)) { report("Not now"); banner.dismiss() }
            choice("Allow", banner.contentColor, onInk, Modifier.weight(1f)) { report("Allow"); banner.dismiss() }
        }
    }
}

@Composable
private fun choice(title: String, fill: Color, ink: Color, modifier: Modifier, onClick: () -> Unit) {
    Box(
        modifier.height(38.dp).clip(CircleShape).background(fill).clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) { T(title, 14f, ink, FontWeight.SemiBold) }
}

/** One line and one word: the smallest useful banner. */
@Composable
private fun UndoBanner(banner: DropBannerContext, accent: Color, onUndo: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        T("🗄️", 16f, banner.secondary)
        T("Conversation archived", 14f, banner.contentColor, FontWeight.Medium, modifier = Modifier.weight(1f))
        T(
            "Undo", 14f, accent, FontWeight.Bold,
            modifier = Modifier.clickable(role = Role.Button) { onUndo(); banner.dismiss() }.padding(horizontal = 6.dp, vertical = 4.dp),
        )
    }
}

/** A thin status strip: a spinner, one line and a small button. */
@Composable
private fun ReconnectBanner(banner: DropBannerContext, accent: Color, onRetry: () -> Unit) {
    val elapsed by rememberElapsed()
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Canvas(Modifier.size(18.dp)) {
            val w = 2.5.dp.toPx()
            drawArc(
                accent, startAngle = elapsed * 360f, sweepAngle = 270f, useCenter = false,
                topLeft = Offset(w / 2, w / 2), size = Size(size.width - w, size.height - w),
                style = Stroke(w, cap = StrokeCap.Round),
            )
        }
        T("Reconnecting…", 13f, banner.contentColor, FontWeight.SemiBold, modifier = Modifier.weight(1f))
        DropBannerPill("Retry now", banner) { onRetry(); banner.dismiss() }
    }
}

// endregion
