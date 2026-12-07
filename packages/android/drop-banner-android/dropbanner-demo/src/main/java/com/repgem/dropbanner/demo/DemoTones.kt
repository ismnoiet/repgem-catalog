//
//  DemoTones.kt
//  DropBannerDemo
//
//  Author: ismnoiet
//  Minimum supported: Android 7.0 (API 24)
//
//  The colours used by the demo banners, and nothing more. The DropBanner library has no colours of its
//  own: a banner is just a container that takes a `background` and a `contentColor`, and you build whatever
//  you like on it. These looks are here to show how, so copy them, change them or ignore them and bring your own.
//
//  Inside a banner, draw text with `banner.contentColor` and `banner.secondary`, and soft fills with
//  `banner.chip`. They follow the banner's content colour, so one piece of content reads well on a light or a
//  dark background.
//
package com.repgem.dropbanner.demo

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import com.repgem.dropbanner.DropBannerAction
import com.repgem.dropbanner.DropBannerContext
import com.repgem.dropbanner.DropBannerHaptic
import com.repgem.dropbanner.DropBannerItem
import com.repgem.dropbanner.DropBannerPlacement
import kotlin.time.Duration

/** A look for a demo banner: what it is painted with, the colour of its ink, a highlight colour. */
internal class DemoTone(
    /** Null uses the library's default background for the theme. */
    val background: Brush?,
    /** Null uses the library's default ink for the theme. */
    val contentColor: Color?,
    val accent: Color,
    val haptic: DropBannerHaptic = DropBannerHaptic.None,
) {
    companion object {
        /** The library's own default: white with black ink, charcoal with white ink in a dark theme. */
        val Automatic = DemoTone(null, null, Color(0xFF1A73F2), DropBannerHaptic.Light)

        /** Soft mint with dark ink, in both themes. */
        val Success = DemoTone(SolidColor(Color(0xFFD9F5E3)), Color.Black, Color(0xFF1F9E59), DropBannerHaptic.Success)

        /** Red with white ink, in both themes. */
        val Error = DemoTone(SolidColor(Color(0xFFDB2B40)), Color.White, Color.White, DropBannerHaptic.Error)

        /** White with dark ink, in both themes. */
        val Light = DemoTone(SolidColor(Color.White), Color.Black, Color(0xFF1A59D9), DropBannerHaptic.Light)

        /** Soft amber in a light theme, charcoal in a dark one. A banner is made when it is shown, so pick by theme here. */
        fun warning(darkTheme: Boolean) = if (darkTheme) {
            DemoTone(SolidColor(Color(0xFF242424)), Color.White, Color(0xFFF28C00), DropBannerHaptic.Warning)
        } else {
            DemoTone(SolidColor(Color(0xFFFFF0C7)), Color.Black, Color(0xFFF28C00), DropBannerHaptic.Warning)
        }
    }
}

/** A pinned banner with the demo look [tone] and any content. */
internal fun demoItem(
    tone: DemoTone,
    autoDismiss: Duration? = null,
    isDismissible: Boolean = true,
    content: @androidx.compose.runtime.Composable (DropBannerContext) -> Unit,
) = DropBannerItem(
    placement = DropBannerPlacement.Pinned, background = tone.background, contentColor = tone.contentColor,
    autoDismiss = autoDismiss, isDismissible = isDismissible, haptic = tone.haptic, content = content,
)

/** A pinned banner with the standard layout and the demo look [tone]. */
internal fun demoStandard(
    title: String, message: String, icon: String, action: DropBannerAction, tone: DemoTone,
) = DropBannerItem(
    title, message = message, icon = icon, action = action, accent = tone.accent,
    placement = DropBannerPlacement.Pinned, background = tone.background, contentColor = tone.contentColor,
    haptic = tone.haptic,
)
