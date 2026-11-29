//
//  TabStackLayoutTests.swift
//  TabStackTests
//
//  Author: ismnoiet
//
import XCTest
@testable import TabStack

final class TabStackLayoutTests: XCTestCase {
    private let H: CGFloat = 676
    private typealias L = TabStackLayout

    func testRestingTabsAreSpacedEvenlyAndTheLastSitsAtTheBottomSlot() {
        let tops = (0..<4).map { L.restTop($0, count: 4, height: H) }
        XCTAssertEqual(tops[3], H - L.restBottomTab, accuracy: 0.001)
        for i in 1..<4 { XCTAssertEqual(tops[i] - tops[i - 1], L.restSpacing, accuracy: 0.001) }
    }

    func testCardTopRunsFromRestToEndAsProgressGoesFromZeroToOne() {
        let rest = L.restTop(1, count: 3, height: H)
        XCTAssertEqual(L.cardTop(index: 1, count: 3, height: H, active: 1, progress: 0), rest, accuracy: 0.001)
        XCTAssertEqual(L.cardTop(index: 1, count: 3, height: H, active: 1, progress: 1), L.openTop(height: H), accuracy: 0.001)
        // a tab that is not open ends at the small bar
        XCTAssertEqual(L.cardTop(index: 2, count: 3, height: H, active: 1, progress: 1), H - L.pillInset, accuracy: 0.001)
    }

    func testTabsThatLeaveDissolveAndTabsThatStayDoNot() {
        XCTAssertEqual(L.cardOpacity(progress: 0, staysVisible: false), 1, accuracy: 0.001)
        XCTAssertEqual(L.cardOpacity(progress: 1, staysVisible: false), 0, accuracy: 0.001)
        XCTAssertEqual(L.cardOpacity(progress: 1, staysVisible: true), 1, accuracy: 0.001)
        // gone before the card is a third of the way open
        XCTAssertEqual(L.cardOpacity(progress: 0.34, staysVisible: false), 0, accuracy: 0.001)
    }

    func testContentArrivesAfterThirtyPercentAndIsSharpAtEightyPercent() {
        XCTAssertEqual(L.contentProgress(0.2), 0, accuracy: 0.001)
        XCTAssertEqual(L.contentProgress(0.55), 0.5, accuracy: 0.001)
        XCTAssertEqual(L.contentProgress(0.8), 1, accuracy: 0.001)
        XCTAssertEqual(L.contentProgress(1), 1, accuracy: 0.001)
    }

    func testEveryCardKeepsItsBottomAtTheMarginAndNeverGetsTooSmall() {
        let top = L.restTop(2, count: 3, height: H)
        XCTAssertEqual(top + L.visibleHeight(cardTop: top, height: H), H - L.bottomMargin, accuracy: 0.001)
        XCTAssertEqual(L.visibleHeight(cardTop: H, height: H), 40, accuracy: 0.001)
    }

    func testDraggingUpOpensAndFollowsTheFinger() {
        let travel = L.travel(active: 2, count: 3, height: H)
        XCTAssertEqual(L.dragProgress(start: 0, translation: 0, travel: travel), 0, accuracy: 0.001)
        XCTAssertEqual(L.dragProgress(start: 0, translation: -travel / 2, travel: travel), 0.5, accuracy: 0.001)
        XCTAssertEqual(L.dragProgress(start: 1, translation: travel / 2, travel: travel), 0.5, accuracy: 0.001)
    }

    func testDraggingPastEitherEndOnlyMovesAFifteenthOfTheWay() {
        let travel: CGFloat = 400
        // 100 % past the open end: raw 2.0, clamped 1.0, so 1.0 + 1.0 * 0.15
        XCTAssertEqual(L.dragProgress(start: 0, translation: -2 * travel, travel: travel), 1.15, accuracy: 0.001)
        XCTAssertEqual(L.dragProgress(start: 0, translation: travel, travel: travel), -0.15, accuracy: 0.001)
    }

    func testReleaseSettlesToWhicheverEndTheDragWasHeadingFor() {
        let travel: CGFloat = 400
        XCTAssertEqual(L.settledProgress(start: 0, predictedTranslation: -300, travel: travel), 1)
        XCTAssertEqual(L.settledProgress(start: 0, predictedTranslation: -100, travel: travel), 0)
        XCTAssertEqual(L.settledProgress(start: 1, predictedTranslation: 300, travel: travel), 0)
        XCTAssertEqual(L.settledProgress(start: 1, predictedTranslation: 50, travel: travel), 1)
    }

    func testTravelIsNeverZeroEvenOnATinyScreen() {
        XCTAssertGreaterThanOrEqual(L.travel(active: 0, count: 5, height: 10), 1)
    }
}
