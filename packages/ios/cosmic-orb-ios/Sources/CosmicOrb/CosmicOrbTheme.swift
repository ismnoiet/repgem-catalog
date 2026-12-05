//
//  CosmicOrbTheme.swift
//
//  Author: ismnoiet
//  Minimum supported: iOS 17 (macOS 14, visionOS 1)
//
//  The colours and structure of one orb, and the options that shape how it renders and moves.
//
import SwiftUI

/// A slow up-and-down float, eased like a breathing motion.
public struct CosmicOrbAmbient: Hashable, Sendable {
    /// Points the orb rises at the top of the float.
    public var travel: CGFloat
    /// Scale reached at the top of the float (1 = no scale change).
    public var scale: CGFloat
    /// Seconds for one full up-and-down cycle.
    public var duration: Double
    /// Seconds before the first cycle starts.
    public var delay: Double

    public init(travel: CGFloat = 8, scale: CGFloat = 1, duration: Double = 7, delay: Double = 0) {
        self.travel = travel
        self.scale = scale
        self.duration = max(0.1, duration)
        self.delay = delay
    }

    public static let `default` = CosmicOrbAmbient()
}

/// Everything that makes one orb look like itself. Build your own, or start from a preset's theme:
///
///     var theme = CosmicOrbVariant.nebulaViolet02.theme
///     theme.seed = 2.4
///     theme.primary = 0x0066FF
///
/// Colours are `0xRRGGBB` integers.
public struct CosmicOrbTheme: Hashable, Sendable {
    public var family: CosmicOrbFamily
    /// Moves the stars and the starting phase around. Any finite number.
    public var seed: Float
    /// The dark body and its main interior colour.
    public var base: UInt32
    /// The colour behind the inner gas and stars.
    public var interior: UInt32
    /// Dust, stars, aurora and highlights use these three.
    public var primary: UInt32
    public var secondary: UInt32
    public var highlight: UInt32
    /// Strength of the glass refraction and colour split at the edge (0 to 1). 0 draws the compact look.
    public var glass: Float
    public var ambient: CosmicOrbAmbient

    public init(
        family: CosmicOrbFamily = .core,
        seed: Float = 4.6,
        base: UInt32 = 0x07262B,
        interior: UInt32 = 0x000000,
        primary: UInt32 = 0x00C2A8,
        secondary: UInt32 = 0x38E1FF,
        highlight: UInt32 = 0xFFC65C,
        glass: Float = 0.4,
        ambient: CosmicOrbAmbient = .default
    ) {
        self.family = family
        self.seed = seed.isFinite ? seed : 0
        self.base = base & 0xFFFFFF
        self.interior = interior & 0xFFFFFF
        self.primary = primary & 0xFFFFFF
        self.secondary = secondary & 0xFFFFFF
        self.highlight = highlight & 0xFFFFFF
        self.glass = min(1, max(0, glass))
        self.ambient = ambient
    }
}

/// Overall look. Every value is clamped to its range.
public struct CosmicOrbAppearance: Hashable, Sendable {
    /// Overall energy, 0.25 to 2.
    public var intensity: Float
    /// Fine grain, small stars and pulsar detail, 0 to 1.
    public var detail: Float
    /// Rim, glint, voice highlight and state emphasis, 0 to 2.
    public var glow: Float
    /// Overrides the theme's glass strength (0 to 1). nil keeps the theme's.
    public var glass: Float?

    public init(intensity: Float = 1, detail: Float = 1, glow: Float = 1, glass: Float? = nil) {
        self.intensity = min(2, max(0.25, intensity))
        self.detail = min(1, max(0, detail))
        self.glow = min(2, max(0, glow))
        self.glass = glass.map { min(1, max(0, $0)) }
    }

    public static let `default` = CosmicOrbAppearance()
}

/// How the orb turns.
public struct CosmicOrbMotion: Hashable, Sendable {
    /// Multiplies the rotation speed, 0 to 2.
    public var speed: Float
    /// Slow speed variation around the base rotation, 0 to 2.
    public var drift: Float
    /// The slow float from the theme's `ambient`. Turn it off for a fixed position.
    public var ambient: Bool

    public init(speed: Float = 1, drift: Float = 1, ambient: Bool = true) {
        self.speed = min(2, max(0, speed))
        self.drift = min(2, max(0, drift))
        self.ambient = ambient
    }

    public static let `default` = CosmicOrbMotion()
}

/// How strongly the audio level moves each part of the orb, each 0 to 2.
public struct CosmicOrbAudioResponse: Hashable, Sendable {
    /// Voice-driven light.
    public var brightness: Float
    /// Voice-driven spin impulses.
    public var motion: Float
    /// Voice-driven aurora and pulsar activity.
    public var pulse: Float

    public init(brightness: Float = 1, motion: Float = 1, pulse: Float = 1) {
        self.brightness = min(2, max(0, brightness))
        self.motion = min(2, max(0, motion))
        self.pulse = min(2, max(0, pulse))
    }

    public static let `default` = CosmicOrbAudioResponse()
}

/// `full` draws the glass edge and the back of the sphere. `compact` skips both: cheaper, for small orbs or many at once.
public enum CosmicOrbQuality: Sendable {
    case full, compact
}
