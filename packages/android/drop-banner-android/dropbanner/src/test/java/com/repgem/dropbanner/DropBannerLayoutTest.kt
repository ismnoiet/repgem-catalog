package com.repgem.dropbanner

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DropBannerLayoutTest {
    private val eps = 0.001f
    private val L = DropBannerLayout

    @Test
    fun aPinnedBannerIsFullyAboveTheScreenWhenHiddenAndInPlaceWhenShown() {
        assertEquals(120f, L.hidden(0f, 120f), eps)
        assertEquals(60f, L.hidden(0.5f, 120f), eps)
        assertEquals(0f, L.hidden(1f, 120f), eps)
    }

    @Test
    fun theScreenIsPushedByTheBannersWholeHeight() {
        // the banner covers the status bar, and the status bar inset is consumed by the same amount
        assertEquals(0f, L.pushPadding(0f, 180f), eps)
        assertEquals(90f, L.pushPadding(0.5f, 180f), eps)
        assertEquals(180f, L.pushPadding(1f, 180f), eps)
    }

    @Test
    fun aFloatingBannerStartsFullyAboveTheScreenAndSettlesAtZero() {
        assertEquals(0f, L.floatingOffset(1f, 100f, 59f, 4f), eps)
        assertTrue(L.floatingOffset(0f, 100f, 59f, 4f) <= -(100f + 59f))
    }

    @Test
    fun aSwipeScrubsTheShowAnimationBackwards() {
        // a banner 180 tall travels 180: swiping up 90 takes it halfway back
        assertEquals(0.5f, L.scrubbed(1f, -90f, 180f), eps)
        // the banner follows the finger one to one
        assertEquals(45f, L.hidden(L.scrubbed(1f, -45f, 180f), 180f), eps)
        // past the end it stays hidden, and a pull down never goes past fully shown
        assertEquals(0f, L.scrubbed(0.1f, -400f, 180f), eps)
        assertEquals(1f, L.scrubbed(1f, 30f, 180f), eps)
    }

    @Test
    fun aFloatingCardTravelsFurtherThanAPinnedOne() {
        assertEquals(100f, L.travel(false, 100f, 59f, 4f), eps)
        assertEquals(163f, L.travel(true, 100f, 59f, 4f), eps)
    }

    @Test
    fun aSwipeDismissesOnDistanceOrOnSpeed() {
        assertTrue(L.shouldDismiss(-60f, 0f))
        assertTrue(L.shouldDismiss(-10f, -900f))
        assertFalse(L.shouldDismiss(-20f, -100f))
        assertFalse(L.shouldDismiss(80f, 400f))
    }

    @Test
    fun reduceMotionDropsTheScale() {
        assertEquals(0.96f, L.floatingScale(0f, false), eps)
        assertEquals(1f, L.floatingScale(1f, false), eps)
        assertEquals(1f, L.floatingScale(0f, true), eps)
    }

    @Test
    fun aPinnedBannerFadesOutAsItReachesTheStatusBar() {
        assertEquals(1f, L.pinnedAlpha(1f, 180f, 59f, 40f), eps)
        assertEquals(0f, L.pinnedAlpha(59f / 180f, 180f, 59f, 40f), eps) // only the status bar area left
        assertEquals(0f, L.pinnedAlpha(0f, 180f, 59f, 40f), eps)
        val mid = L.pinnedAlpha(79f / 180f, 180f, 59f, 40f)
        assertTrue(mid > 0f && mid < 1f)
    }

    @Test
    fun theFadeIsTheSameGoingInAndComingOut() {
        // alpha depends only on progress, so a close is exactly a show played backwards
        var last = -1f
        for (step in 0..20) {
            val a = L.pinnedAlpha(step / 20f, 180f, 59f, 40f)
            assertTrue(a >= last - 0.0001f)
            last = a
        }
    }

    @Test
    fun aFloatingCardFadesAsItLeavesAndIsSolidWhenShown() {
        assertEquals(1f, L.floatingAlpha(1f, 100f, 59f, 4f, 40f), eps)
        assertEquals(0f, L.floatingAlpha(0f, 100f, 59f, 4f, 40f), eps)
    }

    @Test
    fun theAnimationScaleOfZeroMeansReducedMotion() {
        assertTrue(L.isMotionReduced(0f))
        assertFalse(L.isMotionReduced(1f))
        assertFalse(L.isMotionReduced(0.5f))
    }

    @Test
    fun showAndHideTakeAFixedTimeAndASwapIsQuicker() {
        assertEquals(400, L.ShowMillis)
        assertEquals(400, L.HideMillis)
        assertTrue(L.SwapMillis < L.HideMillis)
    }
}
