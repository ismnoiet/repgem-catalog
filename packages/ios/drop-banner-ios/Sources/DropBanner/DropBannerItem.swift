//
//  DropBannerItem.swift
//  DropBanner
//
//  Author: ismnoiet
//  Minimum supported: iOS 17 (macOS 14, visionOS 1)
//
//  What to show. A banner is a placement, a background and *any* view you build. The banner brings
//  no colours of its own: you give it a background (any colour, gradient or material) and draw your content
//  on it. For the common icon, title and message layout there is a shortcut.
//
//      DropBannerItem("Not available in your region", message: "You can still browse markets.",
//                     icon: "globe", badge: "FR", action: .init("Learn more") { showInfo() })
//
//      DropBannerItem(placement: .floating, background: Color.indigo, colorScheme: .dark, autoDismiss: 6) { banner in
//          UploadProgress(onCancel: banner.dismiss)           // any view you like
//      }
//
import SwiftUI

/// Where the banner sits.
public enum DropBannerPlacement: Equatable {
    /// Full width, joined to the top edge and behind the status bar. Your screen slides down to make room.
    case pinned
    /// A rounded card below the status bar, over your screen. Your screen stays where it is.
    case floating
}

/// A button shown by the standard banner layout.
public struct DropBannerAction {
    public var title: String
    public var handler: () -> Void
    /// `true` (the default) closes the banner after the handler runs.
    public var dismisses: Bool

    public init(_ title: String, dismisses: Bool = true, handler: @escaping () -> Void) {
        self.title = title
        self.dismisses = dismisses
        self.handler = handler
    }
}

/// Handed to the content of a banner so it can close the banner.
public struct DropBannerContext {
    /// Closes the banner, with the usual animation.
    public let dismiss: () -> Void
}

public struct DropBannerItem: Identifiable {
    public let id = UUID()
    public var placement: DropBannerPlacement
    /// What the banner is painted with: any colour, gradient or material. The default follows the system
    /// background (white in light mode, black in dark mode).
    public var background: AnyShapeStyle
    /// The colour scheme your content is drawn in, so `.primary`, `.secondary` and the system colours read well
    /// on your background: `.dark` for a dark background (light text), `.light` for a light one. `nil` (the
    /// default) follows your app. A pinned banner also uses it to keep the status bar readable.
    public var colorScheme: ColorScheme?
    /// Seconds before the banner closes by itself. `nil` keeps it until it is dismissed.
    public var autoDismiss: TimeInterval?
    /// Shows the close button and allows swiping up. Default `true`.
    public var isDismissible: Bool
    /// Rounded corners (a pinned banner rounds its bottom corners). Default `true`; turn it off for square edges.
    public var isRounded: Bool
    /// The tap felt on arrival. Default `.none`.
    public var haptic: DropBannerHaptic
    /// Called when the user (or the timer) closes the banner. Not called when you set the item to `nil` yourself.
    public var onDismiss: (() -> Void)?

    let content: (DropBannerContext) -> AnyView

    /// A banner with any content.
    public init<Content: View>(
        placement: DropBannerPlacement = .pinned,
        background: (any ShapeStyle)? = nil,
        colorScheme: ColorScheme? = nil,
        autoDismiss: TimeInterval? = nil,
        isDismissible: Bool = true,
        isRounded: Bool = true,
        haptic: DropBannerHaptic = .none,
        onDismiss: (() -> Void)? = nil,
        @ViewBuilder content: @escaping (DropBannerContext) -> Content
    ) {
        self.placement = placement
        self.background = background.map { AnyShapeStyle($0) } ?? AnyShapeStyle(BackgroundStyle())
        self.colorScheme = colorScheme
        self.autoDismiss = autoDismiss
        self.isDismissible = isDismissible
        self.isRounded = isRounded
        self.haptic = haptic
        self.onDismiss = onDismiss
        self.content = { AnyView(content($0)) }
    }

    /// The standard layout: an optional icon, a title, an optional badge and message, and one optional button.
    public init(
        _ title: String,
        message: String? = nil,
        icon: String? = nil,
        badge: String? = nil,
        action: DropBannerAction? = nil,
        accent: Color = .accentColor,
        placement: DropBannerPlacement = .pinned,
        background: (any ShapeStyle)? = nil,
        colorScheme: ColorScheme? = nil,
        autoDismiss: TimeInterval? = nil,
        isDismissible: Bool = true,
        isRounded: Bool = true,
        haptic: DropBannerHaptic = .none,
        onDismiss: (() -> Void)? = nil
    ) {
        self.init(placement: placement, background: background, colorScheme: colorScheme, autoDismiss: autoDismiss,
                  isDismissible: isDismissible, isRounded: isRounded, haptic: haptic, onDismiss: onDismiss) { banner in
            DropBannerContent(title, message: message, icon: icon, badge: badge, action: action,
                              accent: accent, banner: banner)
        }
    }
}

extension DropBannerItem: Equatable {
    public static func == (a: DropBannerItem, b: DropBannerItem) -> Bool { a.id == b.id }
}
