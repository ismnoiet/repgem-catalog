//
//  PixelGlowPlayback.swift
//  PixelGlow
//
//  Author: ismnoiet
//  Minimum supported: iOS 17
//

import Foundation

/// When the glow moves and when it holds still.
public enum PixelGlowPlayback: Equatable, Sendable {
    /// Moves, but holds a calm still frame when Reduce Motion or Low Power Mode is on. This is the default.
    case automatic
    /// Always moves, whatever the system settings say.
    case always
    /// Never moves: always one still frame.
    case still

    /// Whether the glow should hold still, given the two system settings.
    public func isStill(reduceMotion: Bool, lowPowerMode: Bool) -> Bool {
        switch self {
        case .automatic: return reduceMotion || lowPowerMode
        case .always: return false
        case .still: return true
        }
    }
}
