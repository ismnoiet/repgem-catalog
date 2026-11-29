//
//  TabStackMotionTests.swift
//  TabStackTests
//
//  Author: ismnoiet
//
//  Reduce Motion: the content still fades, but nothing blurs, drifts, bounces or stretches.
//
import XCTest
@testable import TabStack

final class TabStackMotionTests: XCTestCase {
    private typealias L = TabStackLayout

    func testContentBlursAndDriftsWhileItArrivesWhenMotionIsNormal() {
        XCTAssertEqual(L.contentBlur(0, reduceMotion: false), 10, accuracy: 0.001)
        XCTAssertEqual(L.contentBlur(0.5, reduceMotion: false), 5, accuracy: 0.001)
        XCTAssertEqual(L.contentBlur(1, reduceMotion: false), 0, accuracy: 0.001)
        XCTAssertEqual(L.contentShift(0, reduceMotion: false), 18, accuracy: 0.001)
        XCTAssertEqual(L.contentShift(1, reduceMotion: false), 0, accuracy: 0.001)
    }

    func testReduceMotionRemovesBlurAndDriftAtEveryStep() {
        for c in stride(from: CGFloat(0), through: 1, by: 0.25) {
            XCTAssertEqual(L.contentBlur(c, reduceMotion: true), 0, accuracy: 0.001)
            XCTAssertEqual(L.contentShift(c, reduceMotion: true), 0, accuracy: 0.001)
        }
    }

    func testReduceMotionKeepsTheFadeBecauseTheFadeIsProgressItself() {
        // the fade is driven by contentProgress, which does not depend on the setting
        XCTAssertEqual(L.contentProgress(0.55), 0.5, accuracy: 0.001)
    }

    func testReduceMotionDropsTheRubberBand() {
        XCTAssertEqual(L.rubberBand(reduceMotion: false), 0.15, accuracy: 0.001)
        XCTAssertEqual(L.rubberBand(reduceMotion: true), 0, accuracy: 0.001)
    }

    func testDraggingPastEitherEndStopsAtTheEndWithReduceMotion() {
        let travel: CGFloat = 400
        XCTAssertEqual(L.dragProgress(start: 0, translation: -2 * travel, travel: travel, reduceMotion: true), 1, accuracy: 0.001)
        XCTAssertEqual(L.dragProgress(start: 0, translation: travel, travel: travel, reduceMotion: true), 0, accuracy: 0.001)
    }

    func testDraggingInsideTheRangeIsTheSameWithOrWithoutReduceMotion() {
        let travel: CGFloat = 400
        for translation in stride(from: CGFloat(-400), through: 0, by: 100) {
            XCTAssertEqual(L.dragProgress(start: 0, translation: translation, travel: travel, reduceMotion: true),
                           L.dragProgress(start: 0, translation: translation, travel: travel, reduceMotion: false),
                           accuracy: 0.001)
        }
    }

    func testReducedAnimationIsShortAndQuickerThanTheSpringSettle() {
        XCTAssertGreaterThan(L.reducedDuration, 0)
        XCTAssertLessThanOrEqual(L.reducedDuration, 0.25)
    }
}
