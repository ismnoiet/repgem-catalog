//
//  PixelGlowModifiers.swift
//  PixelGlow
//
//  Author: ismnoiet
//  Minimum supported: iOS 17
//

import SwiftUI

// MARK: - Resources

private final class PixelGlowBundleToken {}

enum PixelGlowBundle {
    /// The bundle that holds the compiled Metal library (`PixelGlow.metal`).
    static var resources: Bundle {
        #if SWIFT_PACKAGE
        return Bundle.module
        #else
        return Bundle(for: PixelGlowBundleToken.self)   // CocoaPods
        #endif
    }
}

public extension View {
    /// Puts the glow behind any content, cut to `shape`.
    func pixelGlowBackground(_ shape: PixelGlowShape = .tile,
                             speed: Double = 1,
                             dotAmount: Double = 1,
                             colors: PixelGlowColors = .default,
                             playback: PixelGlowPlayback = .automatic) -> some View {
        background { PixelGlow(shape: shape, speed: speed, dotAmount: dotAmount, colors: colors, playback: playback) }
    }

    /// Sweeps the glow over this view while `isActive`, for example while something is generating.
    /// `shape` should match the view's own shape.
    ///
    /// When the work finishes, set `isActive` to false and show the result with
    /// ``pixelGlowReveal(_:maxBlur:)`` at the same moment. The glow is not faded out: the
    /// result develops along the same diagonal front and the light is used up behind it, so
    /// there is never a hard cut or an empty frame.
    ///
    /// The glow is hidden from VoiceOver. While it is active the view reads `loadingLabel` as its value
    /// (for example "Profile photo, Loading"). With Reduce Motion or Low Power Mode on, the glow holds
    /// still and fades instead of sweeping.
    func pixelGlowLoading(_ isActive: Bool,
                          shape: PixelGlowShape = .roundedRect(corner: 0.19),
                          dotAmount: Double = 0.8,
                          colors: PixelGlowColors = .default,
                          playback: PixelGlowPlayback = .automatic,
                          loadingLabel: LocalizedStringKey = "Loading") -> some View {
        modifier(PixelGlowLoading(isActive: isActive, shape: shape, dotAmount: dotAmount, colors: colors,
                                  playback: playback, loadingLabel: loadingLabel))
    }

    /// Develops content along the glow's diagonal: a coarse dot grid appears at a soft front,
    /// sharpens into the real pixels and leaves the plain image behind it.
    /// Flip `revealed`; the animation is built in. `maxBlur` sets how coarse the dots start (about half of it, in points).
    /// With Reduce Motion on, the result simply appears.
    func pixelGlowReveal(_ revealed: Bool, maxBlur: CGFloat = 34) -> some View {
        modifier(PixelGlowReveal(revealed: revealed, maxBlur: maxBlur))
    }
}

private struct PixelGlowReveal: ViewModifier {
    let revealed: Bool
    let maxBlur: CGFloat
    @Environment(\.accessibilityReduceMotion) private var reduceMotion

    func body(content: Content) -> some View {
        content
            .modifier(PixelGlowResolve(progress: revealed ? 1 : 0, maxCell: max(4, maxBlur * 0.5)))
            .animation(reduceMotion ? nil : pixelGlowDevelopAnimation, value: revealed)
    }
}

private struct PixelGlowResolve: ViewModifier, Animatable {
    var progress: Double
    var maxCell: CGFloat

    var animatableData: Double {
        get { progress }
        set { progress = newValue }
    }

    func body(content: Content) -> some View {
        content.visualEffect { view, proxy in
            view.layerEffect(
                ShaderLibrary.bundle(PixelGlowBundle.resources).pixelGlowResolve(
                    .float2(proxy.size), .float(progress), .float(maxCell)),
                maxSampleOffset: CGSize(width: maxCell, height: maxCell),
                isEnabled: progress < 1)
        }
    }
}

/// The curve shared by the reveal and the glow hand-off, so they stay in step.
let pixelGlowDevelopAnimation = Animation.timingCurve(0.3, 0, 0.2, 1, duration: 1.1)

private struct PixelGlowLoading: ViewModifier {
    let isActive: Bool
    let shape: PixelGlowShape
    let dotAmount: Double
    let colors: PixelGlowColors
    let playback: PixelGlowPlayback
    let loadingLabel: LocalizedStringKey

    @Environment(\.colorScheme) private var colorScheme
    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    @State private var present = false      // the overlay exists
    @State private var shown = false        // fade-in
    @State private var handoff = 0.0        // 0 = full glow, 1 = used up by the content
    @State private var generation = 0

    func body(content: Content) -> some View {
        content
            .accessibilityValue(isActive ? Text(loadingLabel) : Text(verbatim: ""))
            .overlay {
                if present {
                    PixelGlow(shape: shape, dotAmount: dotAmount, colors: colors, playback: playback)
                        .mask {
                            GeometryReader { geo in
                                Rectangle().fill(.white)
                                    .frame(width: geo.size.width * 1.5, height: geo.size.height * 1.5)
                                    .modifier(PixelGlowHandoffEffect(progress: handoff, size: geo.size))
                                    .position(x: geo.size.width / 2, y: geo.size.height / 2)
                            }
                        }
                        .opacity(shown ? 1 : 0)
                        .animation(.easeInOut(duration: 0.45), value: shown)
                        .blendMode(colorScheme == .light ? .multiply : .plusLighter)
                        .allowsHitTesting(false)
                        .accessibilityHidden(true)
                }
            }
            .onChange(of: isActive, initial: true) { _, active in
                generation += 1
                let mine = generation
                if active {
                    handoff = 0
                    present = true
                    DispatchQueue.main.async { shown = true }
                } else if present {
                    // Reduce Motion: no sweep out, the glow just fades.
                    if reduceMotion { shown = false } else { withAnimation(pixelGlowDevelopAnimation) { handoff = 1 } }
                    Task {
                        try? await Task.sleep(for: .seconds(reduceMotion ? 0.5 : 1.2))
                        if mine == generation { present = false; shown = false; handoff = 0 }
                    }
                }
            }
    }
}

private struct PixelGlowHandoffEffect: ViewModifier, Animatable {
    var progress: Double
    var size: CGSize

    var animatableData: Double {
        get { progress }
        set { progress = newValue }
    }

    func body(content: Content) -> some View {
        content.colorEffect(
            ShaderLibrary.bundle(PixelGlowBundle.resources).pixelGlowHandoff(.float2(size), .float(progress)))
    }
}
