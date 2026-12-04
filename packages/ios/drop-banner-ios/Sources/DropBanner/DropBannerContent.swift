//
//  DropBannerContent.swift
//  DropBanner
//
//  Author: ismnoiet
//  Minimum supported: iOS 17 (macOS 14, visionOS 1)
//
//  The standard banner layout: icon, title, optional badge, message lines and one button. It uses the
//  system text colours (`.primary`, `.secondary`), so it reads well on any background once the banner's
//  `colorScheme` matches it. Use it as it is, or inside your own content.
//
import SwiftUI

public struct DropBannerContent<Icon: View>: View {
    private let title: String
    private let message: String?
    private let badge: String?
    private let action: DropBannerAction?
    private let banner: DropBannerContext
    private let icon: Icon

    /// `icon` can be any view (a custom image, an avatar).
    public init(
        _ title: String,
        message: String? = nil,
        badge: String? = nil,
        action: DropBannerAction? = nil,
        banner: DropBannerContext,
        @ViewBuilder icon: () -> Icon
    ) {
        self.title = title
        self.message = message
        self.badge = badge
        self.action = action
        self.banner = banner
        self.icon = icon()
    }

    public var body: some View {
        HStack(alignment: .center, spacing: 16) {
            icon
            VStack(alignment: .leading, spacing: 2) {
                HStack(spacing: 6) {
                    Text(title)
                        .font(.system(size: 14, weight: .semibold))
                        .foregroundStyle(.primary)
                    if let badge, !badge.isEmpty {
                        Text(badge)
                            .font(.system(size: 8, weight: .bold))
                            .foregroundStyle(.secondary)
                            .padding(.horizontal, 5).padding(.vertical, 2)
                            .background(Capsule().fill(Color.primary.opacity(0.12)))
                    }
                }
                if let message, !message.isEmpty {
                    ForEach(Array(message.split(separator: "\n").enumerated()), id: \.offset) { _, line in
                        Text(String(line))
                            .font(.system(size: 12))
                            .foregroundStyle(.secondary)
                    }
                }
                if let action {
                    DropBannerPill(action.title) {
                        action.handler()
                        if action.dismisses { banner.dismiss() }
                    }
                    .padding(.top, 6)
                }
            }
            Spacer(minLength: 0)
        }
    }
}

public extension DropBannerContent where Icon == AnyView {
    /// Shortcut with an SF Symbol name for the icon.
    init(
        _ title: String,
        message: String? = nil,
        icon: String? = nil,
        badge: String? = nil,
        action: DropBannerAction? = nil,
        accent: Color = .accentColor,
        banner: DropBannerContext
    ) {
        let symbol: AnyView = icon.map {
            AnyView(
                Image(systemName: $0)
                    .font(.system(size: 30))
                    .foregroundStyle(accent)
                    .frame(width: 36)
            )
        } ?? AnyView(EmptyView())
        self.init(title, message: message, badge: badge, action: action, banner: banner) { symbol }
    }
}

/// The small rounded button used inside banners. Handy in your own content too.
public struct DropBannerPill: View {
    private let title: String
    private let action: () -> Void

    public init(_ title: String, action: @escaping () -> Void) {
        self.title = title
        self.action = action
    }

    public var body: some View {
        Button(action: action) {
            Text(title)
                .font(.system(size: 12, weight: .semibold))
                .foregroundStyle(.primary)
                .padding(.horizontal, 12)
                .frame(height: 26)
                .background(Capsule().fill(Color.primary.opacity(0.12)))
        }
        .buttonStyle(.plain)
    }
}
