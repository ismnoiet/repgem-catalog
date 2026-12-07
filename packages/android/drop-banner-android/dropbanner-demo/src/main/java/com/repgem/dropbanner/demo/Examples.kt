//
//  Examples.kt
//  DropBannerDemo
//
//  Author: ismnoiet
//  Minimum supported: Android 7.0 (API 24)
//
//  Six real-world banners on one screen. Tap a button to drop one in, tap it again (or the X, or swipe up)
//  to close it, and tap a different one to swap.
//
//  Every example is a full-width banner joined to the top edge (pinned): the screen slides down to make room.
//    Region, Success, Error             the standard layout (icon, title, message, button)
//    everything else                    custom content: a different layout in each
//
package com.repgem.dropbanner.demo

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.repgem.dropbanner.DropBannerHost
import com.repgem.dropbanner.rememberDropBannerState

/**
 * The showcase screen: six example banners inside the shared demo frame.
 * [dark] forces dark (true) or light (false).
 */
@Composable
fun DropBannerExamples(modifier: Modifier = Modifier, dark: Boolean = true, onBack: (() -> Unit)? = null) {
    val state = rememberDropBannerState()
    var active by remember { mutableStateOf<DropBannerExample?>(null) }
    val ink = if (dark) Color.White else Color(0xFF1A1A1A)
    val inkInverse = if (dark) Color.Black else Color.White

    // the banner closed itself (X, swipe, timer): un-highlight its button
    LaunchedEffect(state.item) { if (state.item == null) active = null }

    DropBannerHost(state, modifier, darkTheme = dark) {
        DemoScreen(
            title = "Drop Banner",
            background = if (dark) Color(0xFF080A0D) else Color(0xFFF2F2F2),
            titleColor = ink,
            onBack = onBack,
        ) {
            Column(Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                DropBannerExample.entries.chunked(2).forEach { row ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        row.forEach { example ->
                            val on = active == example
                            Box(
                                Modifier.weight(1f).height(46.dp).clip(CircleShape)
                                    .background(if (on) ink else ink.copy(alpha = 0.12f))
                                    .clickable(role = Role.Button) {
                                        if (on) {
                                            state.dismiss()
                                        } else {
                                            val item = example.makeItem(dark) { }
                                            active = example
                                            state.show(item)
                                        }
                                    },
                                contentAlignment = Alignment.Center,
                            ) {
                                T("${example.glyph}  ${example.label}", 15f, if (on) inkInverse else ink, FontWeight.SemiBold)
                            }
                        }
                    }
                }

            }
        }
    }
}

@Preview(widthDp = 390, heightDp = 844)
@Composable
private fun DropBannerExamplesPreview() = DropBannerExamples()
