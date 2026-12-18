//
//  PlaybackTests.swift
//  PixelGlowTests
//
//  Author: ismnoiet
//  Minimum supported: iOS 17
//

import XCTest
@testable import PixelGlow

final class PlaybackTests: XCTestCase {
    func testAutomaticHoldsStillOnReduceMotionOrLowPower() {
        XCTAssertFalse(PixelGlowPlayback.automatic.isStill(reduceMotion: false, lowPowerMode: false))
        XCTAssertTrue(PixelGlowPlayback.automatic.isStill(reduceMotion: true, lowPowerMode: false))
        XCTAssertTrue(PixelGlowPlayback.automatic.isStill(reduceMotion: false, lowPowerMode: true))
    }

    func testAlwaysAndStillIgnoreTheSystem() {
        XCTAssertFalse(PixelGlowPlayback.always.isStill(reduceMotion: true, lowPowerMode: true))
        XCTAssertTrue(PixelGlowPlayback.still.isStill(reduceMotion: false, lowPowerMode: false))
    }

    func testStillTimeIsInsideTheLoop() {
        XCTAssertGreaterThan(PixelGlowMotion.stillTime, 0)
        XCTAssertLessThan(PixelGlowMotion.stillTime, PixelGlowMotion.period)
    }
}
