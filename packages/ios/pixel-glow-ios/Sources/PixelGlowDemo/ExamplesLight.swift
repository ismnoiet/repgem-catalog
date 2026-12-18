//
//  ExamplesLight.swift
//  PixelGlowDemo
//
//  Author: ismnoiet
//  Minimum supported: iOS 17
//
import SwiftUI

/// Same demo, starting in the light theme: a white page with the glow drawn as a neutral sheen with blue, green and red edges and dots.
public struct PixelGlowExamplesLight: View {
    private let onBack: (() -> Void)?
    public init(onBack: (() -> Void)? = nil) { self.onBack = onBack }
    public var body: some View { PixelGlowExamples(dark: false, onBack: onBack) }
}

#Preview("Light") { PixelGlowExamplesLight() }
