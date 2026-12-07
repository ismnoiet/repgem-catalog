//
//  DropBanner.kt
//
//  Author: ismnoiet
//  Minimum supported: Android 7.0 (API 24)
//
//  A banner that drops in from the top of the screen. A *pinned* banner is full width, joined to the top
//  edge and behind the status bar, and your screen slides down to make room. A *floating* banner is a
//  rounded card that lands over your screen.
//  Everything is driven by one number (0 = hidden, 1 = shown), the banner is laid out once at its
//  natural height and only slides, so it stays smooth. With "Remove animations" on, the slide becomes a
//  short ease and the scale is dropped.
//
//      val banner = rememberDropBannerState()
//
//      DropBannerHost(banner) {
//          HomeScreen(onOffline = {
//              banner.show(DropBannerItem("Connection lost", message = "Check your connection.",
//                                         icon = "📡", placement = DropBannerPlacement.Floating,
//                                         background = SolidColor(Color.Red), contentColor = Color.White))
//          })
//      }
//
//  Call `show` with an item to show it, `dismiss` to hide it, or `show` again with another item to swap.
//  Content can be any composable: build it with DropBannerItem(placement, background, contentColor, autoDismiss, ...) { banner -> ... }.
//  Uses Compose foundation only.
//
package com.repgem.dropbanner

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.dismiss
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

private typealias L = DropBannerLayout

/** Holds the banner that is shown. Create it with [rememberDropBannerState] and pass it to [DropBannerHost]. */
@Stable
class DropBannerState {
    /** The banner being shown, or null. */
    var item: DropBannerItem? by mutableStateOf(null)
        private set

    /** Shows a banner. If one is open, it leaves first and this one drops in. */
    fun show(item: DropBannerItem) {
        this.item = item
    }

    /** Hides the banner. [DropBannerItem.onDismiss] is not called. */
    fun dismiss() {
        item = null
    }

    /** A close that came from the banner (X, swipe, timer, `dismiss()` in its content): hide it and tell the app. */
    internal fun close(id: Long) {
        val current = item ?: return
        if (current.id != id) return
        item = null
        current.onDismiss?.invoke()
    }
}

@Composable
fun rememberDropBannerState(): DropBannerState = remember { DropBannerState() }

/**
 * Shows banners from the top of [content].
 *
 * @param behindStatusBar Let a pinned banner sit behind the status bar, as on iOS. If your app is not drawing edge to
 *   edge, the host turns that on the first time a pinned banner shows and puts it back when the host leaves the
 *   screen (switching it back after every banner made the screen jump). Default true. Apps that already draw
 *   edge to edge are left alone.
 * @param adjustsStatusBar Keep the status bar readable on a pinned banner: dark icons on a light banner, light
 *   icons on a dark one. On by default; the icons go back to how they were when the banner leaves.
 * @param darkTheme Which theme the default banner look follows, for banners that give no background or content
 *   colour (see [DropBannerDefaults]). Defaults to the system setting; pass your app's own if it has a theme switch.
 */
@Composable
fun DropBannerHost(
    state: DropBannerState,
    modifier: Modifier = Modifier,
    adjustsStatusBar: Boolean = true,
    behindStatusBar: Boolean = true,
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val view = LocalView.current
    val density = LocalDensity.current
    val reduceMotion = rememberReduceMotion()
    val safeTopPx = WindowInsets.statusBars.union(WindowInsets.displayCutout).getTop(density)

    /** The banner being drawn. Lags behind `state.item` while the last one leaves. */
    var shown by remember { mutableStateOf<DropBannerItem?>(null) }
    val progress = remember { Animatable(0f) }
    /**
     * Opacity multiplier. Always 1, except with "Remove animations" on: then the banner does not slide at all,
     * it stays at its resting place and this fades it in and out.
     */
    val fade = remember { Animatable(1f) }
    /** The distance swiped so far, kept only when motion is reduced (nothing follows the finger then). */
    var reducedDrag by remember { mutableFloatStateOf(0f) }
    var heightPx by remember { mutableFloatStateOf(0f) }
    /** Progress while a swipe is going on: the finger scrubs the show animation backwards. */
    var dragProgress by remember { mutableFloatStateOf(1f) }
    val scope = rememberCoroutineScope()
    val gapPx = with(density) { L.FloatingGap.toPx() }
    fun travelPx(item: DropBannerItem) =
        L.travel(item.placement == DropBannerPlacement.Floating, heightPx, safeTopPx.toFloat(), gapPx)

    // The screen below a pinned banner is pushed down by its height. The insets are read at layout time,
    // so the push never recomposes anything.
    val push = remember {
        PushInsets {
            if (shown?.placement == DropBannerPlacement.Pinned) L.pushPadding(progress.value, heightPx).roundToInt() else 0
        }
    }

    LaunchedEffect(state.item?.id) {
        val target = state.item
        val current = shown
        if (target == null) {
            if (current != null) {
                if (reduceMotion) {
                    // no slide: fade out where it is, then the screen gives the room back at once
                    fade.animateTo(0f, L.hideSpec(true))
                    progress.snapTo(0f)
                    shown = null
                    fade.snapTo(1f)
                } else {
                    // fully shown: the show played backwards; already moving (a swipe): carry on from there
                    val spec = if (progress.value > 0.999f) L.hideSpec(false) else L.releaseSpec(progress.value, false)
                    progress.animateTo(0f, spec)
                    shown = null
                }
            }
        } else {
            if (current != null && current.id != target.id) {
                if (reduceMotion) fade.animateTo(0f, L.swapSpec(true)) else progress.animateTo(0f, L.swapSpec(false))
            }
            if (reduceMotion) fade.snapTo(0f)
            shown = target
            target.haptic.perform(view)
            androidx.compose.runtime.withFrameNanos { } // lay out once, so the height is known
            if (reduceMotion) {
                // no slide: it appears in its resting place, the screen makes room at once, and it fades in
                progress.snapTo(1f)
                fade.animateTo(1f, L.showSpec(true))
            } else {
                fade.snapTo(1f)
                progress.animateTo(1f, L.showSpec(false))
            }
        }
    }

    LaunchedEffect(shown?.id) {
        val current = shown ?: return@LaunchedEffect
        val wait = current.autoDismiss ?: return@LaunchedEffect
        delay(wait)
        state.close(current.id)
    }

    // A pinned banner reaches the top edge of the screen. If the window keeps the status bar out of the app's
    // area (no edge to edge), let the app draw behind it. This is switched on the first time a pinned banner
    // shows and kept until the host leaves the screen: switching it back after every banner made the whole
    // screen jump by the status bar's height each time.
    val pinnedShown = shown?.placement == DropBannerPlacement.Pinned
    val currentSafeTop by rememberUpdatedState(safeTopPx)
    val window = remember(view) { WindowTakeover(view.context.findActivity()?.window) }
    LaunchedEffect(pinnedShown, behindStatusBar) {
        // Decide with the window still as the app left it (the first time, before anything is changed).
        if (pinnedShown && behindStatusBar) window.takeOver(appDrawsBehind = currentSafeTop > 0)
    }
    DisposableEffect(window) { onDispose { window.restore() } }

    // Light icons on a dark pinned banner, dark icons on a light one; put back when it leaves.
    val iconsDark: Boolean? = shown
        ?.takeIf { adjustsStatusBar && it.placement == DropBannerPlacement.Pinned }
        ?.let { it.inkColor(darkTheme).luminance() < 0.5f } // dark ink means a light banner: dark icons
    DisposableEffect(iconsDark) {
        val activityWindow = view.context.findActivity()?.window
        val controller = if (iconsDark != null && activityWindow != null) WindowCompat.getInsetsController(activityWindow, view) else null
        val previous = controller?.isAppearanceLightStatusBars
        if (iconsDark != null) controller?.isAppearanceLightStatusBars = iconsDark
        onDispose { if (controller != null && previous != null) controller.isAppearanceLightStatusBars = previous }
    }

    Box(modifier.fillMaxSize()) {
        Box(Modifier.fillMaxSize().consumeWindowInsets(push).pushDown { push.getTop(density) }) { content() }

        shown?.let { item ->
            BannerLayer(
                item = item,
                progress = { progress.value },
                fade = { fade.value },
                heightPx = { heightPx },
                safeTop = with(density) { safeTopPx.toDp() },
                reduceMotion = reduceMotion,
                darkTheme = darkTheme,
                onHeight = { heightPx = it },
                onDragStart = { dragProgress = progress.value; reducedDrag = 0f },
                onDragDelta = { delta ->
                    if (reduceMotion) {
                        // nothing follows the finger when motion is reduced: the swipe is only a gesture to close
                        reducedDrag += delta
                    } else {
                        dragProgress = L.scrubbed(dragProgress, delta, travelPx(item))
                        scope.launch { progress.snapTo(dragProgress) }
                    }
                },
                onDragEnd = { velocity ->
                    val velocityDp = with(density) { velocity.toDp().value }
                    if (reduceMotion) {
                        if (L.shouldDismiss(with(density) { reducedDrag.toDp().value }, velocityDp)) state.close(item.id)
                    } else {
                        val upDp = with(density) { ((1f - dragProgress) * travelPx(item)).toDp().value }
                        if (L.shouldDismiss(-upDp, velocityDp)) {
                            state.close(item.id)
                        } else {
                            scope.launch { progress.animateTo(1f, spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessMediumLow)) }
                        }
                    }
                },
                onClose = { state.close(item.id) },
            )
        }
    }
}

@Composable
private fun BannerLayer(
    item: DropBannerItem,
    progress: () -> Float,
    fade: () -> Float,
    heightPx: () -> Float,
    safeTop: Dp,
    reduceMotion: Boolean,
    darkTheme: Boolean,
    onHeight: (Float) -> Unit,
    onDragStart: () -> Unit,
    onDragDelta: (Float) -> Unit,
    onDragEnd: (Float) -> Unit,
    onClose: () -> Unit,
) {
    val ink = item.inkColor(darkTheme)
    val floating = item.placement == DropBannerPlacement.Floating
    val density = LocalDensity.current
    val close by rememberUpdatedState(onClose)
    val context = remember(item.id, ink) { DropBannerContext(ink) { close() } }
    val shape = when {
        !item.isRounded -> RoundedCornerShape(0.dp)
        floating -> RoundedCornerShape(L.FloatingCorner)
        else -> RoundedCornerShape(bottomStart = L.PinnedCorner, bottomEnd = L.PinnedCorner)
    }
    val safeTopPx = with(density) { safeTop.toPx() }
    val gapPx = with(density) { L.FloatingGap.toPx() }
    val fadePx = with(density) { L.EdgeFade.toPx() }

    val draggable = rememberDraggableState { onDragDelta(it) }

    var outer = Modifier.fillMaxWidth().wrapContentHeight(Alignment.Top, unbounded = true) // natural height, whatever the room
    if (floating) {
        outer = outer.padding(top = safeTop + L.FloatingGap, start = L.FloatingSide, end = L.FloatingSide)
    }
    outer = outer.graphicsLayer {
        // The shadow lives on this layer, not on a Modifier.shadow() inside it: a shadow drawn by a child
        // ignores this layer's alpha, so it stayed at full strength as a dark box while the banner faded out.
        shadowElevation = (if (floating) 14.dp else 8.dp).toPx()
        this.shape = shape
        clip = false
        ambientShadowColor = Color.Black.copy(alpha = 0.3f)
        spotShadowColor = Color.Black.copy(alpha = 0.3f)
        val p = progress()
        if (floating) {
            translationY = L.floatingOffset(p, heightPx(), safeTopPx, gapPx)
            val s = L.floatingScale(p, reduceMotion)
            scaleX = s
            scaleY = s
            transformOrigin = TransformOrigin(0.5f, 0f)
            alpha = L.floatingAlpha(p, heightPx(), safeTopPx, gapPx, fadePx) * fade()
        } else {
            translationY = -L.hidden(p, heightPx())
            alpha = L.pinnedAlpha(p, heightPx(), safeTopPx, fadePx) * fade()
        }
    }
    if (item.isDismissible) {
        outer = outer.draggable(
            state = draggable,
            orientation = Orientation.Vertical,
            onDragStarted = { onDragStart() },
            onDragStopped = { velocity -> onDragEnd(velocity) },
        )
    }

    Box(outer) {
        Box(
            Modifier
                .onSizeChanged { onHeight(it.height.toFloat()) }
                // A hairline edge keeps the banner readable on any background, light or dark. (Its soft shadow
                // is set on the moving layer above, so it fades with the banner.)
                .background(item.background ?: SolidColor(DropBannerDefaults.background(darkTheme)), shape)
                .border(1.dp, ink.copy(alpha = 0.08f), shape)
                .padding(top = if (floating) 0.dp else safeTop)
                .semantics {
                    liveRegion = LiveRegionMode.Polite
                    if (item.isDismissible) dismiss { close(); true }
                },
        ) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = L.ContentPadding + (if (floating) 0.dp else 6.dp), vertical = L.ContentPadding)
                    .padding(end = if (item.isDismissible) L.CloseSlot else 0.dp),
            ) { item.content(context) }

            if (item.isDismissible) {
                CloseButton(
                    context,
                    Modifier.align(Alignment.TopEnd).padding(top = 10.dp, end = if (floating) 14.dp else 20.dp),
                ) { close() }
            }
        }
    }
}

/** The colour of the ink on this banner: its own, or the default for the theme. */
private fun DropBannerItem.inkColor(darkTheme: Boolean): Color = contentColor ?: DropBannerDefaults.contentColor(darkTheme)

/** A 26 dp round close button with a drawn X, so no icon library is needed. */
@Composable
private fun CloseButton(banner: DropBannerContext, modifier: Modifier, onClick: () -> Unit) {
    Canvas(
        modifier
            .size(26.dp)
            .clip(CircleShape)
            .background(banner.chip)
            .semantics { contentDescription = "Dismiss" }
            .clickable(role = Role.Button, onClick = onClick),
    ) {
        val c = center
        val r = 4.dp.toPx()
        val w = 1.8.dp.toPx()
        drawLine(banner.secondary, Offset(c.x - r, c.y - r), Offset(c.x + r, c.y + r), w, StrokeCap.Round)
        drawLine(banner.secondary, Offset(c.x - r, c.y + r), Offset(c.x + r, c.y - r), w, StrokeCap.Round)
    }
}

/** Insets whose top is read when the screen is laid out, so it can follow the animation without recomposing. */
private class PushInsets(private val top: () -> Int) : WindowInsets {
    override fun getLeft(density: Density, layoutDirection: LayoutDirection) = 0
    override fun getTop(density: Density) = top()
    override fun getRight(density: Density, layoutDirection: LayoutDirection) = 0
    override fun getBottom(density: Density) = 0
}

/** Moves the content down by [amount] pixels and makes it that much shorter, read at layout time. */
private fun Modifier.pushDown(amount: () -> Int): Modifier = layout { measurable, constraints ->
    val push = amount().coerceAtLeast(0)
    val inner = constraints.copy(
        minHeight = (constraints.minHeight - push).coerceAtLeast(0),
        maxHeight = if (constraints.hasBoundedHeight) (constraints.maxHeight - push).coerceAtLeast(0) else constraints.maxHeight,
    )
    val placeable = measurable.measure(inner)
    layout(placeable.width, placeable.height + push) { placeable.placeRelative(0, push) }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

/** Turns edge to edge on for an app that is not using it, and puts the window back as it was. */
private class WindowTakeover(private val window: android.view.Window?) {
    private var decided = false
    private var tookOver = false
    private var previousColor = 0

    fun takeOver(appDrawsBehind: Boolean) {
        val w = window ?: return
        if (decided) return
        decided = true
        if (appDrawsBehind) return // the app already does it: leave the window alone
        previousColor = w.statusBarColor
        WindowCompat.setDecorFitsSystemWindows(w, false)
        w.statusBarColor = android.graphics.Color.TRANSPARENT
        ViewCompat.requestApplyInsets(w.decorView)
        tookOver = true
    }

    fun restore() {
        val w = window ?: return
        if (!tookOver) return
        tookOver = false
        decided = false
        WindowCompat.setDecorFitsSystemWindows(w, true)
        w.statusBarColor = previousColor
        ViewCompat.requestApplyInsets(w.decorView)
    }
}
