//
//  ShapeTests.swift
//  PixelGlowTests
//
//  Author: ismnoiet
//
import SwiftUI
import XCTest
@testable import PixelGlow

final class ShapeTests: XCTestCase {
    func testShapeParameters() {
        XCTAssertEqual(PixelGlowShape.circle.parameters.kind, 1)
        XCTAssertEqual(PixelGlowShape.capsule.parameters.corner, 1)
        XCTAssertEqual(PixelGlowShape.tile.parameters.exponent, 6)
        XCTAssertEqual(PixelGlowShape.roundedRect(corner: 5).parameters.corner, 1)  // clamped
        XCTAssertEqual(PixelGlowShape.custom(AnyShape(Circle())).parameters.kind, 2)
    }

    func testRoundedRectExponentSoftensWithCorner() {
        let boxy = PixelGlowShape.roundedRect(corner: 0.1).parameters.exponent
        let round = PixelGlowShape.roundedRect(corner: 0.9).parameters.exponent
        XCTAssertGreaterThan(boxy, round)
    }
}
