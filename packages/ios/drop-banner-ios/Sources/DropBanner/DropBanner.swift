//
//  DropBanner.swift
//  DropBanner
//
//  Author: ismnoiet
//  Minimum supported: iOS 17 (macOS 14, visionOS 1)
//
//  A banner that drops in from the top of the screen. A *pinned* banner is full width, joined to the top
//  edge and behind the status bar, and your screen slides down to make room. A *floating* banner is a
//  rounded card that lands over your screen.
//  Everything is driven by one number (0 = hidden, 1 = shown), the banner is laid out once at its
//  natural height and only slides, so it stays smooth. With Reduce Motion on, the slide becomes a short
//  fade-ease and the scale is dropped.
//
//      struct Root: View {
//          @State private var banner: DropBannerItem?
//
//          var body: some View {
//              HomeScreen(onOffline: {
//                  banner = DropBannerItem("Connection lost", message: "Check your connection.",
//                                          icon: "wifi.slash", placement: .floating,
//                                          background: Color.red, colorScheme: .dark)
//              })
//              .dropBanner(item: $banner)
//          }
//      }
//
//  Set the binding to an item to show it, to `nil` to hide it, or to another item to swap. Content can be
//  any view: build it with DropBannerItem(placement:background:colorScheme:autoDismiss:content:).
//
import SwiftUI

public extension View {
    /// Shows a banner from the top of this view while `item` is not `nil`.
    ///
    /// - Parameters:
    ///   - item: The banner to show. Set it to `nil` to hide it. Closing it from the banner itself
    ///     (X, swipe, timer, `dismiss()`) sets it to `nil` for you.
    ///   - adjustsStatusBar: Keep the status bar readable on a pinned banner: dark text on a light banner,
    ///     light text on a dark one, whatever your app is using. On by default. Your own screen keeps its
    ///     colours; only the status bar changes. Turn it off if you manage the status bar yourself.
    func dropBanner(item: Binding<DropBannerItem?>, adjustsStatusBar: Bool = true) -> some View {
        modifier(DropBannerModifier(item: item, adjustsStatusBar: adjustsStatusBar))
    }
}

private struct DropBannerHeightKey: PreferenceKey {
    static var defaultValue: CGFloat = 0
    static func reduce(value: inout CGFloat, nextValue: () -> CGFloat) { value = nextValue() }
}

private struct DropBannerTopKey: PreferenceKey {
    static var defaultValue: CGFloat = 0
    static func reduce(value: inout CGFloat, nextValue: () -> CGFloat) { value = nextValue() }
}

struct DropBannerModifier: ViewModifier {
    private typealias L = DropBannerLayout

    @Binding var item: DropBannerItem?
    let adjustsStatusBar: Bool

    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    @Environment(\.colorScheme) private var colorScheme
    /// The app's own colour scheme, remembered while the status bar is being overridden.
    @State private var baseScheme: ColorScheme?

    /// The banner being drawn. Lags behind `item` while the last one leaves.
    @State private var shown: DropBannerItem?
    /// 0 = hidden above the screen, 1 = fully shown
    @State private var progress: CGFloat = 0
    /// Opacity multiplier. Always 1, except with Reduce Motion on: then the banner does not slide at all, it
    /// stays at its resting place and this fades it in and out.
    @State private var fade: CGFloat = 1
    /// Progress when the current swipe began, or `nil` when no swipe is going on.
    @State private var scrubBase: CGFloat?
    @State private var height: CGFloat = 160
    @State private var safeTop: CGFloat = 0

    func body(content: Content) -> some View {
        let pinned = (shown?.placement ?? .pinned) == .pinned
        content
            // Overriding the scheme for the status bar must not recolour the app: keep its own scheme.
            .environment(\.colorScheme, baseScheme ?? colorScheme)
            .safeAreaInset(edge: .top, spacing: 0) {
                // Pushes the screen down by the banner's height (pinned only).
                Color.clear.frame(height: pinned ? L.pushInset(progress: progress, height: height, safeTop: safeTop) : 0)
            }
            .background(
                GeometryReader { Color.clear.preference(key: DropBannerTopKey.self, value: $0.safeAreaInsets.top) }
                    .ignoresSafeArea()
            )
            .onPreferenceChange(DropBannerTopKey.self) { safeTop = resolvedTop($0) }
            .overlay(alignment: .top) {
                if let shown {
                    bannerLayer(shown)
                        .ignoresSafeArea(edges: .top)
                }
            }
            .preferredColorScheme(statusBarScheme)
            .onChange(of: colorScheme) { _, new in if statusBarScheme == nil { baseScheme = new } }
            .onAppear {
                if baseScheme == nil { baseScheme = colorScheme }
                if let item { present(item) }
            }
            .onChange(of: item?.id) { _, _ in sync() }
            .task(id: shown?.id) { await runTimer() }
    }

    /// The app's own colour scheme, even while the status bar is being overridden.
    private var scheme: ColorScheme { baseScheme ?? colorScheme }

    /// The scheme that makes the status bar contrast with a pinned banner, or `nil` to leave it alone.
    /// It stays on for as long as the banner is on screen, so the bar only changes back once it has left.
    private var statusBarScheme: ColorScheme? {
        guard adjustsStatusBar, let banner = shown, banner.placement == .pinned else { return nil }
        guard let wanted = banner.colorScheme, wanted != scheme else { return nil }
        return wanted
    }

    // MARK: Banner layer

    @ViewBuilder
    private func bannerLayer(_ banner: DropBannerItem) -> some View {
        let floating = banner.placement == .floating
        let id = banner.id
        let appearance = banner.colorScheme ?? scheme
        let context = DropBannerContext(dismiss: { dismiss(id) })

        ZStack(alignment: .topTrailing) {
            banner.content(context)
                .padding(.horizontal, L.contentPadding + (floating ? 0 : 6))
                .padding(.vertical, L.contentPadding)
                .padding(.trailing, banner.isDismissible ? L.closeSlot : 0)
                .frame(maxWidth: .infinity, alignment: .leading)

            if banner.isDismissible {
                Button { dismiss(id) } label: {
                    Image(systemName: "xmark")
                        .font(.system(size: 11, weight: .bold))
                        .foregroundStyle(.secondary)
                        .frame(width: 26, height: 26)
                        .background(Circle().fill(Color.primary.opacity(0.1)))
                        .contentShape(Circle())
                }
                .buttonStyle(.plain)
                .accessibilityLabel("Dismiss")
                .padding(.top, 10)
                .padding(.trailing, floating ? 14 : 20)
            }
        }
        .padding(.top, floating ? 0 : safeTop)
        .background {
            // A soft shadow and a hairline edge keep the banner readable on any background, light or dark.
            shape(floating, rounded: banner.isRounded).fill(banner.background)
                .shadow(color: .black.opacity(appearance == .dark ? 0.35 : 0.14), radius: floating ? 18 : 12, y: floating ? 8 : 5)
        }
        .overlay { shape(floating, rounded: banner.isRounded).stroke(Color.primary.opacity(0.08), lineWidth: 1) }
        // Your content is drawn in the scheme you chose, so the system colours read well on your background.
        .environment(\.colorScheme, appearance)
        .accessibilityElement(children: .contain)
        .accessibilityAction(.escape) { if banner.isDismissible { dismiss(id) } }
        // Always laid out at its natural height, so measuring never fights the animation.
        .fixedSize(horizontal: false, vertical: true)
        .background(
            GeometryReader { Color.clear.preference(key: DropBannerHeightKey.self, value: $0.size.height) }
        )
        .onPreferenceChange(DropBannerHeightKey.self) { if $0 > 1 { height = $0 } }
        .modifier(Placement(floating: floating, progress: progress, fade: fade, height: height,
                            safeTop: safeTop, reduceMotion: reduceMotion))
        .gesture(swipe(id, floating: floating), including: banner.isDismissible ? .all : .none)
        .allowsHitTesting(item?.id == id)
    }

    private func shape(_ floating: Bool, rounded: Bool) -> some Shape {
        let top = rounded && floating ? L.floatingCorner : 0
        let bottom = rounded ? (floating ? L.floatingCorner : L.pinnedCorner) : 0
        return UnevenRoundedRectangle(
            topLeadingRadius: top, bottomLeadingRadius: bottom,
            bottomTrailingRadius: bottom, topTrailingRadius: top,
            style: .continuous)
    }

    /// Slides, fades and scales the banner according to `progress`.
    private struct Placement: ViewModifier {
        let floating: Bool
        let progress: CGFloat
        let fade: CGFloat
        let height: CGFloat
        let safeTop: CGFloat
        let reduceMotion: Bool

        func body(content: Content) -> some View {
            if floating {
                content
                    .padding(.horizontal, L.floatingSide)
                    .padding(.top, safeTop + L.floatingGap)
                    .scaleEffect(L.floatingScale(progress: progress, reduceMotion: reduceMotion), anchor: .top)
                    .offset(y: L.floatingOffset(progress: progress, height: height, safeTop: safeTop))
                    .opacity(L.floatingOpacity(progress: progress, height: height, safeTop: safeTop) * Double(fade))
            } else {
                content
                    .offset(y: -L.hidden(progress: progress, height: height))
                    .opacity(L.pinnedOpacity(progress: progress, height: height, safeTop: safeTop) * Double(fade))
            }
        }
    }

    /// Swiping up plays the show animation backwards under the finger: the banner, the screen below it, the
    /// fade and the scale all follow `progress`. On release it either carries on out or springs back.
    private func swipe(_ id: UUID, floating: Bool) -> some Gesture {
        DragGesture(minimumDistance: L.minimumDrag, coordinateSpace: .global)
            .onChanged { v in
                // With Reduce Motion on nothing slides: the swipe is only a gesture to close, decided on release.
                guard !reduceMotion else { return }
                let base = scrubBase ?? progress
                scrubBase = base
                let travel = L.travel(floating: floating, height: height, safeTop: safeTop)
                var transaction = Transaction()
                transaction.disablesAnimations = true
                withTransaction(transaction) {
                    progress = L.scrubbed(base: base, translation: v.translation.height, travel: travel)
                }
            }
            .onEnded { v in
                let base = scrubBase ?? 1
                scrubBase = nil
                if L.shouldDismiss(translation: v.translation.height, predictedEnd: v.predictedEndTranslation.height) {
                    dismiss(id)
                } else if !reduceMotion {
                    withAnimation(.spring(response: 0.3, dampingFraction: 0.8)) { progress = base }
                }
            }
    }

    /// Changes state without animating it.
    private func snap(_ changes: () -> Void) {
        var transaction = Transaction()
        transaction.disablesAnimations = true
        withTransaction(transaction, changes)
    }

    // MARK: State changes

    /// `item` changed from outside (or from `dismiss`): show, swap or hide.
    private func sync() {
        guard let new = item else { hide(); return }
        if shown != nil, shown?.id != new.id {
            // swap: the old banner leaves quickly, then the new one drops in
            if reduceMotion {
                withAnimation(L.hideAnimation(reduceMotion: true)) { fade = 0 }
            } else {
                withAnimation(L.hideAnimation(reduceMotion: false, swap: true)) { progress = 0 }
            }
            Task { @MainActor in
                try? await Task.sleep(nanoseconds: UInt64(L.swapDuration * 1_000_000_000) + 10_000_000)
                if item?.id == new.id { present(new) }
            }
        } else if shown == nil {
            present(new)
        }
    }

    private func present(_ new: DropBannerItem) {
        if reduceMotion { snap { fade = 0 } }
        shown = new
        scrubBase = nil
        new.haptic.perform()
        Task { @MainActor in
            await Task.yield() // let the banner lay out once, so its height is known
            if reduceMotion {
                // No slide: it appears in its resting place, the screen makes room at once, and it fades in.
                snap { progress = 1 }
                withAnimation(L.showAnimation(reduceMotion: true)) { fade = 1 }
            } else {
                withAnimation(L.showAnimation(reduceMotion: false)) { progress = 1 }
            }
        }
    }

    private func hide() {
        let leaving = shown?.id
        if reduceMotion {
            // No slide: fade out where it is, then the screen gives the room back at once.
            withAnimation(L.hideAnimation(reduceMotion: true), completionCriteria: .logicallyComplete) {
                fade = 0
            } completion: {
                if item == nil, shown?.id == leaving {
                    snap { progress = 0 }
                    shown = nil
                    fade = 1
                }
            }
            return
        }
        // Fully shown: play the show animation backwards. Already moving (a swipe, or an interrupted
        // show): carry on from where it is.
        let animation = progress > 0.999
            ? L.hideAnimation(reduceMotion: reduceMotion)
            : L.releaseAnimation(progress: progress, reduceMotion: reduceMotion)
        withAnimation(animation, completionCriteria: .logicallyComplete) {
            progress = 0
        } completion: {
            if item == nil, shown?.id == leaving { shown = nil }
        }
    }

    /// A close that came from the banner: tell the app, then hide.
    private func dismiss(_ id: UUID) {
        guard item?.id == id else { return }
        let callback = item?.onDismiss
        item = nil
        callback?()
    }

    private func runTimer() async {
        guard let current = shown, let seconds = current.autoDismiss else { return }
        try? await Task.sleep(nanoseconds: UInt64(seconds * 1_000_000_000))
        if !Task.isCancelled { dismiss(current.id) }
    }

    /// Some hosts report no top inset; fall back to the window's, then to a typical phone value.
    private func resolvedTop(_ reported: CGFloat) -> CGFloat {
        var top = reported
        #if canImport(UIKit) && !os(visionOS)
        if top < 1 {
            let window = UIApplication.shared.connectedScenes
                .compactMap { $0 as? UIWindowScene }
                .flatMap(\.windows)
                .first { $0.isKeyWindow }
            top = window?.safeAreaInsets.top ?? 0
        }
        #endif
        return top
    }
}
