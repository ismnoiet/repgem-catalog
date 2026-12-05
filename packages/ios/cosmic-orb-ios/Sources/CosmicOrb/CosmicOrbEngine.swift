//
//  CosmicOrbEngine.swift
//
//  Author: ismnoiet
//  Minimum supported: iOS 17 (macOS 14, visionOS 1)
//
//  The motion and state side of the orb: smooths the audio level, decides the spin, and eases state changes.
//  The shader only draws; everything that changes over time is decided here. No SwiftUI, so it is easy to test.
//
import Foundation

final class CosmicOrbEngine {
    private var phase: Double
    private(set) var audioSmooth = 0.0
    private(set) var audioFast = 0.0
    private(set) var spin: Double
    private var spinDir = 1.0
    private var spinVel = 0.0
    private var prevFast = 0.0
    private var flipQueued = false
    private var oscSign = 1.0
    private var lastTime: Double?

    private var state: CosmicOrbState = .idle
    private(set) var stateBlend = 1.0
    private var lastStateTime: Double?

    init(seed: Float) {
        phase = Double(seed)
        spin = Double(seed) * 3.7
    }

    /// Starts over for a new seed (a different theme).
    func reset(seed: Float) {
        phase = Double(seed)
        spin = Double(seed) * 3.7
        audioSmooth = 0; audioFast = 0
        spinDir = 1; spinVel = 0; prevFast = 0
        flipQueued = false; oscSign = 1
        lastTime = nil
    }

    /// Advances to `time` (seconds). `level` is the audio level 0 to 1, already scaled by the motion response.
    func advance(
        time: Double, level: Double, state newState: CosmicOrbState,
        motion: CosmicOrbMotion, reduceMotion: Bool = false
    ) {
        if newState != state {
            state = newState
            stateBlend = reduceMotion ? 1 : 0
        }

        let delta = lastTime.map { min(0.1, max(0, time - $0)) } ?? 0
        lastTime = time

        let input = min(1, max(0, level))
        let smoothConstant = input > audioSmooth ? 0.11 : 0.3
        audioSmooth += (input - audioSmooth) * (delta > 0 ? 1 - exp(-delta / smoothConstant) : 0)
        let fastConstant = input > audioFast ? 0.04 : 0.18
        audioFast += (input - audioFast) * (delta > 0 ? 1 - exp(-delta / fastConstant) : 0)

        let phaseVariance = (6.31 * phase).truncatingRemainder(dividingBy: 1)
        let drift = Double(motion.drift) * 0.35 * sin(
            time * (0.11 + 0.08 * (2.17 * phase).truncatingRemainder(dividingBy: 1)) + phase)
        let oscillator = sin(time * (0.45 + 0.2 * phaseVariance) + phase)
        let sign: Double = oscillator > 0 ? 1 : (oscillator < 0 ? -1 : 0)
        if sign != oscSign {
            oscSign = sign
            flipQueued = true
        }
        if flipQueued && audioFast < 0.18 {
            spinDir = -spinDir
            flipQueued = false
        }

        let speed = Double(motion.speed)
        let target = speed * (0.65 * (0.65 + 0.7 * phaseVariance) * (1 + drift) + spinDir * audioFast * 2.2)
        spinVel += (target - spinVel) * (delta > 0 ? 1 - exp(-delta / 0.35) : 0)
        let attack = max(0, audioFast - prevFast)
        prevFast = audioFast
        spinVel += spinDir * min(6 * attack, 1.4) * delta * 14 * speed
        spin += spinVel * delta

        stateBlend += (1 - stateBlend) * (reduceMotion ? 1 : (delta > 0 ? 1 - exp(-delta / 0.18) : 0))
    }

    /// Brightness and pulse sent to the shader (0 to 1).
    func brightness(_ response: CosmicOrbAudioResponse) -> Float { Float(min(1, audioSmooth * Double(response.brightness))) }
    func pulse(_ response: CosmicOrbAudioResponse) -> Float { Float(min(1, audioSmooth * Double(response.pulse))) }

    /// Ease-in-out float (the `ambient` motion): 0 at rest, 1 at the top of the float.
    static func ambientProgress(time: Double, ambient: CosmicOrbAmbient) -> Double {
        let p = ((time - ambient.delay) / ambient.duration).truncatingRemainder(dividingBy: 1)
        let q = p < 0 ? p + 1 : p
        let tri = q < 0.5 ? q * 2 : 2 - q * 2
        return tri * tri * (3 - 2 * tri)
    }
}

enum CosmicOrbColor {
    /// 0xRRGGBB to 0...1 components.
    static func rgb(_ hex: UInt32) -> (Float, Float, Float) {
        (Float((hex >> 16) & 255) / 255, Float((hex >> 8) & 255) / 255, Float(hex & 255) / 255)
    }
}
