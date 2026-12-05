//
//  CosmicOrbState.swift
//
//  Author: ismnoiet
//  Minimum supported: iOS 17 (macOS 14, visionOS 1)
//
//  The product states an orb can show, and the families its looks are grouped in.
//
import Foundation

/// What the orb is telling the user. The change eases in over about 180 ms.
public enum CosmicOrbState: Int, CaseIterable, Identifiable, Sendable {
    /// Neutral rendering. The default.
    case idle
    /// A subtle accent-coloured rim.
    case listening
    /// A slow internal colour pulse.
    case thinking
    /// The audio level (`orbLevel`) is the main signal.
    case speaking
    /// A highlight-colour confirmation.
    case success
    /// A restrained red emphasis.
    case error

    public var id: Int { rawValue }

    public var title: String {
        switch self {
        case .idle: "Idle"
        case .listening: "Listening"
        case .thinking: "Thinking"
        case .speaking: "Speaking"
        case .success: "Success"
        case .error: "Error"
        }
    }
}

/// The four procedural structures a look can be built on.
public enum CosmicOrbFamily: Int, CaseIterable, Identifiable, Sendable {
    case spiral, nebula, core, deepField

    public var id: Int { rawValue }

    public var title: String {
        switch self {
        case .spiral: "Spiral"
        case .nebula: "Nebula"
        case .core: "Core"
        case .deepField: "Deep field"
        }
    }
}
