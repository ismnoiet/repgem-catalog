//
//  Demos.swift
//  DropBannerDemo
//
//  Author: ismnoiet
//  Minimum supported: iOS 17 (macOS 14, visionOS 1)
//
//  Six example banners, all of the full-width "drop down" kind (pinned: joined to the top edge, the screen
//  slides down). Three use the standard layout (icon, title, message, button) and three are fully custom views
//  with very different shapes: a choice card, an undo bar and a thin reconnecting strip. All names, amounts and
//  files are fictional. Icons are SF Symbols. The colours come from DemoTones.swift: the library itself has
//  none, so you can paint a banner however you like.
//
import SwiftUI
import DropBanner

public enum DropBannerExample: String, CaseIterable, Identifiable {
    case region = "Region", success = "Success", error = "Error"
    case choice = "Choice"
    case undo = "Undo", reconnect = "Reconnect"

    public var id: String { rawValue }

    var symbol: String {
        switch self {
        case .region: "globe.asia.australia.fill"
        case .success: "checkmark.seal.fill"
        case .error: "wifi.slash"
        case .choice: "bell.badge.fill"
        case .undo: "arrow.uturn.backward.circle.fill"
        case .reconnect: "arrow.triangle.2.circlepath"
        }
    }

    /// Builds the banner. `report` receives the name of whatever the user tapped.
    func makeItem(report: @escaping (String) -> Void) -> DropBannerItem {
        switch self {
        case .region:
            return DropBannerItem(.light) { banner in
                HStack(spacing: 16) {
                    ZStack(alignment: .bottomTrailing) {
                        Image(systemName: "globe.asia.australia.fill").font(.system(size: 34))
                            .foregroundStyle(LinearGradient(
                                colors: [Color(red: 0.2, green: 0.55, blue: 0.2), DemoTone.light.accent],
                                startPoint: .top, endPoint: .bottom))
                        Image(systemName: "nosign")
                            .font(.system(size: 17, weight: .semibold))
                            .foregroundStyle(Color(red: 0.93, green: 0.2, blue: 0.3))
                            .background(Circle().fill(.white).padding(-1))
                            .offset(x: 6, y: 5)
                    }
                    DropBannerContent("Not available in your region",
                                      message: "You can still browse markets.\nTrading, deposits and sign-in are off here.",
                                      badge: "FR",
                                      action: .init("Learn more") { report("Learn more") },
                                      banner: banner)
                }
            }
        case .success:
            return DropBannerItem(
                "You're all set", message: "Your account has been verified.\nTrading and deposits are now enabled.",
                icon: "checkmark.seal.fill", action: .init("Start trading") { report("Start trading") },
                tone: .success)
        case .error:
            return DropBannerItem(
                "Connection lost", message: "We couldn't reach the server.\nCheck your connection and try again.",
                icon: "wifi.slash", action: .init("Retry") { report("Retry") },
                tone: .error)

        case .choice:
            return DropBannerItem(.automatic) { banner in
                ChoiceBanner(banner: banner, report: report)
            }
        case .undo:
            return DropBannerItem(.automatic, autoDismiss: 5, isDismissible: false) { banner in
                UndoBanner(banner: banner, accent: DemoTone.automatic.accent) { report("Undo") }
            }
        case .reconnect:
            return DropBannerItem(.warning, autoDismiss: 8, isDismissible: false) { banner in
                ReconnectBanner(banner: banner, accent: DemoTone.warning.accent) { report("Retry now") }
            }
        }
    }
}

// MARK: - Custom content

private struct ChoiceBanner: View {
    let banner: DropBannerContext
    let report: (String) -> Void

    var body: some View {
        VStack(alignment: .leading, spacing: 12) {
            HStack(spacing: 12) {
                Image(systemName: "bell.badge.fill").font(.system(size: 26)).foregroundStyle(.yellow)
                VStack(alignment: .leading, spacing: 2) {
                    Text("Turn on notifications?").font(.system(size: 14, weight: .semibold)).foregroundStyle(.primary)
                    Text("Get alerts for price moves and order fills.")
                        .font(.system(size: 12)).foregroundStyle(.secondary)
                }
            }
            HStack(spacing: 10) {
                choice("Not now", fill: AnyShapeStyle(Color.primary.opacity(0.12)), ink: AnyShapeStyle(Color.primary))
                // text and fill swap roles: the fill is the text colour, the text is the banner's own background
                choice("Allow", fill: AnyShapeStyle(Color.primary), ink: AnyShapeStyle(BackgroundStyle()))
            }
        }
    }

    private func choice(_ title: String, fill: AnyShapeStyle, ink: AnyShapeStyle) -> some View {
        Button { report(title); banner.dismiss() } label: {
            Text(title).font(.system(size: 14, weight: .semibold)).foregroundStyle(ink)
                .frame(maxWidth: .infinity).frame(height: 38)
                .background(Capsule().fill(fill))
        }
        .buttonStyle(.plain)
    }
}

/// One line and one word: the smallest useful banner.
private struct UndoBanner: View {
    let banner: DropBannerContext
    let accent: Color
    let onUndo: () -> Void

    var body: some View {
        HStack(spacing: 12) {
            Image(systemName: "archivebox.fill").foregroundStyle(.secondary)
            Text("Conversation archived").font(.system(size: 14, weight: .medium)).foregroundStyle(.primary)
            Spacer(minLength: 8)
            Button { onUndo(); banner.dismiss() } label: {
                Text("Undo").font(.system(size: 14, weight: .bold)).foregroundStyle(accent)
                    .padding(.horizontal, 6).padding(.vertical, 4)
            }
            .buttonStyle(.plain)
        }
    }
}

/// A thin status strip: a spinner, one line and a small button.
private struct ReconnectBanner: View {
    let banner: DropBannerContext
    let accent: Color
    let onRetry: () -> Void

    var body: some View {
        HStack(spacing: 10) {
            ProgressView().tint(accent)
            Text("Reconnecting…").font(.system(size: 13, weight: .semibold)).foregroundStyle(.primary)
            Spacer(minLength: 8)
            DropBannerPill("Retry now") { onRetry(); banner.dismiss() }
        }
    }
}

