//
//  DropBannerHaptic.swift
//  DropBanner
//
//  Author: ismnoiet
//  Minimum supported: iOS 17 (macOS 14, visionOS 1)
//
//  The small tap you feel when a banner arrives. `.none` (the default) keeps it silent.
//
import SwiftUI

/// How a banner feels when it arrives. `.none` keeps it silent.
public enum DropBannerHaptic: Equatable {
    case none, light, success, warning, error

    func perform() {
        #if canImport(UIKit) && !os(visionOS)
        switch self {
        case .none: break
        case .light: UIImpactFeedbackGenerator(style: .light).impactOccurred()
        case .success: UINotificationFeedbackGenerator().notificationOccurred(.success)
        case .warning: UINotificationFeedbackGenerator().notificationOccurred(.warning)
        case .error: UINotificationFeedbackGenerator().notificationOccurred(.error)
        }
        #endif
    }
}
