//
//  Examples.swift
//  PixelGlowDemo
//
//  Author: ismnoiet
//  Minimum supported: iOS 17
//
//  Open Package.swift in Xcode, pick the PixelGlowDemo scheme and use the canvas
//  (or call `PixelGlowExamples()` from an app). Add demos by adding a section to `PixelGlowShowcase`.
//
//  The classic tile, rewrite text and generate image, then a playground, on one scrolling page.
//  Everything here is built from the public API only: PixelGlow, .pixelGlowBackground,
//  .pixelGlowLoading and .pixelGlowReveal.
//
import SwiftUI
#if canImport(UIKit)
import UIKit
#endif
import PixelGlow

// MARK: - Examples

/// Colours for the demo, so the same examples read well on a dark or a light page.
private struct PixelGlowDemoTheme {
    let dark: Bool
    var page: Color { dark ? .black : .white }
    var ink: Color { dark ? .white : Color(white: 0.1) }
    var card: Color { Color(white: dark ? 0.1 : 0.95) }
    var button: Color { Color(white: dark ? 0.16 : 0.9) }
}

/// Generating an image: old image blurs away, the sheen runs and fully fades,
/// then the new image develops out of a soft colour blur.
private struct PixelGlowGenerateExample: View {
    @State private var image: Int? = nil     // which result is on screen
    @State private var revealed = false      // drives the blur / fade of the image
    @State private var sheen = false         // drives the sheen overlay
    @State private var busy = false
    @Environment(\.colorScheme) private var scheme
    private var t: PixelGlowDemoTheme { PixelGlowDemoTheme(dark: scheme == .dark) }

    private let palettes: [[Color]] = [
        [.orange, .pink, .purple], [.cyan, .blue, .indigo],
        [.mint, .teal, .green], [.yellow, .orange, .red]
    ]
    private let symbols = ["mountain.2.fill", "moon.stars.fill", "leaf.fill", "sun.max.fill"]

    var body: some View {
        VStack(spacing: 28) {
            ZStack {
                RoundedRectangle(cornerRadius: 28, style: .continuous)
                    .fill(t.card)

                if image == nil && !busy {
                    VStack(spacing: 10) {
                        Image(systemName: "photo.badge.plus").font(.system(size: 38))
                        Text("Describe an image").font(.callout)
                    }
                    .foregroundStyle(t.ink.opacity(0.45))
                }

                if let image {
                    LinearGradient(colors: palettes[image % palettes.count],
                                   startPoint: .topLeading, endPoint: .bottomTrailing)
                        .overlay {
                            Image(systemName: symbols[image % symbols.count])
                                .font(.system(size: 90)).foregroundStyle(.white.opacity(0.9))
                        }
                        .pixelGlowReveal(revealed)
                        .clipShape(.rect(cornerRadius: 28, style: .continuous))
                }
            }
            .frame(width: 300, height: 300)
            .pixelGlowLoading(sheen, shape: .roundedRect(corner: 0.19))

            PixelGlowActionButton(title: "Generate", busyTitle: "Generating…", busy: busy, action: generate)
        }
        .frame(maxWidth: .infinity, maxHeight: .infinity)
        .background(t.page)
    }

    private func generate() {
        busy = true
        Task {
            // 1. The previous image blurs away into the empty frame.
            if image != nil {
                revealed = false
                try? await Task.sleep(for: .seconds(0.55))
                image = nil
            }
            // 2. The sheen runs.
            sheen = true
            try? await Task.sleep(for: .seconds(2.6))
            // 3. The sheen fades out completely, on its own.
            sheen = false
            try? await Task.sleep(for: .seconds(0.12))
            // 4. The new image appears as a blurred glow, then sharpens.
            image = (image ?? -1) + 1 + Int.random(in: 0...2)
            try? await Task.sleep(for: .milliseconds(40))
            revealed = true
            busy = false
        }
    }
}

/// Changing text: the card shimmers while it is being rewritten.
private struct PixelGlowRewriteExample: View {
    @State private var text = "Our new update is faster, simpler and packed with improvements to how you work every day."
    @State private var working = false
    @State private var sheen = false
    @Environment(\.colorScheme) private var scheme
    private var t: PixelGlowDemoTheme { PixelGlowDemoTheme(dark: scheme == .dark) }

    private let rewrites: [(label: String, text: String)] = [
        ("Shorter", "Faster and simpler, every day."),
        ("Friendlier", "Good news! Everything's snappier, and your day just got easier."),
        ("Formal", "This release delivers improved performance and a streamlined workflow.")
    ]

    var body: some View {
        VStack(spacing: 22) {
            Text(text)
                .font(.title3)
                .foregroundStyle(t.ink)
                .frame(maxWidth: .infinity, minHeight: 120, alignment: .leading)
                .padding(22)
                .background(t.card, in: .rect(cornerRadius: 26, style: .continuous))
                .opacity(working ? 0.35 : 1)
                .blur(radius: working ? 3 : 0)
                .pixelGlowLoading(sheen, shape: .roundedRect(corner: 0.35))
                .animation(.easeInOut(duration: 0.4), value: working)

            HStack(spacing: 10) {
                ForEach(rewrites, id: \.label) { item in
                    Button(item.label) { rewrite(item.text) }
                        .font(.subheadline.weight(.semibold))
                        .foregroundStyle(t.ink)
                        .padding(.horizontal, 16)
                        .padding(.vertical, 10)
                        .background(t.button, in: .capsule)
                        .buttonStyle(.plain)
                        .disabled(working)
                }
            }
        }
        .padding(24)
        .frame(maxWidth: .infinity, maxHeight: .infinity)
        .background(t.page)
    }

    private func rewrite(_ new: String) {
        working = true
        sheen = true
        Task {
            try? await Task.sleep(for: .seconds(1.8))
            sheen = false                                  // sheen starts fading; the image develops through it
            try? await Task.sleep(for: .seconds(0.12))
            withAnimation(.easeInOut(duration: 0.4)) {     // then the text changes
                text = new
                working = false
            }
        }
    }
}

/// Shared button for the examples below.
private struct PixelGlowActionButton: View {
    let title: String
    var busyTitle = "Working…"
    let busy: Bool
    let action: () -> Void
    @Environment(\.colorScheme) private var scheme
    private var t: PixelGlowDemoTheme { PixelGlowDemoTheme(dark: scheme == .dark) }

    var body: some View {
        Button(action: action) {
            ZStack {
                Text(title).opacity(busy ? 0 : 1)
                Text(busyTitle).opacity(busy ? 1 : 0)
            }
            .font(.system(size: 15, weight: .semibold))
            .foregroundStyle(t.ink.opacity(busy ? 0.5 : 1))
            .padding(.horizontal, 26)
            .padding(.vertical, 12)
            .background(busy ? t.card : t.button, in: .capsule)
            .animation(.easeInOut(duration: 0.4), value: busy)
        }
        .buttonStyle(.plain)
        .allowsHitTesting(!busy)
    }
}

/// A playground: change every option and copy the matching code.
private struct PixelGlowScrubExample: View {
    /// True when placed inside another scroll view (the showcase page).
    var embedded = false

    private enum Kind: String, CaseIterable, Identifiable {
        case tile = "Tile", rounded = "Rounded", circle = "Circle", capsule = "Capsule", squircle = "Squircle"
        var id: String { rawValue }
    }

    @State private var kind = Kind.tile
    @State private var corner = 0.3
    @State private var width = 240.0
    @State private var height = 240.0
    @State private var dotAmount = 1.0
    @State private var speed = 1.0
    @State private var playback = PixelGlowPlayback.automatic
    @State private var tint: String? = nil   // nil = the default colours
    @State private var playing = false   // starts paused, so the glow is still until you press Play
    @State private var time = 0.5
    @State private var copied = false
    @Environment(\.colorScheme) private var scheme
    private var t: PixelGlowDemoTheme { PixelGlowDemoTheme(dark: scheme == .dark) }

    private var shape: PixelGlowShape {
        switch kind {
        case .tile: return .tile
        case .rounded: return .roundedRect(corner: corner)
        case .circle: return .circle
        case .capsule: return .capsule
        case .squircle: return .squircle
        }
    }

    private var shapeCode: String {
        switch kind {
        case .tile: return ".tile"
        case .rounded: return ".roundedRect(corner: \(String(format: "%.2f", corner)))"
        case .circle: return ".circle"
        case .capsule: return ".capsule"
        case .squircle: return ".squircle"
        }
    }

    /// A small palette that looks good on both a dark and a light page: name, then red, green, blue.
    private static let palette: [(name: String, rgb: (Double, Double, Double))] = [
        ("Sky", (0.36, 0.62, 1.00)), ("Aqua", (0.25, 0.78, 0.85)), ("Mint", (0.33, 0.84, 0.58)),
        ("Amber", (1.00, 0.70, 0.28)), ("Coral", (1.00, 0.47, 0.42)), ("Rose", (1.00, 0.42, 0.68)), ("Violet", (0.62, 0.50, 1.00)),
    ]
    private static func swatchColor(_ name: String) -> Color? {
        guard let c = palette.first(where: { $0.name == name })?.rgb else { return nil }
        return Color(red: c.0, green: c.1, blue: c.2)
    }
    private var glowColors: PixelGlowColors {
        guard let tint, let c = Self.swatchColor(tint) else { return .default }
        return .tint(c)
    }

    private var code: String {
        var args = ["shape: \(shapeCode)"]
        if abs(speed - 1) > 0.01 { args.append("speed: \(String(format: "%.1f", speed))") }
        if abs(dotAmount - 1) > 0.01 { args.append("dotAmount: \(String(format: "%.2f", dotAmount))") }
        if let tint, let c = Self.palette.first(where: { $0.name == tint })?.rgb {
            args.append("colors: .tint(Color(red: \(String(format: "%.2f", c.0)), green: \(String(format: "%.2f", c.1)), blue: \(String(format: "%.2f", c.2))))")
        }
        if playback == .always { args.append("playback: .always") }
        if playback == .still { args.append("playback: .still") }
        if !playing { args.append("frozenTime: \(String(format: "%.2f", time))") }
        return "PixelGlow(\(args.joined(separator: ", ")))\n    .frame(width: \(Int(width)), height: \(Int(height)))"
    }

    var body: some View {
        if embedded {
            content
        } else {
            ScrollView { content }
                .frame(maxWidth: .infinity, maxHeight: .infinity)
                .background(t.page)
                .foregroundStyle(t.ink)
        }
    }

    private var content: some View {
            VStack(spacing: 22) {
                PixelGlow(shape: shape, speed: speed, dotAmount: dotAmount, colors: glowColors, playback: playback, frozenTime: playing ? nil : time)
                    .frame(width: width, height: height)
                    .frame(maxWidth: .infinity, minHeight: 330)

                Button { playing.toggle() } label: {
                    HStack(spacing: 8) {
                        Image(systemName: playing ? "pause.fill" : "play.fill").font(.system(size: 13))
                        Text(playing ? "Pause" : "Play").font(.system(size: 15, weight: .semibold))
                    }
                    .foregroundStyle(t.ink)
                    .padding(.horizontal, 26)
                    .padding(.vertical, 12)
                    .background(t.button, in: .capsule)
                }
                .buttonStyle(.plain)

                VStack(spacing: 16) {
                    Picker("Shape", selection: $kind) {
                        ForEach(Kind.allCases) { Text($0.rawValue).tag($0) }
                    }
                    .pickerStyle(.segmented)

                    if !playing { control("Time", $time, 0...PixelGlowMotion.period, "%.2fs") }
                    if kind == .rounded { control("Corner", $corner, 0...1, "%.2f") }
                    control("Width", $width, 80...320, "%.0f")
                    control("Height", $height, 80...320, "%.0f")
                    control("Dots", $dotAmount, 0...1, "%.2f")
                    control("Speed", $speed, 0.2...3, "%.1f×")
                    VStack(alignment: .leading, spacing: 8) {
                        HStack(spacing: 12) {
                            Text("Motion").font(.system(size: 14)).frame(width: 64, alignment: .leading)
                            Picker("Motion", selection: $playback) {
                                Text("Automatic").tag(PixelGlowPlayback.automatic)
                                Text("Always moves").tag(PixelGlowPlayback.always)
                                Text("Hold still").tag(PixelGlowPlayback.still)
                            }
                            .pickerStyle(.segmented)
                        }
                        Text("Hold still shows what people with Reduce Motion or Low Power Mode on will see. Automatic follows the real system settings.")
                            .font(.system(size: 12))
                            .foregroundStyle(t.ink.opacity(0.55))
                    }
                    HStack(spacing: 12) {
                        Text("Colour").font(.system(size: 14)).frame(width: 64, alignment: .leading)
                        ScrollView(.horizontal, showsIndicators: false) {
                            HStack(spacing: 10) {
                                swatch(nil, t.ink.opacity(0.15), label: "A")
                                ForEach(Self.palette, id: \.name) { swatch($0.name, Self.swatchColor($0.name) ?? .gray) }
                            }
                            .padding(2)
                        }
                    }

                }

                VStack(alignment: .leading, spacing: 10) {
                    Text(code)
                        .font(.system(size: 12, design: .monospaced))
                        .foregroundStyle(t.ink.opacity(0.85))
                        .frame(maxWidth: .infinity, alignment: .leading)
                        .padding(14)
                        .background(t.ink.opacity(0.08), in: RoundedRectangle(cornerRadius: 12))
                    Button(copied ? "Copied" : "Copy code") {
                        #if canImport(UIKit)
                        UIPasteboard.general.string = code
                        #endif
                        copied = true
                        Task { try? await Task.sleep(for: .seconds(1.2)); copied = false }
                    }
                    .font(.system(size: 14, weight: .semibold))
                    .foregroundStyle(t.ink)
                }
            }
            .padding(.horizontal, 24)
            .padding(.bottom, 32)
            .foregroundStyle(t.ink)
    }

    private func swatch(_ name: String?, _ color: Color, label: String? = nil) -> some View {
        Button { tint = name } label: {
            ZStack {
                Circle().fill(color)
                if let label { Text(label).font(.system(size: 12)) }
            }
            .frame(width: 30, height: 30)
            .overlay(Circle().strokeBorder(t.ink, lineWidth: tint == name ? 2 : 0))
        }
        .buttonStyle(.plain)
    }

    private func control(_ title: String, _ value: Binding<Double>, _ range: ClosedRange<Double>, _ format: String) -> some View {
        HStack(spacing: 12) {
            Text(title).font(.system(size: 14)).frame(width: 64, alignment: .leading)
            Slider(value: value, in: range).tint(t.ink)
            Text(String(format: format, value.wrappedValue))
                .font(.system(size: 13, design: .monospaced))
                .foregroundStyle(t.ink.opacity(0.6))
                .frame(width: 56, alignment: .trailing)
        }
    }
}

/// The classic look: a softly rounded tile.
private struct PixelGlowClassicExample: View {
    @Environment(\.colorScheme) private var scheme
    var body: some View {
        PixelGlow(shape: .tile)
            .frame(width: 292, height: 292)
            .frame(maxWidth: .infinity)
            .background(PixelGlowDemoTheme(dark: scheme == .dark).page)
    }
}

/// The first screen: the three everyday examples, then the playground, on one scrolling page.
private struct PixelGlowShowcase: View {
    @Environment(\.colorScheme) private var scheme
    private var t: PixelGlowDemoTheme { PixelGlowDemoTheme(dark: scheme == .dark) }

    var body: some View {
        VStack(spacing: 0) {
            section("Classic", first: true) { PixelGlowClassicExample() }
            section("Rewrite text") { PixelGlowRewriteExample() }
            section("Generate image") { PixelGlowGenerateExample() }
            VStack(alignment: .leading, spacing: 0) {
                header("Playground", first: false)
                PixelGlowScrubExample(embedded: true)
            }
        }
        .padding(.bottom, 32)
        .background(t.page)
    }

    private func section<Content: View>(_ title: String, first: Bool = false,
                                        @ViewBuilder _ content: () -> Content) -> some View {
        VStack(alignment: .leading, spacing: 0) {
            header(title, first: first)
            content().padding(.vertical, 12)   // sized by the example itself
        }
    }

    private func header(_ title: String, first: Bool) -> some View {
        VStack(alignment: .leading, spacing: 0) {
            if !first {
                Rectangle().fill(t.ink.opacity(0.08)).frame(height: 1)
            }
            Text(title)
                .font(.system(size: 13))
                .foregroundStyle(t.ink.opacity(0.45))
                .padding(.horizontal, DemoLayout.side)
                .padding(.top, first ? 4 : 18)
                .padding(.bottom, 4)
        }
    }
}

// MARK: - Showcase

public struct PixelGlowExamples: View {
    private let dark: Bool
    private let onBack: (() -> Void)?

    public init(dark: Bool = true, onBack: (() -> Void)? = nil) {
        self.dark = dark
        self.onBack = onBack
    }

    public var body: some View {
        DemoScreen(title: "Pixel Glow",
                   dark: dark,
                   background: dark ? .black : .white,
                   scrolls: true,
                   onBack: { onBack?() }) {
            PixelGlowShowcase()
        }
        .environment(\.colorScheme, dark ? .dark : .light)
    }
}

#Preview("Pixel Glow") { PixelGlowExamples() }
