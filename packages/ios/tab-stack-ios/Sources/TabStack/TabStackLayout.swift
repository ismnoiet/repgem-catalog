//
//  TabStackLayout.swift
//  TabStack
//
//  Author: ismnoiet
//  Minimum supported: iOS 17 (macOS 14, visionOS 1)
//
//  The numbers and the maths behind the stack. Every position is a plain function of the screen height,
//  the tab's index and one progress value (0 = stacked, 1 = open), so the view stays simple and this part
//  is easy to test.
//
import CoreGraphics

enum TabStackLayout {
    // Layout numbers, in points, for a 393 × 676 pt screen
    static let restSpacing: CGFloat = 49        // vertical distance between stacked tab tops
    static let bottomMargin: CGFloat = 20       // gap between the stack and the screen's bottom edge
    static let restBottomTab: CGFloat = 87      // last tab's top, measured up from the bottom edge
    static let pillInset: CGFloat = 79          // last tab's bar top from the bottom while another tab is open
    static let openFraction: CGFloat = 0.345    // open card top, as a fraction of the screen height
    static let sideInset: CGFloat = 17
    static let corner: CGFloat = 30
    static let topSlot: CGFloat = 60            // height of the main-action slot above the stack

    static func lerp(_ a: CGFloat, _ b: CGFloat, _ t: CGFloat) -> CGFloat { a + (b - a) * t }
    static func clamp(_ x: CGFloat) -> CGFloat { min(max(x, 0), 1) }

    /// Top edge of tab `index` when the stack is at rest.
    static func restTop(_ index: Int, count: Int, height: CGFloat) -> CGFloat {
        height - restBottomTab - CGFloat(count - 1 - index) * restSpacing
    }

    /// Top edge of the open card.
    static func openTop(height: CGFloat) -> CGFloat { height * openFraction }

    /// Where a tab ends up at progress 1: the open card, or the small bar at the bottom.
    static func endTop(isActive: Bool, height: CGFloat) -> CGFloat {
        isActive ? openTop(height: height) : height - pillInset
    }

    /// Where a tab is right now.
    static func cardTop(index: Int, count: Int, height: CGFloat, active: Int, progress: CGFloat) -> CGFloat {
        lerp(restTop(index, count: count, height: height),
             endTop(isActive: index == active, height: height),
             progress)
    }

    /// Tabs that are not staying dissolve quickly while sinking behind the pile.
    static func cardOpacity(progress: CGFloat, staysVisible: Bool) -> CGFloat {
        lerp(1, staysVisible ? 1 : 0, clamp(progress * 3))
    }

    /// How far the card's content has arrived (0 = hidden and blurred, 1 = sharp). Starts at 30 % of the open motion.
    static func contentProgress(_ progress: CGFloat) -> CGFloat { clamp((progress - 0.3) / 0.5) }

    /// Height of the visible window of a card. Every card's bottom edge stays at the bottom margin.
    static func visibleHeight(cardTop: CGFloat, height: CGFloat) -> CGFloat {
        max(40, height - bottomMargin - cardTop)
    }

    /// How far a finger has to travel to take the active tab from stacked to open.
    static func travel(active: Int, count: Int, height: CGFloat) -> CGFloat {
        max(1, restTop(active, count: count, height: height) - openTop(height: height))
    }

    /// Progress while dragging: follows the finger, with a light rubber band past either end
    /// (no rubber band with Reduce Motion, so the card never moves past its ends).
    static func dragProgress(start: CGFloat, translation: CGFloat, travel: CGFloat, reduceMotion: Bool = false) -> CGFloat {
        let raw = start - translation / travel
        let clamped = clamp(raw)
        return clamped + (raw - clamped) * rubberBand(reduceMotion: reduceMotion)
    }

    // MARK: Reduce Motion
    // With Reduce Motion on, the card still fades its content in and out, but nothing blurs, drifts, bounces
    // or stretches: the open and close motion is a short ease, and a drag stops at its ends.

    /// Length of the open and close animation with Reduce Motion on, in seconds.
    static let reducedDuration: Double = 0.2

    /// How much of a drag past either end is shown (a light rubber band, or none with Reduce Motion).
    static func rubberBand(reduceMotion: Bool) -> CGFloat { reduceMotion ? 0 : 0.15 }

    /// Blur radius of the content while it arrives, given `contentProgress` (0 = blurred, 1 = sharp).
    static func contentBlur(_ contentProgress: CGFloat, reduceMotion: Bool) -> CGFloat {
        reduceMotion ? 0 : (1 - contentProgress) * 10
    }

    /// How far below its place the content sits while it arrives, given `contentProgress`.
    static func contentShift(_ contentProgress: CGFloat, reduceMotion: Bool) -> CGFloat {
        reduceMotion ? 0 : (1 - contentProgress) * 18
    }

    /// Where a released drag settles: fully open or fully stacked, based on where it was heading.
    static func settledProgress(start: CGFloat, predictedTranslation: CGFloat, travel: CGFloat) -> CGFloat {
        start - predictedTranslation / travel > 0.5 ? 1 : 0
    }
}
