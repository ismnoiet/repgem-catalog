//
//  DropBannerLayout.kt
//
//  Author: ismnoiet
//  Minimum supported: Android 7.0 (API 24)
//
//  The numbers behind the motion, kept apart from the composables so they are easy to read and test.
//  One value, `progress` (0 = hidden above the screen, 1 = fully shown), drives everything.
//  The iOS package uses the same numbers in points.
//
package com.repgem.dropbanner

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.ui.unit.dp
import kotlin.math.max
import kotlin.math.min

internal object DropBannerLayout {
    // Timing (milliseconds)
    const val ShowMillis = 400
    const val HideMillis = 400
    /** Replacing one banner with another: the old one leaves faster. */
    const val SwapMillis = 250
    const val ReducedMillis = 200

    // Shape
    val PinnedCorner = 24.dp
    val FloatingCorner = 28.dp
    val FloatingSide = 14.dp
    val FloatingGap = 4.dp
    val ContentPadding = 18.dp
    /** Room kept free on the trailing side for the close button. */
    val CloseSlot = 22.dp

    // Swipe up to dismiss (dp, dp per second)
    const val DismissDistance = 40f
    const val DismissVelocity = 600f

    /** How far a banner travels between hidden (progress 0) and shown (progress 1), in px. */
    fun travel(floating: Boolean, height: Float, safeTop: Float, gap: Float): Float =
        if (floating) height + safeTop + gap else height

    /**
     * The finger scrubs the show animation backwards: a drag up by [delta] takes progress down by
     * `delta / travel`, so the banner follows the finger exactly and the screen, fade and scale move with it.
     * A pull downwards never takes it past fully shown.
     */
    fun scrubbed(progress: Float, delta: Float, travel: Float): Float =
        if (travel <= 0f) progress else max(0f, min(1f, progress + delta / travel))

    fun shouldDismiss(translationDp: Float, velocityDp: Float): Boolean =
        translationDp < -DismissDistance || velocityDp < -DismissVelocity

    /** How far above its resting place the banner sits. */
    fun hidden(progress: Float, height: Float): Float = (1f - progress) * height

    /**
     * How far the screen is pushed down by a pinned banner. The banner covers the status bar too, so this is
     * the banner's whole height; the status bar inset the screen already has is consumed by the same amount.
     */
    fun pushPadding(progress: Float, height: Float): Float = height * progress

    /** A floating banner starts fully above the screen and settles at zero. */
    fun floatingOffset(progress: Float, height: Float, safeTop: Float, gap: Float): Float =
        -(1f - progress) * (height + safeTop + gap)

    fun floatingScale(progress: Float, reduceMotion: Boolean): Float =
        if (reduceMotion) 1f else 0.96f + 0.04f * progress

    /** How much of the banner must still show below the status bar before it starts to fade (dp). */
    val EdgeFade = 40.dp

    /**
     * Alpha for the part of a banner still visible below the status bar: 1 while there is plenty of it,
     * easing to 0 as the last of it slides away. The end of a swipe (or a hide) dissolves instead of a
     * thin strip popping out of sight. [visible] and [zone] are in the same unit (px).
     */
    fun edgeAlpha(visible: Float, zone: Float): Float {
        val t = max(0f, min(1f, visible / zone))
        return t * t * (3f - 2f * t)
    }

    /** A pinned banner covers the status bar, so only the part below it counts as visible. */
    fun pinnedAlpha(progress: Float, height: Float, safeTop: Float, zone: Float): Float =
        edgeAlpha(height * progress - safeTop, zone)

    /** A floating card is visible below the status bar line for as long as its bottom edge is under it. */
    fun floatingAlpha(progress: Float, height: Float, safeTop: Float, gap: Float, zone: Float): Float =
        edgeAlpha(gap + height - (1f - progress) * (height + safeTop + gap), zone)

    /** The system animation scale is 0 ("Remove animations"). */
    fun isMotionReduced(animatorScale: Float): Boolean = animatorScale == 0f

    private val Settle = CubicBezierEasing(0.2f, 0.8f, 0.2f, 1f)
    /** Closing starts moving at once and eases to a stop out of sight, so it feels responsive. */
    private val Leave = CubicBezierEasing(0.3f, 0.55f, 0.3f, 1f)

    fun showSpec(reduceMotion: Boolean): AnimationSpec<Float> =
        if (reduceMotion) tween(ReducedMillis) else tween(ShowMillis, easing = Settle)

    fun hideSpec(reduceMotion: Boolean): AnimationSpec<Float> =
        if (reduceMotion) tween(ReducedMillis, easing = FastOutSlowInEasing) else tween(HideMillis, easing = Leave)

    /** After a swipe the banner is already moving, so it carries on: a quick ease-out over the distance left. */
    fun releaseSpec(progress: Float, reduceMotion: Boolean): AnimationSpec<Float> =
        tween(if (reduceMotion) ReducedMillis else max(150, (HideMillis * progress).toInt()), easing = LinearOutSlowInEasing)

    fun swapSpec(reduceMotion: Boolean): AnimationSpec<Float> =
        tween(if (reduceMotion) ReducedMillis else SwapMillis, easing = FastOutSlowInEasing)
}
