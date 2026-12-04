//
//  DemoTones.swift
//  DropBannerDemo
//
//  Author: ismnoiet
//  Minimum supported: iOS 17 (macOS 14, visionOS 1)
//
//  The colours used by the demo banners, and nothing more. The DropBanner library has no colours of its
//  own: a banner is just a container that takes a `background` and a `colorScheme`, and you draw whatever you
//  like on it. These looks are here to show how, so copy them, change them or ignore them and bring your own.
//
//  Inside a banner, draw text with `.primary` and `.secondary` and buttons with `Color.primary.opacity(0.12)`.
//  They follow the banner's `colorScheme`, so one piece of content reads well on a light or a dark background.
//
import SwiftUI
import DropBanner

/// A look for a demo banner: what it is painted with, the scheme its text is drawn in, a highlight colour.
struct DemoTone {
    var background: AnyShapeStyle
    /// `nil` follows the app (light in light mode, dark in dark mode). Set it when the background is the same
    /// in both modes: `.dark` for a dark one (light text), `.light` for a light one.
    var scheme: ColorScheme?
    var accent: Color
    var haptic: DropBannerHaptic = .none

    /// One background for light mode and another for dark mode, chosen when the banner is drawn.
    struct Adaptive: ShapeStyle {
        let light: AnyShapeStyle
        let dark: AnyShapeStyle

        func resolve(in environment: EnvironmentValues) -> AnyShapeStyle {
            environment.colorScheme == .dark ? dark : light
        }
    }

    /// White in light mode, charcoal in dark mode: blends in with the app.
    static let automatic = DemoTone(
        background: AnyShapeStyle(Adaptive(light: AnyShapeStyle(Color.white), dark: AnyShapeStyle(Color(white: 0.14)))),
        scheme: nil, accent: Color(red: 0.10, green: 0.45, blue: 0.95), haptic: .light)

    /// White banner with dark text, in both modes.
    static let light = DemoTone(
        background: AnyShapeStyle(Color.white), scheme: .light,
        accent: Color(red: 0.10, green: 0.35, blue: 0.85), haptic: .light)

    /// Soft mint banner with dark text, in both modes.
    static let success = DemoTone(
        background: AnyShapeStyle(Color(red: 0.85, green: 0.96, blue: 0.89)), scheme: .light,
        accent: Color(red: 0.12, green: 0.62, blue: 0.35), haptic: .success)

    /// Red banner with white text, in both modes.
    static let error = DemoTone(
        background: AnyShapeStyle(Color(red: 0.86, green: 0.17, blue: 0.25)), scheme: .dark,
        accent: .white, haptic: .error)

    /// Soft amber in light mode, charcoal in dark mode.
    static let warning = DemoTone(
        background: AnyShapeStyle(Adaptive(light: AnyShapeStyle(Color(red: 1.0, green: 0.94, blue: 0.78)),
                                           dark: AnyShapeStyle(Color(white: 0.14)))),
        scheme: nil, accent: Color(red: 0.95, green: 0.55, blue: 0.0), haptic: .warning)
}

extension DropBannerItem {
    /// A banner with the demo look `tone` and any content.
    init<Content: View>(
        _ tone: DemoTone,
        autoDismiss: TimeInterval? = nil,
        isDismissible: Bool = true,
        @ViewBuilder content: @escaping (DropBannerContext) -> Content
    ) {
        self.init(placement: .pinned, background: tone.background, colorScheme: tone.scheme,
                  autoDismiss: autoDismiss, isDismissible: isDismissible, haptic: tone.haptic, content: content)
    }

    /// A banner with the standard layout and the demo look `tone`.
    init(
        _ title: String, message: String?, icon: String, action: DropBannerAction, tone: DemoTone
    ) {
        self.init(title, message: message, icon: icon, action: action, accent: tone.accent,
                  placement: .pinned, background: tone.background, colorScheme: tone.scheme, haptic: tone.haptic)
    }
}
