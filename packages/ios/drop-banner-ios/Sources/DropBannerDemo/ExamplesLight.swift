//
//  ExamplesLight.swift
//  DropBannerDemo
//
//  Author: ismnoiet
//  Minimum supported: iOS 17 (macOS 14, visionOS 1)
//
import SwiftUI

/// Same demo, starting in the light theme.
public struct DropBannerExamplesLight: View {
    private let onBack: (() -> Void)?
    public init(onBack: (() -> Void)? = nil) { self.onBack = onBack }
    public var body: some View { DropBannerExamples(dark: false, onBack: onBack) }
}

#Preview("Light") { DropBannerExamplesLight() }
