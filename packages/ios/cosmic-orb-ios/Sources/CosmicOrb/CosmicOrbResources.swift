//
//  CosmicOrbResources.swift
//
//  Author: ismnoiet
//  Minimum supported: iOS 17 (macOS 14, visionOS 1)
//
//  Where the compiled shader library lives (Swift Package or CocoaPods).
//
import Foundation

private final class CosmicOrbBundleToken {}

enum CosmicOrbResources {
    static var bundle: Bundle {
        #if SWIFT_PACKAGE
        return .module
        #else
        let host = Bundle(for: CosmicOrbBundleToken.self)
        if let url = host.url(forResource: "CosmicOrb", withExtension: "bundle"), let found = Bundle(url: url) {
            return found
        }
        return host
        #endif
    }
}
