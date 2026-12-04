//
//  Examples.swift
//  DropBannerDemo
//
//  Author: ismnoiet
//  Minimum supported: iOS 17 (macOS 14, visionOS 1)
//
//  Six real-world banners on one screen. Tap a button to drop one in, tap it again (or the X, or swipe up)
//  to close it, and tap a different one to swap.
//
//  Every example is a full-width banner joined to the top edge (pinned): the screen slides down to make room.
//    Region, Success, Error             the standard layout (icon, title, message, button)
//    everything else                    custom content: a different layout in each
//
import SwiftUI
import DropBanner

// MARK: - Showcase

public struct DropBannerExamples: View {
    private let dark: Bool
    private let onBack: (() -> Void)?
    @State private var banner: DropBannerItem?
    @State private var active: DropBannerExample?

    public init(dark: Bool = true, onBack: (() -> Void)? = nil) {
        self.dark = dark
        self.onBack = onBack
    }

    private var ink: Color { dark ? .white : Color(white: 0.1) }

    public var body: some View {
        DemoScreen(title: "Drop Banner", dark: dark,
                   background: dark ? Color(red: 0.03, green: 0.035, blue: 0.05) : Color(white: 0.96),
                   onBack: onBack) {
            VStack(spacing: 12) {
                LazyVGrid(columns: [GridItem(.flexible()), GridItem(.flexible())], spacing: 10) {
                    ForEach(DropBannerExample.allCases) { example in
                        Button { toggle(example) } label: {
                            HStack(spacing: 8) {
                                Image(systemName: example.symbol)
                                Text(example.rawValue)
                            }
                            .font(.system(size: 15, weight: .semibold))
                            .foregroundStyle(active == example ? (dark ? .black : .white) : ink)
                            .frame(maxWidth: .infinity).frame(height: 46)
                            .background(Capsule().fill(active == example ? ink : ink.opacity(0.12)))
                        }
                        .buttonStyle(.plain)
                    }
                }
            }
            .padding(.horizontal, 20)
        }
        .dropBanner(item: $banner)
        .onChange(of: banner?.id) { _, id in
            if id == nil { active = nil }
        }
    }

    private func toggle(_ example: DropBannerExample) {
        if active == example { banner = nil; return }
        let item = example.makeItem { _ in }
        active = example
        banner = item
    }
}

#Preview("Dark") { DropBannerExamples() }
#Preview("Light") { DropBannerExamples(dark: false) }
