//
//  Examples.swift
//  CosmicOrbDemo
//
//  Author: ismnoiet
//  Minimum supported: iOS 17 (macOS 14, visionOS 1)
//
//  One orb you can play with: pick a product state, a family and a look, and set the glow.
//  "Speaking" feeds the orb a synthetic voice level, so the demo needs no microphone.
//
import SwiftUI
import CosmicOrb

// MARK: - Showcase

public struct CosmicOrbExamples: View {
    private let dark: Bool
    private let onBack: (() -> Void)?

    @State private var variant = CosmicOrbVariant.default
    @State private var state: CosmicOrbState = .idle
    @State private var family: CosmicOrbFamily = CosmicOrbVariant.default.family
    @State private var glow: Double = 1
    @State private var start = Date()
    @Namespace private var ns

    public init(dark: Bool = true, onBack: (() -> Void)? = nil) {
        self.dark = dark
        self.onBack = onBack
    }

    private var ink: Color { dark ? .white : Color(white: 0.1) }
    private var background: Color { dark ? Color(red: 0.03, green: 0.035, blue: 0.04) : Color(white: 0.95) }

    public var body: some View {
        DemoScreen(title: "Cosmic Orb", dark: dark, background: background, scrolls: false, onBack: onBack) {
            VStack(spacing: 0) {
                Spacer(minLength: 0)
                TimelineView(.animation) { timeline in
                    CosmicOrb(variant)
                        .orbState(state)
                        .orbLevel(state == .speaking ? SyntheticVoice.level(at: timeline.date.timeIntervalSince(start)) : 0)
                        .orbAppearance(CosmicOrbAppearance(glow: Float(glow)))
                }
                .id(variant.id)
                .transition(.opacity)
                Spacer(minLength: 0)
                controls
            }
            .background(alignment: .top) {
                RadialGradient(colors: [Color(hex: variant.theme.primary).opacity(dark ? 0.16 : 0.12), .clear],
                               center: .init(x: 0.5, y: 0.25), startRadius: 0, endRadius: 380)
                    .animation(.easeInOut(duration: 0.6), value: variant)
            }
        }
        .sensoryFeedback(.selection, trigger: state)
        .sensoryFeedback(.selection, trigger: variant)
    }

    // MARK: Controls

    private var controls: some View {
        VStack(spacing: 18) {
            VStack(alignment: .leading, spacing: 8) {
                label("State")
                HStack(spacing: 6) {
                    ForEach(CosmicOrbState.allCases) { stateTile($0) }
                }
            }

            VStack(alignment: .leading, spacing: 10) {
                HStack {
                    label("Variant")
                    Spacer()
                    Text(variant.id)
                        .font(.system(size: 11, weight: .medium, design: .monospaced))
                        .foregroundStyle(ink.opacity(0.4))
                        .contentTransition(.opacity)
                }
                familyTabs
                // A fixed 5-column grid: every look is fully visible, nothing runs off the edge.
                LazyVGrid(columns: Array(repeating: GridItem(.flexible(), spacing: 8), count: 5), spacing: 8) {
                    ForEach(CosmicOrbVariant.presets(in: family)) { swatch($0) }
                }
                .frame(minHeight: 2 * 48 + 8, alignment: .top)
            }

            HStack(spacing: 12) {
                label("Glow")
                Slider(value: $glow, in: 0...2).tint(ink.opacity(0.85))
                Text(String(format: "%.1f", glow))
                    .font(.system(size: 12, weight: .medium, design: .monospaced))
                    .foregroundStyle(ink.opacity(0.5))
                    .frame(width: 26, alignment: .trailing)
            }
        }
        .padding(.horizontal, 18)
        .padding(.top, 18)
        .padding(.bottom, 16)
        .background(
            RoundedRectangle(cornerRadius: 28, style: .continuous)
                .fill(ink.opacity(dark ? 0.05 : 0.04))
                .overlay(RoundedRectangle(cornerRadius: 28, style: .continuous)
                    .strokeBorder(ink.opacity(0.09), lineWidth: 1))
        )
        .padding(.horizontal, 12)
        .padding(.bottom, 8)
    }

    private func label(_ text: String) -> some View {
        Text(text.uppercased())
            .font(.system(size: 11, weight: .semibold))
            .tracking(0.8)
            .foregroundStyle(ink.opacity(0.4))
    }

    private func stateTile(_ s: CosmicOrbState) -> some View {
        let selected = state == s
        return Button {
            withAnimation(.snappy(duration: 0.3)) { state = s }
        } label: {
            VStack(spacing: 5) {
                Image(systemName: s.symbol).font(.system(size: 16, weight: .semibold)).frame(height: 18)
                Text(s.title).font(.system(size: 10, weight: .medium)).lineLimit(1).minimumScaleFactor(0.8)
            }
            .foregroundStyle(selected ? (dark ? .black : .white) : ink.opacity(0.7))
            .frame(maxWidth: .infinity)
            .padding(.vertical, 10)
            .background {
                if selected {
                    RoundedRectangle(cornerRadius: 14, style: .continuous).fill(ink)
                        .matchedGeometryEffect(id: "stateBG", in: ns)
                } else {
                    RoundedRectangle(cornerRadius: 14, style: .continuous).fill(ink.opacity(0.07))
                }
            }
        }
        .buttonStyle(.plain)
    }

    private var familyTabs: some View {
        HStack(spacing: 0) {
            ForEach(CosmicOrbFamily.allCases) { f in
                Button {
                    withAnimation(.snappy(duration: 0.3)) {
                        family = f
                        if variant.family != f, let first = CosmicOrbVariant.presets(in: f).first { variant = first }
                    }
                } label: {
                    Text(f.title)
                        .font(.system(size: 12, weight: .semibold))
                        .foregroundStyle(family == f ? ink : ink.opacity(0.45))
                        .frame(maxWidth: .infinity)
                        .padding(.vertical, 8)
                        .background {
                            if family == f {
                                Capsule().fill(ink.opacity(0.14)).matchedGeometryEffect(id: "familyBG", in: ns)
                            }
                        }
                }
                .buttonStyle(.plain)
            }
        }
        .padding(3)
        .background(Capsule().fill(dark ? Color.black.opacity(0.35) : Color.black.opacity(0.06)))
    }

    private func swatch(_ v: CosmicOrbVariant) -> some View {
        let selected = variant == v
        return Button {
            withAnimation(.easeInOut(duration: 0.35)) { variant = v }
        } label: {
            Circle()
                .fill(LinearGradient(colors: [Color(hex: v.theme.primary), Color(hex: v.theme.secondary)],
                                     startPoint: .topLeading, endPoint: .bottomTrailing))
                .frame(width: 38, height: 38)
                .padding(3)
                .overlay(Circle().strokeBorder(ink.opacity(selected ? 0.95 : 0), lineWidth: 2))
                .scaleEffect(selected ? 1.08 : 0.94)
                .animation(.snappy(duration: 0.25), value: selected)
        }
        .buttonStyle(.plain)
        .accessibilityLabel(v.id)
    }
}

/// Syllable bursts over a slow phrase envelope: stands in for a microphone or a speech synthesizer.
enum SyntheticVoice {
    static func level(at t: Double) -> Double {
        let phrase = pow(0.5 + 0.5 * sin(t * 0.9), 0.6)
        let syllables = pow(abs(sin(t * 7.3 + sin(t * 2.1) * 2)), 1.4)
        let flutter = 0.75 + 0.25 * sin(t * 13.1)
        return min(1, phrase * syllables * flutter * 1.05)
    }
}

private extension CosmicOrbState {
    var symbol: String {
        switch self {
        case .idle: "circle.dotted"
        case .listening: "ear"
        case .thinking: "sparkles"
        case .speaking: "waveform"
        case .success: "checkmark"
        case .error: "exclamationmark"
        }
    }
}

extension Color {
    init(hex: UInt32) {
        self.init(red: Double((hex >> 16) & 255) / 255,
                  green: Double((hex >> 8) & 255) / 255,
                  blue: Double(hex & 255) / 255)
    }
}

#Preview("Dark") { CosmicOrbExamples(dark: true) }
#Preview("Light") { CosmicOrbExamples(dark: false) }
