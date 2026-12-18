//
//  PixelGlow.swift
//  PixelGlow
//
//  Author: ismnoiet
//  Minimum supported: iOS 17
//

import SwiftUI

/// A soft light that sweeps across a shape, over a fine RGB dot grid.
///
///     PixelGlow(shape: .circle).frame(width: 120, height: 120)
///
/// The shape fills the frame. The soft edge glow spills slightly past it.
/// On a light surface (light mode) the glow turns into a neutral sheen with blue, green and red edges and dots, so it follows the system theme.
public struct PixelGlow: View {
    public var shape: PixelGlowShape
    public var speed: Double
    public var dotAmount: Double
    public var colors: PixelGlowColors
    public var playback: PixelGlowPlayback
    public var frozenTime: Double?

    @Environment(\.colorScheme) private var colorScheme
    @Environment(\.self) private var environment
    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    @State private var start = Date()
    @State private var lowPowerMode = ProcessInfo.processInfo.isLowPowerModeEnabled

    /// - Parameters:
    ///   - shape: The outline to fill.
    ///   - speed: Playback speed. 1 is the original loop (about 5 seconds).
    ///   - dotAmount: 0 = smooth light, 1 = full dot grid.
    ///   - colors: The glow colour on dark and on light surfaces. The default is white on dark and a neutral sheen with blue, green and red edges and dots on light.
    ///   - playback: `.automatic` (the default) holds a calm still frame when Reduce Motion or Low Power Mode is on.
    ///   - frozenTime: Set to show one fixed moment of the loop, in seconds.
    public init(shape: PixelGlowShape = .tile,
                speed: Double = 1,
                dotAmount: Double = 1,
                colors: PixelGlowColors = .default,
                playback: PixelGlowPlayback = .automatic,
                frozenTime: Double? = nil) {
        self.shape = shape
        self.speed = speed
        self.dotAmount = dotAmount
        self.colors = colors
        self.playback = playback
        self.frozenTime = frozenTime
    }

    /// The moment to hold when the glow is not moving: the loop is mid-sweep, so it still looks like the glow.
    private var stillTime: Double? {
        if let frozenTime { return frozenTime }
        return playback.isStill(reduceMotion: reduceMotion, lowPowerMode: lowPowerMode) ? PixelGlowMotion.stillTime : nil
    }

    private var tintRGB: [Double] {
        let c = (colorScheme == .light ? colors.light : colors.dark).resolve(in: environment)
        return [Double(c.red), Double(c.green), Double(c.blue)]
    }

    public var body: some View {
        GeometryReader { geo in
            TimelineView(.animation(paused: stillTime != nil)) { timeline in
                let time = stillTime ?? timeline.date.timeIntervalSince(start) * speed
                let canvas = CGSize(width: geo.size.width * 1.16, height: geo.size.height * 1.16)
                let p = shape.parameters
                let tint = tintRGB
                let light: Double = colorScheme == .light ? 1 : 0

                Rectangle()
                    .frame(width: canvas.width, height: canvas.height)
                    .colorEffect(
                        ShaderLibrary.bundle(PixelGlowBundle.resources).pixelGlow(
                            .float2(canvas),
                            .float(p.kind),
                            .float(p.corner),
                            .float(p.exponent),
                            .float(dotAmount),
                            .float(light),
                            .float(tint[0]),
                            .float(tint[1]),
                            .float(tint[2]),
                            .floatArray(PixelGlowMotion.sweeps(at: time))
                        )
                    )
                    .position(x: geo.size.width / 2, y: geo.size.height / 2)
                    .modifier(CustomMask(shape: shape))
            }
        }
        .accessibilityHidden(true)   // decorative: screen readers skip the glow
        .onReceive(NotificationCenter.default.publisher(for: .NSProcessInfoPowerStateDidChange)) { _ in
            lowPowerMode = ProcessInfo.processInfo.isLowPowerModeEnabled
        }
    }
}

private struct CustomMask: ViewModifier {
    let shape: PixelGlowShape

    func body(content: Content) -> some View {
        if case .custom(let custom) = shape {
            content.mask { custom.fill().blur(radius: 3) }
        } else {
            content
        }
    }
}
