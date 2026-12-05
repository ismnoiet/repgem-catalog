import XCTest
@testable import CosmicOrb

final class CosmicOrbEngineTests: XCTestCase {
    private func run(_ engine: CosmicOrbEngine, seconds: Double, level: Double = 0,
                     state: CosmicOrbState = .idle, motion: CosmicOrbMotion = .default) {
        var t = 0.0
        while t <= seconds {
            engine.advance(time: t, level: level, state: state, motion: motion)
            t += 1.0 / 60
        }
    }

    func testSpinMovesForward() {
        let engine = CosmicOrbEngine(seed: 4.6)
        let before = engine.spin
        run(engine, seconds: 2)
        XCTAssertNotEqual(engine.spin, before)
    }

    func testSameSeedGivesSameSpin() {
        let a = CosmicOrbEngine(seed: 2.5), b = CosmicOrbEngine(seed: 2.5)
        run(a, seconds: 3); run(b, seconds: 3)
        XCTAssertEqual(a.spin, b.spin, accuracy: 1e-9)
    }

    func testZeroSpeedHoldsStill() {
        let engine = CosmicOrbEngine(seed: 1)
        let before = engine.spin
        run(engine, seconds: 2, motion: CosmicOrbMotion(speed: 0))
        XCTAssertEqual(engine.spin, before, accuracy: 1e-9)
    }

    func testLevelRaisesAndReleasesAudio() {
        let engine = CosmicOrbEngine(seed: 1)
        run(engine, seconds: 1, level: 1)
        XCTAssertGreaterThan(engine.audioSmooth, 0.9)
        XCTAssertEqual(engine.brightness(CosmicOrbAudioResponse(brightness: 0)), 0)
        engine.advance(time: 5, level: 0, state: .idle, motion: .default)
        run(engine, seconds: 6, level: 0)
        XCTAssertLessThan(engine.audioSmooth, 0.05)
    }

    func testStateChangeRestartsTheBlendAndEasesIn() {
        let engine = CosmicOrbEngine(seed: 1)
        engine.advance(time: 0, level: 0, state: .idle, motion: .default)
        engine.advance(time: 0.016, level: 0, state: .success, motion: .default)
        XCTAssertLessThan(engine.stateBlend, 0.2)
        var t = 0.016
        while t < 1.5 { t += 1.0 / 60; engine.advance(time: t, level: 0, state: .success, motion: .default) }
        XCTAssertGreaterThan(engine.stateBlend, 0.99)
    }

    func testReduceMotionAppliesStateAtOnce() {
        let engine = CosmicOrbEngine(seed: 1)
        engine.advance(time: 0, level: 0, state: .error, motion: .default, reduceMotion: true)
        XCTAssertEqual(engine.stateBlend, 1)
    }

    func testAmbientFloatIsZeroAtRestAndPeaksMidCycle() {
        let a = CosmicOrbAmbient(travel: 10, scale: 1.03, duration: 8, delay: 0)
        XCTAssertEqual(CosmicOrbEngine.ambientProgress(time: 0, ambient: a), 0, accuracy: 1e-9)
        XCTAssertEqual(CosmicOrbEngine.ambientProgress(time: 4, ambient: a), 1, accuracy: 1e-9)
        XCTAssertEqual(CosmicOrbEngine.ambientProgress(time: 8, ambient: a), 0, accuracy: 1e-9)
    }
}
