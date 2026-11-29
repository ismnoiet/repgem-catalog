//
//  Examples.swift
//  TabStackDemo
//
//  Author: ismnoiet
//  Minimum supported: iOS 17 (macOS 14, visionOS 1)
//
//  Three real-world uses of TabStack, from 2 to 4 tabs. Tap or drag a tab up, drag it down or tap outside to close.
//
//    Home    4 tabs  a smart home: lights, climate, security and scenes under the room status
//    Wallet  3 tabs  a money app: activity, cards and spending limits under the balance
//    Ride    2 tabs  a ride request: the trip and safety tools under the driver's ETA
//
import SwiftUI
import TabStack

public enum TabStackExample: String, CaseIterable, Identifiable {
    case home = "Home", wallet = "Wallet", ride = "Ride"
    public var id: String { rawValue }
}

// MARK: - Showcase

public struct TabStackExamples: View {
    private let dark: Bool
    private let onBack: (() -> Void)?
    @State private var example: TabStackExample = .home

    public init(dark: Bool = true, onBack: (() -> Void)? = nil) {
        self.dark = dark
        self.onBack = onBack
    }

    public var body: some View {
        let background = dark ? Color.black : Color(white: 0.95)
        DemoScreen(title: "Tab Stack", dark: dark, background: background, scrolls: false, onBack: onBack) {
            Group {
                switch example {
                case .home: HomeExample()
                case .wallet: WalletExample()
                case .ride: RideExample()
                }
            }
            .id(example)                                    // a fresh stack for each example
            .overlay(alignment: .top) { switcher }
        }
        .environment(\.colorScheme, dark ? .dark : .light)
    }

    private var switcher: some View {
        HStack(spacing: 0) {
            ForEach(TabStackExample.allCases) { e in
                Text(e.rawValue)
                    .font(.system(size: 15, weight: .semibold))
                    .foregroundStyle(e == example ? Color.stackInkInverse : Color.stackInk.opacity(0.75))
                    .frame(maxWidth: .infinity, minHeight: 34)
                    .background(e == example ? Color.stackInk : Color.clear, in: Capsule())
                    .contentShape(Capsule())
                    .onTapGesture { withAnimation(.snappy(duration: 0.25)) { example = e } }
            }
        }
        .padding(4)
        .background(Color.stackInk.opacity(0.10), in: Capsule())
        .overlay(Capsule().strokeBorder(Color.stackInk.opacity(0.08)))
        .padding(.horizontal, 20)
        .padding(.top, 10)
    }
}

#Preview("Dark") { TabStackExamples() }
