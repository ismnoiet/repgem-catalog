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
public struct PixelGlow: View {
    public var shape: PixelGlowShape
    public var speed: Double
    public var dotAmount: Double
    public var frozenTime: Double?

    @State private var start = Date()

    /// - Parameters:
    ///   - shape: The outline to fill.
    ///   - speed: Playback speed. 1 is the original loop (about 5 seconds).
    ///   - dotAmount: 0 = smooth light, 1 = full dot grid.
    ///   - frozenTime: Set to show one fixed moment of the loop, in seconds.
    public init(shape: PixelGlowShape = .tile,
                speed: Double = 1,
                dotAmount: Double = 1,
                frozenTime: Double? = nil) {
        self.shape = shape
        self.speed = speed
        self.dotAmount = dotAmount
        self.frozenTime = frozenTime
    }

    public var body: some View {
        GeometryReader { geo in
            TimelineView(.animation(paused: frozenTime != nil)) { timeline in
                let time = frozenTime ?? timeline.date.timeIntervalSince(start) * speed
                let canvas = CGSize(width: geo.size.width * 1.16, height: geo.size.height * 1.16)
                let p = shape.parameters

                Rectangle()
                    .frame(width: canvas.width, height: canvas.height)
                    .colorEffect(
                        ShaderLibrary.bundle(PixelGlowBundle.resources).pixelGlow(
                            .float2(canvas),
                            .float(p.kind),
                            .float(p.corner),
                            .float(p.exponent),
                            .float(dotAmount),
                            .floatArray(PixelGlowMotion.sweeps(at: time))
                        )
                    )
                    .position(x: geo.size.width / 2, y: geo.size.height / 2)
                    .modifier(CustomMask(shape: shape))
            }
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
