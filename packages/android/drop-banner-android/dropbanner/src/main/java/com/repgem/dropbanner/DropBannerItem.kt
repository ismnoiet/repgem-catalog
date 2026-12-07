//
//  DropBannerItem.kt
//
//  Author: ismnoiet
//  Minimum supported: Android 7.0 (API 24)
//
//  What to show. A banner is a placement, a background and *any* composable you build. The banner brings
//  no colours of its own: you give it a background (any brush) and the colour of what is drawn on it, and
//  build your content on top. For the common icon, title and message layout there is a shortcut.
//
//      state.show(DropBannerItem("Not available in your region", message = "You can still browse markets.",
//                                icon = "🌍", badge = "FR", action = DropBannerAction("Learn more") { showInfo() }))
//
//      state.show(DropBannerItem(placement = DropBannerPlacement.Floating, background = SolidColor(Color(0xFF1E2A4A)),
//                                contentColor = Color.White, autoDismiss = 6.seconds) { banner ->
//          UploadProgress(onCancel = banner.dismiss)           // any composable you like
//      })
//
package com.repgem.dropbanner

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import java.util.concurrent.atomic.AtomicLong
import kotlin.time.Duration

/** Where the banner sits. */
enum class DropBannerPlacement {
    /** Full width, joined to the top edge and behind the status bar. Your screen slides down to make room. */
    Pinned,
    /** A rounded card below the status bar, over your screen. Your screen stays where it is. */
    Floating,
}

/** A button shown by the standard banner layout. */
class DropBannerAction(
    val title: String,
    /** True (the default) closes the banner after the handler runs. */
    val dismisses: Boolean = true,
    val handler: () -> Unit,
)

/** Handed to the content of a banner so it can pick its ink and close the banner. */
class DropBannerContext(
    /** The colour for text and icons on the banner's background: the [DropBannerItem.contentColor] you gave, or the default. */
    val contentColor: Color,
    /** Closes the banner, with the usual animation. */
    val dismiss: () -> Unit,
) {
    /** For messages and other secondary text. */
    val secondary: Color get() = contentColor.copy(alpha = 0.65f)

    /** A soft fill for buttons, pills and tags. */
    val chip: Color get() = contentColor.copy(alpha = 0.12f)
}

/** What a banner looks like when you give it no colours: white with black ink, or charcoal with white ink in a dark theme. */
object DropBannerDefaults {
    fun background(darkTheme: Boolean): Color = if (darkTheme) Color(0xFF242424) else Color.White
    fun contentColor(darkTheme: Boolean): Color = if (darkTheme) Color.White else Color.Black
}

@Stable
class DropBannerItem(
    val placement: DropBannerPlacement = DropBannerPlacement.Pinned,
    /** What the banner is painted with: any brush (use [androidx.compose.ui.graphics.SolidColor] for a flat colour). Null uses [DropBannerDefaults]. */
    val background: Brush? = null,
    /** The colour of text and icons on the background (see [DropBannerContext.contentColor]). Null uses [DropBannerDefaults]. Light ink also makes a pinned banner keep the status bar icons light. */
    val contentColor: Color? = null,
    /** Time before the banner closes by itself. Null keeps it until it is dismissed. */
    val autoDismiss: Duration? = null,
    /** Shows the close button and allows swiping up. Default true. */
    val isDismissible: Boolean = true,
    /** Rounded corners (a pinned banner rounds its bottom corners). Default true; turn it off for square edges. */
    val isRounded: Boolean = true,
    /** The tap felt on arrival. Default none. */
    val haptic: DropBannerHaptic = DropBannerHaptic.None,
    /** Called when the user (or the timer) closes the banner. Not called when you dismiss from the state yourself. */
    val onDismiss: (() -> Unit)? = null,
    val content: @Composable (DropBannerContext) -> Unit,
) {
    internal val id: Long = counter.incrementAndGet()

    /** The same banner with another timer (it counts as a new banner). */
    fun withAutoDismiss(duration: Duration?) =
        DropBannerItem(placement, background, contentColor, duration, isDismissible, isRounded, haptic, onDismiss, content)

    /** The same banner with square or rounded corners (it counts as a new banner). */
    fun withRounded(rounded: Boolean) =
        DropBannerItem(placement, background, contentColor, autoDismiss, isDismissible, rounded, haptic, onDismiss, content)

    private companion object {
        val counter = AtomicLong()
    }
}

/**
 * The standard layout: an optional icon, a title, an optional badge and message, and one optional button.
 * [icon] is a glyph or emoji; for any other icon build the content yourself with [DropBannerContent].
 */
fun DropBannerItem(
    title: String,
    message: String? = null,
    icon: String? = null,
    badge: String? = null,
    action: DropBannerAction? = null,
    /** The colour of the icon. Null uses the content colour. */
    accent: Color? = null,
    placement: DropBannerPlacement = DropBannerPlacement.Pinned,
    background: Brush? = null,
    contentColor: Color? = null,
    autoDismiss: Duration? = null,
    isDismissible: Boolean = true,
    isRounded: Boolean = true,
    haptic: DropBannerHaptic = DropBannerHaptic.None,
    onDismiss: (() -> Unit)? = null,
): DropBannerItem = DropBannerItem(
    placement = placement, background = background, contentColor = contentColor, autoDismiss = autoDismiss,
    isDismissible = isDismissible, isRounded = isRounded, haptic = haptic, onDismiss = onDismiss,
) { banner ->
    DropBannerContent(title, banner, message = message, icon = icon, badge = badge, action = action, accent = accent)
}
