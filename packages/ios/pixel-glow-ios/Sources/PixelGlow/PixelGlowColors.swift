//
//  PixelGlowColors.swift
//  PixelGlow
//
//  Author: ismnoiet
//  Minimum supported: iOS 17
//

import SwiftUI

/// The colour of the glow on a dark surface and on a light surface.
///
///     PixelGlow(colors: .init(dark: .cyan, light: .indigo))
///     PixelGlow(colors: .tint(.purple))      // one colour for both
///
/// The glow follows the system theme, so each colour is used in its own mode.
public struct PixelGlowColors: Equatable {
    /// The light of the glow on a dark surface. White gives the neutral default; any other colour tints it.
    public var dark: Color
    /// The colour of the sheen on a light surface. The default is a soft blue.
    public var light: Color

    public init(dark: Color = PixelGlowColors.defaultDark, light: Color = PixelGlowColors.defaultLight) {
        self.dark = dark
        self.light = light
    }

    /// The default look: a neutral white glow on dark, a soft blue sheen on light.
    public static let `default` = PixelGlowColors()

    /// One colour for both themes.
    public static func tint(_ color: Color) -> PixelGlowColors { PixelGlowColors(dark: color, light: color) }

    public static let defaultDark = Color.white
    public static let defaultLight = Color(red: 0.275, green: 0.442, blue: 0.721)
}
