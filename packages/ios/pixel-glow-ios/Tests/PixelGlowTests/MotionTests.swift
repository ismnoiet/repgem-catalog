//
//  MotionTests.swift
//  PixelGlowTests
//
//  Author: ismnoiet
//
import XCTest
@testable import PixelGlow

final class MotionTests: XCTestCase {
    func testSweepsHaveThreeTracksOfTwelveValues() {
        XCTAssertEqual(PixelGlowMotion.sweeps(at: 0).count, 36)
    }

    func testAmplitudeStaysInUnitRange() {
        for step in 0..<200 {
            let time = Double(step) * PixelGlowMotion.period / 200
            let values = PixelGlowMotion.sweeps(at: time)
            for track in 0..<3 {
                let amplitude = values[track * 12 + 11]
                XCTAssertGreaterThanOrEqual(amplitude, 0)
                XCTAssertLessThanOrEqual(amplitude, 1)
            }
        }
    }

    func testMotionLoopsSeamlessly() {
        for time in stride(from: 0.0, to: PixelGlowMotion.period, by: 0.37) {
            let a = PixelGlowMotion.sweeps(at: time)
            let b = PixelGlowMotion.sweeps(at: time + PixelGlowMotion.period)
            for (x, y) in zip(a, b) { XCTAssertEqual(x, y, accuracy: 0.001) }
        }
    }

    func testAtLeastOneSweepIsVisibleAtAnyMoment() {
        // The three sweeps overlap in time, so the tile is rarely fully dark.
        var peak: Float = 0
        for step in 0..<100 {
            let values = PixelGlowMotion.sweeps(at: Double(step) * PixelGlowMotion.period / 100)
            peak = max(peak, (0..<3).map { values[$0 * 12 + 11] }.max() ?? 0)
        }
        XCTAssertGreaterThan(peak, 0.5)
    }
}
