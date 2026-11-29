//
//  TabStack.swift
//  TabStack
//
//  Author: ismnoiet
//  Minimum supported: iOS 17 (macOS 14, visionOS 1)
//
//  Tabs sit in a stack at the bottom of the screen. Tap or drag a tab up and it grows into a full card
//  while the other tabs dissolve; the last tab stays as a bar at the bottom. Drag the card back down,
//  tap outside it, or tap the X to return to the stack. Everything is driven by one number
//  (0 = stacked, 1 = open), so a drag follows your finger and a release springs the rest of the way.
//  Cards only move and resize their window, their content is laid out once, so it stays smooth.
//  With Reduce Motion on, the springs become a short ease and the blur, drift and rubber band are dropped.
//
//      TabStack(tabs: [
//          TabStackItem("Queue", icon: "music.note.list", detail: "6", tint: .stackTint(0.17, 0.12, 0.24)) { QueueView() },
//          TabStackItem("Lyrics", icon: "text.quote", tint: .stackTint(0.14, 0.10, 0.20)) { LyricsView() },
//          TabStackItem("Devices", icon: "airplayaudio", tint: .stackTint(0.10, 0.12, 0.22)) { DevicesView() },
//      ], background: { Backdrop() }, top: { PlayButton() })
//
//  Tabs are not limited to a title: pass any header, accessory and content views with
//  TabStackItem(tint:header:accessory:content:). `background` fills the screen behind the stack. `top` is optional: a 60 pt tall slot just above the
//  stack for a main action. Light and dark follow the appearance the view is shown in.
//
import SwiftUI

public struct TabStack<Background: View, Top: View>: View {
    private typealias L = TabStackLayout

    private let tabs: [TabStackItem]
    private let background: Background
    private let top: Top

    /// Index of the tab that is open (or being dragged open)
    @State private var active = 0
    /// 0 = resting stack, 1 = `active` fully open. Follows the finger while dragging.
    @State private var progress: CGFloat = 0
    @State private var dragging = false
    @State private var dragStartProgress: CGFloat = 0
    @State private var dragIgnored = false
    /// The system Reduce Motion setting: no bounce, blur or drift, just a short ease and a fade
    @Environment(\.accessibilityReduceMotion) private var reduceMotion

    // Motion: opening takes about 0.4 s with a small overshoot and settles by about 0.6 s;
    // closing takes about 0.35 s with no overshoot
    private var motion: Animation? {
        if dragging { return nil }
        if reduceMotion { return .easeInOut(duration: L.reducedDuration) }
        return progress == 0
            ? .spring(response: 0.38, dampingFraction: 0.92)
            : .spring(response: 0.42, dampingFraction: 0.72)
    }

    public init(tabs: [TabStackItem], @ViewBuilder background: () -> Background, @ViewBuilder top: () -> Top) {
        self.tabs = tabs
        self.background = background()
        self.top = top()
    }

    public var body: some View {
        GeometryReader { geo in
            let H = geo.size.height
            let W = geo.size.width

            ZStack(alignment: .topLeading) {
                background

                // The main action never fades: the opening card simply slides over it.
                top
                    .frame(width: W - L.sideInset * 2, height: L.topSlot)
                    .offset(x: L.sideInset, y: L.restTop(0, count: tabs.count, height: H) - 21 - L.topSlot)

                // Tapping anywhere outside the open card closes it
                if progress > 0.01 {
                    Color.clear
                        .contentShape(Rectangle())
                        .onTapGesture { close() }
                }

                ForEach(tabs.indices, id: \.self) { i in
                    card(i, W: W, H: H)
                        .gesture(drag(for: i, H: H))
                        .onTapGesture { tap(i) }
                }
            }
            .frame(width: W, height: H, alignment: .topLeading)
        }
        .ignoresSafeArea()
        .background(Color.stackBackdrop)
    }

    // MARK: Card (a pure function of `active` + `progress`)

    @ViewBuilder
    private func card(_ i: Int, W: CGFloat, H: CGFloat) -> some View {
        let tab = tabs[i]
        let p = progress
        let isActive = i == active
        let isPill = !isActive && i == tabs.count - 1       // the last tab is the only one that stays visible
        let staysVisible = isActive || isPill

        let cardTop = L.cardTop(index: i, count: tabs.count, height: H, active: active, progress: p)
        let opacity = L.cardOpacity(progress: p, staysVisible: staysVisible)
        // Content arrives (and leaves) as a blur-to-sharp fade, tied to progress
        let c = L.contentProgress(p)
        let fullHeight = H * (1 - L.openFraction) + 90      // content is laid out once at this size
        let visibleHeight = L.visibleHeight(cardTop: cardTop, height: H)
        let interactive = p < 0.5 || staysVisible

        VStack(alignment: .leading, spacing: 0) {
            HStack(spacing: 8) {
                // Any header view; plain Text picks up the default title style and can override it
                tab.header
                    .font(.system(size: 20, weight: .semibold))
                    .foregroundStyle(Color.stackInk.opacity(0.95))
                Spacer()
                // The accessory and the close button share one spot, so every accessory stays on the right edge
                // and lines up across all tabs; the accessory fades out as the close button fades in.
                ZStack(alignment: .trailing) {
                    tab.accessory
                        .opacity(isActive ? Double(1 - c) : 1)
                    if isActive {
                        Button { close() } label: {
                            Image(systemName: "xmark")
                                .font(.system(size: 12, weight: .bold))
                                .foregroundStyle(Color.stackInk.opacity(0.7))
                                .frame(width: 30, height: 30)
                                .background(Color.stackInk.opacity(0.08), in: Circle())
                        }
                        .opacity(Double(c))
                    }
                }
            }
            .frame(height: 30)
            .padding(.horizontal, 14)
            .padding(.top, 12)

            if isActive && p > 0 {
                tab.content
                    .frame(height: H * (1 - L.openFraction) - 62)
                    .opacity(Double(c))
                    .blur(radius: L.contentBlur(c, reduceMotion: reduceMotion))
                    .offset(y: L.contentShift(c, reduceMotion: reduceMotion))
                    .padding(.top, 10)
                    .transition(.identity)
            }
            Spacer(minLength: 0)
        }
        .frame(width: W - L.sideInset * 2, height: fullHeight, alignment: .top)
        .frame(height: visibleHeight, alignment: .top)       // only this clip window animates
        .background(tab.tint)
        .clipShape(RoundedRectangle(cornerRadius: L.corner, style: .continuous))
        .overlay(
            RoundedRectangle(cornerRadius: L.corner, style: .continuous)
                .strokeBorder(Color.stackInk.opacity(0.09), lineWidth: 1)
        )
        // Moves with offset only, so nothing re-lays out while animating
        .offset(x: L.sideInset, y: cardTop)
        .opacity(Double(opacity))
        .allowsHitTesting(interactive)
        .zIndex(Double(i + 1))
        .animation(motion, value: progress)
        .animation(motion, value: active)
    }

    // MARK: Interaction

    private func close() { progress = 0 }

    private func tap(_ i: Int) {
        if progress == 0 {
            active = i
            progress = 1
        } else if i != active {
            active = i              // tapping the bottom bar swaps the open tab
        }
    }

    private func drag(for i: Int, H: CGFloat) -> some Gesture {
        DragGesture(minimumDistance: 6)
            .onChanged { value in
                if !dragging && !dragIgnored {
                    if progress > 0 && i != active { dragIgnored = true; return }
                    dragStartProgress = progress
                    if progress == 0 { active = i }
                    dragging = true
                }
                guard dragging else { return }
                let travel = L.travel(active: active, count: tabs.count, height: H)
                progress = L.dragProgress(start: dragStartProgress, translation: value.translation.height, travel: travel,
                                        reduceMotion: reduceMotion)
            }
            .onEnded { value in
                defer { dragIgnored = false }
                guard dragging else { return }
                let travel = L.travel(active: active, count: tabs.count, height: H)
                dragging = false
                progress = L.settledProgress(start: dragStartProgress,
                                             predictedTranslation: value.predictedEndTranslation.height, travel: travel)
            }
    }
}

public extension TabStack where Top == EmptyView {
    /// Without a main action above the stack.
    init(tabs: [TabStackItem], @ViewBuilder background: () -> Background) {
        self.init(tabs: tabs, background: background, top: { EmptyView() })
    }
}
