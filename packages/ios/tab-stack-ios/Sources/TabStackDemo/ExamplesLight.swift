//
//  ExamplesLight.swift
//  TabStackDemo
//
//  Author: ismnoiet
//  Minimum supported: iOS 17 (macOS 14, visionOS 1)
//
import SwiftUI

/// Same demo, in the light theme: pale cards and backdrops with dark text.
public struct TabStackExamplesLight: View {
    private let onBack: (() -> Void)?
    public init(onBack: (() -> Void)? = nil) { self.onBack = onBack }
    public var body: some View { TabStackExamples(dark: false, onBack: onBack) }
}

#Preview("Light") { TabStackExamplesLight() }
