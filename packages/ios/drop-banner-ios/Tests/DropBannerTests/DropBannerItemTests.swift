//
//  DropBannerItemTests.swift
//  DropBannerTests
//
//  Author: ismnoiet
//
import XCTest
import SwiftUI
@testable import DropBanner

final class DropBannerItemTests: XCTestCase {

    func testEveryItemHasItsOwnIdentity() {
        let a = DropBannerItem("Hello")
        let b = DropBannerItem("Hello")
        XCTAssertNotEqual(a, b)
        XCTAssertEqual(a, a)
    }

    func testTheShortcutDefaultsToAPinnedDismissibleSilentBanner() {
        let item = DropBannerItem("Hello")
        XCTAssertEqual(item.placement, .pinned)
        XCTAssertTrue(item.isDismissible)
        XCTAssertTrue(item.isRounded)
        XCTAssertNil(item.autoDismiss)
        XCTAssertNil(item.colorScheme)
        XCTAssertEqual(item.haptic, DropBannerHaptic.none)
    }

    func testCustomContentKeepsItsSettings() {
        let item = DropBannerItem(placement: .floating, background: Color.red, colorScheme: .dark, autoDismiss: 5,
                                isDismissible: false, isRounded: false, haptic: .error) { _ in
            Text("Custom")
        }
        XCTAssertEqual(item.placement, .floating)
        XCTAssertEqual(item.autoDismiss, 5)
        XCTAssertFalse(item.isDismissible)
        XCTAssertFalse(item.isRounded)
        XCTAssertEqual(item.haptic, .error)
        XCTAssertEqual(item.colorScheme, .dark)
    }

    func testTheContentClosureCanBeBuiltWithTheItemsOwnContext() {
        let item = DropBannerItem(background: Color.black, colorScheme: .dark) { banner in
            Button("x", action: banner.dismiss).foregroundStyle(.primary)
        }
        var dismissed = 0
        _ = item.content(DropBannerContext(dismiss: { dismissed += 1 }))
        XCTAssertEqual(dismissed, 0)
    }

    func testTheActionClosesTheBannerUnlessToldNotTo() {
        XCTAssertTrue(DropBannerAction("Go") {}.dismisses)
        XCTAssertFalse(DropBannerAction("Go", dismisses: false) {}.dismisses)
    }
}
