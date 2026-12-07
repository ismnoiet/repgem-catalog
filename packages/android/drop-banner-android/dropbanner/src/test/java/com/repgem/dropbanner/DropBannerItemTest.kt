package com.repgem.dropbanner

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.time.Duration.Companion.seconds

class DropBannerItemTest {

    @Test
    fun everyItemHasItsOwnIdentity() {
        val a = DropBannerItem("Hello")
        val b = DropBannerItem("Hello")
        assertNotEquals(a.id, b.id)
    }

    @Test
    fun theShortcutDefaultsToAPinnedDismissibleSilentBanner() {
        val item = DropBannerItem("Hello")
        assertEquals(DropBannerPlacement.Pinned, item.placement)
        assertTrue(item.isDismissible)
        assertTrue(item.isRounded)
        assertNull(item.autoDismiss)
        assertNull(item.background)
        assertNull(item.contentColor)
        assertEquals(DropBannerHaptic.None, item.haptic)
    }

    @Test
    fun customContentKeepsItsSettings() {
        val item = DropBannerItem(
            placement = DropBannerPlacement.Floating, background = SolidColor(Color.Red), contentColor = Color.White,
            autoDismiss = 5.seconds, isDismissible = false, isRounded = false, haptic = DropBannerHaptic.Error,
        ) { }
        assertEquals(DropBannerPlacement.Floating, item.placement)
        assertEquals(5.seconds, item.autoDismiss)
        assertFalse(item.isDismissible)
        assertFalse(item.isRounded)
        assertEquals(DropBannerHaptic.Error, item.haptic)
        assertEquals(Color.White, item.contentColor)
    }

    @Test
    fun aNewTimerMakesANewBannerWithTheSameSettings() {
        val item = DropBannerItem("Hello", placement = DropBannerPlacement.Floating, contentColor = Color.White)
        val timed = item.withAutoDismiss(4.seconds)
        assertNotEquals(item.id, timed.id)
        assertEquals(4.seconds, timed.autoDismiss)
        assertEquals(DropBannerPlacement.Floating, timed.placement)
    }

    @Test
    fun theContextDerivesItsSecondaryInkFromTheContentColor() {
        val banner = DropBannerContext(Color.White) {}
        // A colour keeps its opacity in 8 bits (1/255 steps), so allow for that rounding.
        assertEquals(0.65f, banner.secondary.alpha, 0.005f)
        assertEquals(0.12f, banner.chip.alpha, 0.005f)
        assertEquals(Color.White.red, banner.chip.red, 0.001f)
    }

    @Test
    fun theDefaultLookFollowsTheTheme() {
        assertEquals(Color.White, DropBannerDefaults.background(false))
        assertEquals(Color.Black, DropBannerDefaults.contentColor(false))
        assertEquals(Color.White, DropBannerDefaults.contentColor(true))
    }

    @Test
    fun theActionClosesTheBannerUnlessToldNotTo() {
        assertTrue(DropBannerAction("Go") {}.dismisses)
        assertFalse(DropBannerAction("Go", dismisses = false) {}.dismisses)
    }

    @Test
    fun closingFromTheBannerClearsItAndTellsTheApp() {
        val state = DropBannerState()
        var told = 0
        val item = DropBannerItem("Hello", onDismiss = { told++ })
        state.show(item)
        state.close(item.id + 999) // some other banner: ignored
        assertEquals(item.id, state.item?.id)
        state.close(item.id)
        assertNull(state.item)
        assertEquals(1, told)
    }

    @Test
    fun dismissingFromTheStateDoesNotTellTheApp() {
        val state = DropBannerState()
        var told = 0
        state.show(DropBannerItem("Hello", onDismiss = { told++ }))
        state.dismiss()
        assertNull(state.item)
        assertEquals(0, told)
    }
}
