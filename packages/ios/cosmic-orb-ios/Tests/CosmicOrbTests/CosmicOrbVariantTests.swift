import XCTest
@testable import CosmicOrb

final class CosmicOrbVariantTests: XCTestCase {
    func testThereAre36PresetsWithUniqueIds() {
        XCTAssertEqual(CosmicOrbVariant.all.count, 36)
        XCTAssertEqual(Set(CosmicOrbVariant.all.map(\.id)).count, 36)
    }

    func testEveryFamilyHasPresets() {
        for family in CosmicOrbFamily.allCases {
            XCTAssertFalse(CosmicOrbVariant.presets(in: family).isEmpty, "\(family) has no presets")
        }
        XCTAssertEqual(CosmicOrbFamily.allCases.map(\.rawValue), [0, 1, 2, 3], "the shader reads the raw value")
    }

    func testIdsAreSortedAndLookUp() {
        let ids = CosmicOrbVariant.all.map(\.id)
        XCTAssertEqual(ids, ids.sorted())
        XCTAssertEqual(CosmicOrbVariant(id: "nebula-violet-02")?.family, .nebula)
        XCTAssertNil(CosmicOrbVariant(id: "nope"))
        XCTAssertEqual(CosmicOrbVariant.default.id, "core-teal-01")
    }

    func testPresetColoursFitInTwentyFourBits() {
        for v in CosmicOrbVariant.all {
            for hex in [v.theme.base, v.theme.interior, v.theme.primary, v.theme.secondary, v.theme.highlight] {
                XCTAssertLessThanOrEqual(hex, 0xFFFFFF, v.id)
            }
        }
    }
}

final class CosmicOrbOptionTests: XCTestCase {
    func testAppearanceClamps() {
        let a = CosmicOrbAppearance(intensity: 9, detail: -1, glow: 9, glass: 4)
        XCTAssertEqual(a.intensity, 2)
        XCTAssertEqual(a.detail, 0)
        XCTAssertEqual(a.glow, 2)
        XCTAssertEqual(a.glass, 1)
        XCTAssertEqual(CosmicOrbAppearance(intensity: 0).intensity, 0.25)
    }

    func testMotionAndResponseClamp() {
        XCTAssertEqual(CosmicOrbMotion(speed: 5, drift: -2).speed, 2)
        XCTAssertEqual(CosmicOrbMotion(speed: 5, drift: -2).drift, 0)
        XCTAssertEqual(CosmicOrbAudioResponse(brightness: 3, motion: -1, pulse: 1).brightness, 2)
    }

    func testThemeMasksColoursAndRejectsNonFiniteSeed() {
        let t = CosmicOrbTheme(seed: .nan, base: 0xFF123456, glass: 3)
        XCTAssertEqual(t.seed, 0)
        XCTAssertEqual(t.base, 0x123456)
        XCTAssertEqual(t.glass, 1)
    }

    func testColourComponents() {
        let (r, g, b) = CosmicOrbColor.rgb(0xFF8000)
        XCTAssertEqual(r, 1, accuracy: 0.001)
        XCTAssertEqual(g, 128.0 / 255.0, accuracy: 0.001)
        XCTAssertEqual(b, 0, accuracy: 0.001)
    }
}
