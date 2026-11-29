//
//  TabStackToneTests.swift
//  TabStackTests
//
//  Author: ismnoiet
//
import XCTest
@testable import TabStack

final class TabStackToneTests: XCTestCase {

    func testLightColoursStayInsideTheirRange() {
        for (r, g, b) in [(0.0, 0.0, 0.0), (1.0, 1.0, 1.0), (0.17, 0.12, 0.24), (0.9, 0.1, 0.3)] {
            let t = TabStackTone.tint(r, g, b)
            for c in [t.r, t.g, t.b] {
                XCTAssertGreaterThanOrEqual(c, 0.72)
                XCTAssertLessThanOrEqual(c, 1)
            }
            let w = TabStackTone.wash(r, g, b)
            for c in [w.r, w.g, w.b] {
                XCTAssertGreaterThanOrEqual(c, 0.70)
                XCTAssertLessThanOrEqual(c, 1)
            }
        }
    }

    func testGreyStaysGreyAndKeepsTheBaseBrightness() {
        let t = TabStackTone.tint(0.2, 0.2, 0.2)
        XCTAssertEqual(t.r, 0.90, accuracy: 0.001)
        XCTAssertEqual(t.r, t.g, accuracy: 0.001)
        XCTAssertEqual(t.g, t.b, accuracy: 0.001)
        XCTAssertEqual(TabStackTone.wash(0.5, 0.5, 0.5).r, 0.94, accuracy: 0.001)
    }

    func testTheHueKeepsItsOrder() {
        // a purple tint: blue is the strongest channel, green the weakest
        let t = TabStackTone.tint(0.17, 0.12, 0.24)
        XCTAssertGreaterThan(t.b, t.r)
        XCTAssertGreaterThan(t.r, t.g)
    }

    func testAWashIsGentlerThanATint() {
        let tint = TabStackTone.tint(0.36, 0.16, 0.50)
        let wash = TabStackTone.wash(0.36, 0.16, 0.50)
        XCTAssertLessThan(tint.g, wash.g)      // the tint keeps more of the colour
    }
}
