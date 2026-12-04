//
//  DropBannerLayoutTests.swift
//  DropBannerTests
//
//  Author: ismnoiet
//
import XCTest
import SwiftUI
@testable import DropBanner

final class DropBannerLayoutTests: XCTestCase {
    private typealias L = DropBannerLayout

    func testAPinnedBannerIsFullyAboveTheScreenWhenHiddenAndInPlaceWhenShown() {
        XCTAssertEqual(L.hidden(progress: 0, height: 120), 120, accuracy: 0.001)
        XCTAssertEqual(L.hidden(progress: 0.5, height: 120), 60, accuracy: 0.001)
        XCTAssertEqual(L.hidden(progress: 1, height: 120), 0, accuracy: 0.001)
    }

    func testTheScreenOnlyMovesOnceTheBannerIsTallerThanTheStatusBar() {
        // the banner covers the status bar, which the screen already leaves room for
        XCTAssertEqual(L.pushInset(progress: 0, height: 180, safeTop: 59), 0, accuracy: 0.001)
        XCTAssertEqual(L.pushInset(progress: 0.2, height: 180, safeTop: 59), 0, accuracy: 0.001)
        XCTAssertEqual(L.pushInset(progress: 1, height: 180, safeTop: 59), 135, accuracy: 0.001)
    }

    func testTheScreenEndsUpBelowTheBannerWithAGap() {
        // status bar inset + extra inset = banner height + gap when fully shown
        let extra = L.pushInset(progress: 1, height: 180, safeTop: 59)
        XCTAssertEqual(59 + extra, 180 + L.pinnedGap, accuracy: 0.001)
    }

    func testAFloatingBannerStartsFullyAboveTheScreenAndSettlesAtZero() {
        XCTAssertEqual(L.floatingOffset(progress: 1, height: 100, safeTop: 59), 0, accuracy: 0.001)
        XCTAssertLessThanOrEqual(L.floatingOffset(progress: 0, height: 100, safeTop: 59), -(100 + 59))
    }

    func testASwipeScrubsTheShowAnimationBackwards() {
        // a banner 180 tall travels 180: swiping up 90 takes it halfway back
        XCTAssertEqual(L.scrubbed(base: 1, translation: -90, travel: 180), 0.5, accuracy: 0.001)
        // the banner follows the finger one to one
        let progress = L.scrubbed(base: 1, translation: -45, travel: 180)
        XCTAssertEqual(L.hidden(progress: progress, height: 180), 45, accuracy: 0.001)
        // past the end it stays hidden, and a pull down does nothing
        XCTAssertEqual(L.scrubbed(base: 1, translation: -400, travel: 180), 0, accuracy: 0.001)
        XCTAssertEqual(L.scrubbed(base: 1, translation: 30, travel: 180), 1, accuracy: 0.001)
        // starting mid-show carries on from there
        XCTAssertEqual(L.scrubbed(base: 0.6, translation: -36, travel: 180), 0.4, accuracy: 0.001)
    }

    func testAFloatingCardTravelsFurtherThanAPinnedOne() {
        XCTAssertEqual(L.travel(floating: false, height: 100, safeTop: 59), 100, accuracy: 0.001)
        XCTAssertEqual(L.travel(floating: true, height: 100, safeTop: 59), 100 + 59 + L.floatingGap, accuracy: 0.001)
    }

    func testASwipeDismissesOnDistanceOrOnSpeed() {
        XCTAssertTrue(L.shouldDismiss(translation: -60, predictedEnd: -60))
        XCTAssertTrue(L.shouldDismiss(translation: -10, predictedEnd: -200))
        XCTAssertFalse(L.shouldDismiss(translation: -20, predictedEnd: -50))
        XCTAssertFalse(L.shouldDismiss(translation: 80, predictedEnd: 200))
    }

    func testReduceMotionDropsTheScale() {
        XCTAssertEqual(L.floatingScale(progress: 0, reduceMotion: false), 0.96, accuracy: 0.001)
        XCTAssertEqual(L.floatingScale(progress: 1, reduceMotion: false), 1, accuracy: 0.001)
        XCTAssertEqual(L.floatingScale(progress: 0, reduceMotion: true), 1, accuracy: 0.001)
    }

    func testAPinnedBannerFadesOutAsItReachesTheStatusBar() {
        XCTAssertEqual(L.pinnedOpacity(progress: 1, height: 180, safeTop: 59), 1, accuracy: 0.001)
        // only the status bar area left (180 * p = 59): gone
        XCTAssertEqual(L.pinnedOpacity(progress: 59.0 / 180.0, height: 180, safeTop: 59), 0, accuracy: 0.001)
        XCTAssertEqual(L.pinnedOpacity(progress: 0, height: 180, safeTop: 59), 0, accuracy: 0.001)
        let mid = L.pinnedOpacity(progress: 79.0 / 180.0, height: 180, safeTop: 59)
        XCTAssertGreaterThan(mid, 0)
        XCTAssertLessThan(mid, 1)
    }

    func testTheFadeIsTheSameGoingInAndComingOut() {
        // opacity depends only on progress, so a close is exactly a show played backwards
        var last = -1.0
        for step in 0...20 {
            let o = L.pinnedOpacity(progress: CGFloat(step) / 20, height: 180, safeTop: 59)
            XCTAssertGreaterThanOrEqual(o, last - 0.0001)
            last = o
        }
    }

    func testAFloatingCardFadesAsItLeavesAndIsSolidWhenShown() {
        XCTAssertEqual(L.floatingOpacity(progress: 1, height: 100, safeTop: 59), 1, accuracy: 0.001)
        XCTAssertEqual(L.floatingOpacity(progress: 0, height: 100, safeTop: 59), 0, accuracy: 0.001)
    }

    func testShowAndHideTakeAFixedTimeAndASwapIsQuicker() {
        XCTAssertEqual(L.showDuration, 0.4, accuracy: 0.001)
        XCTAssertEqual(L.hideDuration, 0.4, accuracy: 0.001)
        XCTAssertLessThan(L.swapDuration, L.hideDuration)
    }
}
