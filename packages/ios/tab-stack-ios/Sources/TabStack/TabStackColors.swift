//
//  TabStackColors.swift
//  TabStack
//
//  Author: ismnoiet
//  Minimum supported: iOS 17 (macOS 14, visionOS 1)
//
//  Colours that follow light and dark. Give a tab one dark tint and it gets a soft matching one in light mode.
//
import SwiftUI
#if canImport(UIKit)
import UIKit
#elseif canImport(AppKit)
import AppKit
#endif

/// The maths behind the light-mode colours: keep the hue, lift everything toward white.
enum TabStackTone {
    /// Lightens a colour while keeping its hue. `base` is how bright the result is, `gain` how much of the
    /// original colour's character stays, `floor` the darkest any channel may be.
    static func light(_ r: Double, _ g: Double, _ b: Double,
                      base: Double, gain: Double, floor: Double) -> (r: Double, g: Double, b: Double) {
        let a = (r + g + b) / 3
        func up(_ c: Double) -> Double { min(1, max(floor, base + (c - a) * gain)) }
        return (up(r), up(g), up(b))
    }

    /// For a card: bright, with the hue still clearly there.
    static func tint(_ r: Double, _ g: Double, _ b: Double) -> (r: Double, g: Double, b: Double) {
        light(r, g, b, base: 0.90, gain: 2.5, floor: 0.72)
    }

    /// For a big background: very pale.
    static func wash(_ r: Double, _ g: Double, _ b: Double) -> (r: Double, g: Double, b: Double) {
        light(r, g, b, base: 0.94, gain: 1.0, floor: 0.70)
    }
}

public extension Color {
    /// A colour that follows the light or dark appearance of the view it is used in.
    static func stackAdaptive(dark: Color, light: Color) -> Color {
        #if canImport(UIKit)
        return Color(uiColor: UIColor { $0.userInterfaceStyle == .dark ? UIColor(dark) : UIColor(light) })
        #else
        return Color(nsColor: NSColor(name: nil) {
            $0.bestMatch(from: [.darkAqua, .aqua]) == .darkAqua ? NSColor(dark) : NSColor(light)
        })
        #endif
    }

    /// Text and icons: white in dark mode, near black in light mode.
    static let stackInk = stackAdaptive(dark: .white, light: Color(white: 0.1))
    /// The opposite of `stackInk`, for text on top of an ink coloured shape.
    static let stackInkInverse = stackAdaptive(dark: .black, light: .white)
    /// What sits behind everything.
    static let stackBackdrop = stackAdaptive(dark: .black, light: Color(white: 0.95))
    /// Good news and "on" states: a green that stays readable in both modes.
    static let stackPositive = stackAdaptive(dark: Color(red: 0.4, green: 0.85, blue: 0.5),
                                             light: Color(red: 0.13, green: 0.58, blue: 0.27))

    /// A dark tab tint you give, plus a soft, light version of the same hue for light mode.
    static func stackTint(_ r: Double, _ g: Double, _ b: Double) -> Color {
        let l = TabStackTone.tint(r, g, b)
        return stackAdaptive(dark: Color(red: r, green: g, blue: b), light: Color(red: l.r, green: l.g, blue: l.b))
    }

    /// For big backgrounds: the colour you give in dark mode, a pale wash of the same hue in light mode.
    static func stackWash(_ r: Double, _ g: Double, _ b: Double) -> Color {
        let l = TabStackTone.wash(r, g, b)
        return stackAdaptive(dark: Color(red: r, green: g, blue: b), light: Color(red: l.r, green: l.g, blue: l.b))
    }
}
