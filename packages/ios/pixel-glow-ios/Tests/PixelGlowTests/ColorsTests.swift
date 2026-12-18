//
//  ColorsTests.swift
//  PixelGlowTests
//
//  Author: ismnoiet
//

import SwiftUI
import XCTest
@testable import PixelGlow

final class ColorsTests: XCTestCase {
    func testDefaultsAreNeutralOnDarkAndBlueOnLight() {
        XCTAssertEqual(PixelGlowColors.default.dark, PixelGlowColors.defaultDark)
        XCTAssertEqual(PixelGlowColors.default.light, PixelGlowColors.defaultLight)
        XCTAssertNotEqual(PixelGlowColors.defaultDark, PixelGlowColors.defaultLight)
    }

    func testTintUsesOneColourForBothThemes() {
        let colors = PixelGlowColors.tint(.purple)
        XCTAssertEqual(colors.dark, .purple)
        XCTAssertEqual(colors.light, .purple)
    }

    func testSettingOneThemeKeepsTheOtherDefault() {
        let colors = PixelGlowColors(dark: .cyan)
        XCTAssertEqual(colors.dark, .cyan)
        XCTAssertEqual(colors.light, PixelGlowColors.defaultLight)
    }
}
