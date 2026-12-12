//
//  PixelGlowShape.swift
//  PixelGlow
//
//  Author: ismnoiet
//  Minimum supported: iOS 17
//

import SwiftUI

/// The outline the glow is cut to.
public enum PixelGlowShape {
    /// `corner` is a fraction of the shorter half side: 0 = square, 1 = capsule.
    case roundedRect(corner: CGFloat)
    /// A circle, or an ellipse in a non-square frame.
    case circle
    case capsule
    case squircle
    /// Any SwiftUI shape. Its edge is cut with a mask, so it is slightly less soft.
    case custom(AnyShape)

    /// The default look: a softly rounded tile.
    public static let tile = PixelGlowShape.roundedRect(corner: 0.235)

    /// What the shader needs: kind, corner and the roundness of the rim lens.
    var parameters: (kind: Float, corner: Float, exponent: Float) {
        switch self {
        case .roundedRect(let corner):
            let c = Float(min(max(corner, 0), 1))
            return (0, c, c <= 0.3 ? 6 : 6 - (c - 0.3) / 0.7 * 3)
        case .circle:   return (1, 0, 2)
        case .capsule:  return (0, 1, 3)
        case .squircle: return (0, 0.55, 4.5)
        case .custom:   return (2, 0, 4)
        }
    }
}
