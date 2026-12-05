//
//  CosmicOrb.swift
//
//  Author: ismnoiet
//  Minimum supported: iOS 17 (macOS 14, visionOS 1)
//
//  A living orb. A procedural galaxy inside a glass sphere, drawn by a Metal shader, that reacts to a level
//  you feed it (a microphone, a speech synthesizer, a player) and to a product state.
//
//      CosmicOrb(.nebulaViolet02)
//          .orbState(.speaking)
//          .orbLevel(level)
//
//  Inspired by Orbloom (https://github.com/rickybharti/orbloom). Reduce Motion freezes the orb and removes the float.
//
import SwiftUI

public struct CosmicOrb: View {
    private var variant: CosmicOrbVariant
    private var state: CosmicOrbState = .idle
    private var level: Double = 0
    private var size: CGFloat = 264
    private var appearance: CosmicOrbAppearance = .default
    private var motion: CosmicOrbMotion = .default
    private var response: CosmicOrbAudioResponse = .default
    private var quality: CosmicOrbQuality = .full

    @Environment(\.displayScale) private var displayScale
    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    @State private var engine: CosmicOrbEngine
    @State private var start = Date()

    public init(_ variant: CosmicOrbVariant = .default) {
        self.variant = variant
        _engine = State(initialValue: CosmicOrbEngine(seed: variant.theme.seed))
    }

    /// A custom theme.
    public init(theme: CosmicOrbTheme) {
        self.init(CosmicOrbVariant(custom: theme))
    }

    // MARK: Options

    /// The product state. Default `.idle`.
    public func orbState(_ state: CosmicOrbState) -> CosmicOrb { updated { $0.state = state } }

    /// The audio level, 0 to 1. Feed it from a microphone meter, a synthesizer or a player. Default 0.
    public func orbLevel(_ level: Double) -> CosmicOrb { updated { $0.level = min(1, max(0, level)) } }

    /// The diameter in points. Default 264.
    public func orbSize(_ diameter: CGFloat) -> CosmicOrb { updated { $0.size = max(8, diameter) } }

    /// Intensity, detail, glow and glass strength.
    public func orbAppearance(_ appearance: CosmicOrbAppearance) -> CosmicOrb { updated { $0.appearance = appearance } }

    /// Rotation speed, drift, and the slow float.
    public func orbMotion(_ motion: CosmicOrbMotion) -> CosmicOrb { updated { $0.motion = motion } }

    /// How strongly the level moves the light, the spin and the aurora.
    public func orbAudioResponse(_ response: CosmicOrbAudioResponse) -> CosmicOrb { updated { $0.response = response } }

    /// `.compact` skips the glass edge and the back of the sphere. Default `.full`.
    public func orbQuality(_ quality: CosmicOrbQuality) -> CosmicOrb { updated { $0.quality = quality } }

    private func updated(_ change: (inout CosmicOrb) -> Void) -> CosmicOrb {
        var copy = self
        change(&copy)
        return copy
    }

    // MARK: Body

    public var body: some View {
        TimelineView(.animation(paused: reduceMotion)) { timeline in
            let t = reduceMotion ? 0 : timeline.date.timeIntervalSince(start)
            let _ = step(t)
            let float = floatTransform(at: t)

            Rectangle()
                .fill(.black)
                .frame(width: size, height: size)
                .colorEffect(shader(time: Float(t)))
                .overlay(chrome)
                .scaleEffect(float.scale)
                .offset(y: float.offset)
        }
        .frame(width: size, height: size)
        .onChange(of: variant.theme.seed) { _, seed in engine.reset(seed: seed) }
        .accessibilityHidden(true)
    }

    private func step(_ t: Double) {
        engine.advance(time: t, level: level * Double(response.motion), state: state,
                       motion: motion, reduceMotion: reduceMotion)
    }

    private func shader(time: Float) -> Shader {
        let theme = variant.theme
        let glass = quality == .compact ? 0 : (appearance.glass ?? theme.glass)
        let interior = CosmicOrbColor.rgb(theme.interior)
        let base = CosmicOrbColor.rgb(theme.base)
        let a = CosmicOrbColor.rgb(theme.primary)
        let b = CosmicOrbColor.rgb(theme.secondary)
        let c = CosmicOrbColor.rgb(theme.highlight)
        return ShaderLibrary.bundle(CosmicOrbResources.bundle).cosmicOrb(
            .float2(Float(size), Float(size)),
            .float(Float(size * displayScale)),
            .float3(interior.0, interior.1, interior.2),
            .float3(base.0, base.1, base.2),
            .float3(a.0, a.1, a.2),
            .float3(b.0, b.1, b.2),
            .float3(c.0, c.1, c.2),
            .float(time),
            .float(theme.seed),
            .float(engine.brightness(response)),
            .float(engine.pulse(response)),
            .float(Float(engine.spin)),
            .float(Float(theme.family.shaderIndex)),
            .float(glass),
            .float(appearance.intensity),
            .float(appearance.detail),
            .float(appearance.glow),
            .float(Float(state.rawValue)),
            .float(Float(engine.stateBlend))
        )
    }

    /// The soft white rim.
    private var chrome: some View {
        Circle()
            .strokeBorder(.white.opacity(0.22), lineWidth: 1)
            .overlay(
                Circle().strokeBorder(
                    LinearGradient(colors: [.white.opacity(0.7), .clear, .white.opacity(0.45)],
                                   startPoint: .top, endPoint: .bottom),
                    lineWidth: 1)
            )
            .overlay(
                Circle()
                    .stroke(.white.opacity(0.18), lineWidth: 16)
                    .blur(radius: 8)
                    .mask(Circle())
            )
            .opacity(0.35)
            .allowsHitTesting(false)
    }

    private func floatTransform(at t: Double) -> (offset: CGFloat, scale: CGFloat) {
        guard motion.ambient, !reduceMotion else { return (0, 1) }
        let a = variant.theme.ambient
        let e = CGFloat(CosmicOrbEngine.ambientProgress(time: t, ambient: a))
        return (-a.travel * e, 1 + (a.scale - 1) * e)
    }
}

private extension CosmicOrbFamily {
    /// Order the shader expects: spiral, nebula, core, deep field.
    var shaderIndex: Int { rawValue }
}

#Preview("Cosmic Orb") {
    ZStack {
        Color.black.ignoresSafeArea()
        CosmicOrb(.nebulaViolet02).orbState(.thinking)
    }
}
