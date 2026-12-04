//
//  DropBannerLayout.swift
//  DropBanner
//
//  Author: ismnoiet
//  Minimum supported: iOS 17 (macOS 14, visionOS 1)
//
//  The numbers behind the motion, kept apart from the views so they are easy to read and test.
//  One value, `progress` (0 = hidden above the screen, 1 = fully shown), drives everything.
//
import SwiftUI

enum DropBannerLayout {
    // MARK: Timing (seconds)
    static let showDuration: Double = 0.4
    static let hideDuration: Double = 0.4
    /// Replacing one banner with another: the old one leaves faster.
    static let swapDuration: Double = 0.25

    // MARK: Shape
    static let pinnedCorner: CGFloat = 24
    static let floatingCorner: CGFloat = 28
    static let floatingSide: CGFloat = 14
    static let floatingGap: CGFloat = 4
    /// Breathing room kept between a pinned banner and the screen it pushes down.
    static let pinnedGap: CGFloat = 14
    static let contentPadding: CGFloat = 18
    /// Room kept free on the trailing side for the close button.
    static let closeSlot: CGFloat = 22

    // MARK: Swipe up to dismiss
    static let dismissDistance: CGFloat = 40
    static let dismissPredicted: CGFloat = 120
    static let minimumDrag: CGFloat = 8

    /// How far a banner travels between hidden (progress 0) and shown (progress 1).
    static func travel(floating: Bool, height: CGFloat, safeTop: CGFloat) -> CGFloat {
        floating ? height + safeTop + floatingGap : height
    }

    /// The finger scrubs the show animation backwards: dragging up by `translation` takes progress down by
    /// `translation / travel`, so the banner follows the finger exactly and the screen, fade and scale move
    /// with it. A pull downwards is ignored.
    static func scrubbed(base: CGFloat, translation: CGFloat, travel: CGFloat) -> CGFloat {
        guard travel > 0 else { return base }
        return min(base, max(0, base + translation / travel))
    }

    static func shouldDismiss(translation: CGFloat, predictedEnd: CGFloat) -> Bool {
        translation < -dismissDistance || predictedEnd < -dismissPredicted
    }

    // MARK: Pinned banner (pushes the screen down)

    /// How far above its resting place the banner sits.
    static func hidden(progress: CGFloat, height: CGFloat) -> CGFloat { (1 - progress) * height }

    /// Extra top inset the screen needs. The screen already has `safeTop`, and the banner covers the
    /// status bar too, so the screen only needs more once the banner (plus its gap) is taller than that.
    static func pushInset(progress: CGFloat, height: CGFloat, safeTop: CGFloat) -> CGFloat {
        max(0, (height + pinnedGap) * progress - safeTop)
    }

    // MARK: Floating banner (overlays the screen)

    static func floatingOffset(progress: CGFloat, height: CGFloat, safeTop: CGFloat) -> CGFloat {
        -(1 - progress) * (height + safeTop + floatingGap)
    }

    static func floatingScale(progress: CGFloat, reduceMotion: Bool) -> CGFloat {
        reduceMotion ? 1 : 0.96 + 0.04 * progress
    }

    // MARK: Fading at the status bar

    /// How much of the banner must still show below the status bar before it starts to fade (points).
    static let edgeFade: CGFloat = 40

    /// Opacity for the part of a banner still visible below the status bar: 1 while there is plenty of it,
    /// easing to 0 as the last of it slides away. This makes the end of a swipe (or a hide) dissolve
    /// instead of a thin strip popping out of sight.
    static func edgeOpacity(visible: CGFloat) -> Double {
        let t = min(1, max(0, visible / edgeFade))
        return Double(t * t * (3 - 2 * t))
    }

    /// A pinned banner covers the status bar, so only the part below it counts as visible.
    static func pinnedOpacity(progress: CGFloat, height: CGFloat, safeTop: CGFloat) -> Double {
        edgeOpacity(visible: height * progress - safeTop)
    }

    /// A floating card is visible below the status bar line for as long as its bottom edge is under it.
    static func floatingOpacity(progress: CGFloat, height: CGFloat, safeTop: CGFloat) -> Double {
        edgeOpacity(visible: floatingGap + height - (1 - progress) * (height + safeTop + floatingGap))
    }

    // MARK: Animations

    static func showAnimation(reduceMotion: Bool) -> Animation {
        reduceMotion ? .easeInOut(duration: 0.2) : .timingCurve(0.2, 0.8, 0.2, 1, duration: showDuration)
    }

    /// Closing starts moving at once and eases to a stop out of sight, so it feels responsive. (An exact
    /// mirror of the show curve starts slowly and speeds up, which feels sluggish going up.)
    static func hideAnimation(reduceMotion: Bool, swap: Bool = false) -> Animation {
        if reduceMotion { return .easeInOut(duration: 0.2) }
        if swap { return .easeInOut(duration: swapDuration) }
        return .timingCurve(0.3, 0.55, 0.3, 1, duration: hideDuration)
    }

    /// After a swipe the banner is already moving, so it carries on: a quick ease-out over the distance left.
    static func releaseAnimation(progress: CGFloat, reduceMotion: Bool) -> Animation {
        .easeOut(duration: reduceMotion ? 0.2 : max(0.15, hideDuration * Double(progress)))
    }
}
