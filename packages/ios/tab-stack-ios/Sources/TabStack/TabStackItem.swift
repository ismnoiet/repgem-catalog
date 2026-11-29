//
//  TabStackItem.swift
//  TabStack
//
//  Author: ismnoiet
//  Minimum supported: iOS 17 (macOS 14, visionOS 1)
//
import SwiftUI

/// One tab of a `TabStack`. A tab is three things you choose freely:
///
/// - `header`: any view shown on the tab (a title, an avatar and a name, a progress bar, anything).
/// - `accessory`: an optional view pinned to the right edge while the tab is closed. It fades out and the
///   close button takes its place when the tab opens, so accessories line up across all tabs.
/// - `content`: any view shown once the tab is open.
///
/// The title / icon / detail initialiser is only a shortcut for the most common case.
public struct TabStackItem: Identifiable {
    public let id = UUID()
    /// The card colour. Use `Color.stackTint(r, g, b)` to get a matching light-mode colour for free.
    public let tint: Color
    let header: AnyView
    let accessory: AnyView
    let content: AnyView

    /// Fully custom tab: pass any header, accessory and content.
    ///
    ///     TabStackItem(tint: .stackTint(0.17, 0.12, 0.24)) {
    ///         HStack { Avatar(user); Text(user.name) }
    ///     } accessory: {
    ///         Badge(count: unread)
    ///     } content: {
    ///         ChatView(user)
    ///     }
    public init<Header: View, Accessory: View, Content: View>(
        tint: Color,
        @ViewBuilder header: () -> Header,
        @ViewBuilder accessory: () -> Accessory,
        @ViewBuilder content: () -> Content
    ) {
        self.tint = tint
        self.header = AnyView(header())
        self.accessory = AnyView(accessory())
        self.content = AnyView(content())
    }

    /// Custom tab without an accessory.
    public init<Header: View, Content: View>(
        tint: Color,
        @ViewBuilder header: () -> Header,
        @ViewBuilder content: () -> Content
    ) {
        self.init(tint: tint, header: header, accessory: { EmptyView() }, content: content)
    }

    /// Shortcut: a title, an optional SF Symbol before it and an optional short status at the right.
    public init<Content: View>(_ title: String, icon: String? = nil, detail: String? = nil, tint: Color,
                               @ViewBuilder content: () -> Content) {
        self.init(tint: tint, header: {
            HStack(spacing: 8) {
                if let icon {
                    Image(systemName: icon)
                        .font(.system(size: 15, weight: .semibold))
                        .foregroundStyle(Color.stackInk.opacity(0.7))
                        .frame(width: 20)   // one width for every icon, so all titles start on the same line
                }
                Text(title)
            }
        }, accessory: {
            if let detail {
                Text(detail)
                    .font(.system(size: 14, weight: .medium))
                    .foregroundStyle(Color.stackInk.opacity(0.5))
            }
        }, content: content)
    }
}
