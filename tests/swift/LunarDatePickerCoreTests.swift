import Foundation
import XCTest
@testable import LunarDatePickerCore

final class LunarDatePickerCoreTests: XCTestCase {
  func testCalendarDayFixturesAcrossFixedOffsetsAndDaylightSavingTime() throws {
    let fixture = try loadFixture()
    let cases = try XCTUnwrap(fixture["calendarDays"] as? [[String: Any]])
    XCTAssertEqual(cases.count, 6)

    for testCase in cases {
      let instantString = try XCTUnwrap(testCase["instant"] as? String)
      let instant = try XCTUnwrap(ISO8601DateFormatter().date(from: instantString))
      let timeZone = try timeZone(from: testCase)
      let expectedDate = try XCTUnwrap(testCase["expectedDate"] as? String)

      let components = PickerCalendarDateCodec.dateParts(at: instant, timeZone: timeZone)
      let expectedDateParts = expectedDate.split(separator: "-").compactMap { Int($0) }
      XCTAssertEqual(components.year, expectedDateParts[0])
      XCTAssertEqual(components.month, expectedDateParts[1])
      XCTAssertEqual(components.day, expectedDateParts[2])
      if let expectedHour = testCase["expectedHour"] as? Int {
        XCTAssertEqual(components.hour, expectedHour)
        XCTAssertEqual(components.minute, testCase["expectedMinute"] as? Int)
      }
    }
  }

  func testDateStringRoundTripPreservesCalendarDayAndRejectsInvalidLeapDay() throws {
    let timeZone = try XCTUnwrap(TimeZone(secondsFromGMT: 7 * 3_600))
    let date = try XCTUnwrap(PickerCalendarDateCodec.dateFromString("29/02/2024", timeZone: timeZone))
    XCTAssertEqual(PickerCalendarDateCodec.stringFromDate(date, timeZone: timeZone), "29/02/2024")
    XCTAssertNil(PickerCalendarDateCodec.dateFromString("29/02/2023", timeZone: timeZone))
  }

  func testLunarCalculatorMatchesExternalYearBoundaryAndLeapMonthFixtures() throws {
    let fixture = try loadFixture()
    let cases = try XCTUnwrap(fixture["lunarDates"] as? [[String: Any]])
    XCTAssertEqual(cases.count, 11)

    for testCase in cases {
      let timeZone = try timeZone(from: testCase)
      let dateString = try XCTUnwrap(testCase["date"] as? String)
      let date = try XCTUnwrap(PickerCalendarDateCodec.dateFromString(dateString, timeZone: timeZone))
      let components = PickerCalendarDateCodec.dateParts(at: date, timeZone: timeZone)
      let expected = try XCTUnwrap(testCase["expected"] as? [String: Int])
      let result = LunarCalculator.calculate(
        day: try XCTUnwrap(components.day),
        month: try XCTUnwrap(components.month),
        year: try XCTUnwrap(components.year),
        timeZoneOffsetHours: (testCase["offsetHours"] as? Double) ?? 0
      )

      XCTAssertEqual(result.day, expected["day"], dateString)
      XCTAssertEqual(result.month, expected["month"], dateString)
      XCTAssertEqual(result.year, expected["year"], dateString)
    }
  }

  func testGregorianPickerCalendarMatchesDateStringsWithNonGregorianDeviceCalendar() throws {
    let timeZone = try XCTUnwrap(TimeZone(secondsFromGMT: 7 * 3_600))
    let pickerCalendar = PickerCalendarDateCodec.gregorianCalendar(
      timeZone: timeZone,
      locale: Locale(identifier: "vi_VN")
    )
    let selectedDay = try date("26/09/2026", timeZone: timeZone)
    var nonGregorianCalendar = Calendar(identifier: .islamicCivil)
    nonGregorianCalendar.timeZone = timeZone

    XCTAssertNotEqual(nonGregorianCalendar.dateComponents([.year], from: selectedDay).year, 2026)
    XCTAssertEqual(pickerCalendar.identifier, .gregorian)
    XCTAssertEqual(pickerCalendar.timeZone, timeZone)
    XCTAssertEqual(pickerCalendar.locale?.identifier, "vi_VN")
    XCTAssertEqual(pickerCalendar.dateComponents([.year], from: selectedDay).year, 2026)
    XCTAssertEqual(PickerCalendarDateCodec.stringFromDate(selectedDay, timeZone: pickerCalendar.timeZone), "26/09/2026")
  }

  func testLunarDateChangesBetweenFiveAndFiveAndHalfHourOffsets() {
    let wholeHour = LunarCalculator.calculate(day: 17, month: 7, year: 2023, timeZoneOffsetHours: 5)
    let halfHour = LunarCalculator.calculate(day: 17, month: 7, year: 2023, timeZoneOffsetHours: 5.5)

    XCTAssertEqual(wholeHour, LunarCalculationResult(day: 1, month: 6, year: 2023))
    XCTAssertEqual(halfHour, LunarCalculationResult(day: 30, month: 5, year: 2023))
  }

  func testResolverSnapshotsDeviceZoneAndPreservesZeroAndFractionalOffsets() throws {
    var deviceTimeZone = try XCTUnwrap(TimeZone(identifier: "America/Los_Angeles"))
    let resolver = PickerTimeZoneResolver { deviceTimeZone }
    let offsets: [(Double, Int)] = [(-4, -4 * 3_600), (0, 0), (4, 4 * 3_600), (5, 5 * 3_600), (5.5, 19_800), (5.75, 20_700), (7, 7 * 3_600)]

    for (offset, expectedSeconds) in offsets {
      XCTAssertEqual(resolver.resolve(offsetHours: offset).secondsFromGMT(), expectedSeconds)
    }
    XCTAssertEqual(resolver.resolve(offsetHours: nil).identifier, "America/Los_Angeles")
    deviceTimeZone = try XCTUnwrap(TimeZone(identifier: "Asia/Ho_Chi_Minh"))
    XCTAssertEqual(resolver.resolve(offsetHours: nil).identifier, "Asia/Ho_Chi_Minh")

    let newYork = try XCTUnwrap(TimeZone(identifier: "America/New_York"))
    let beforeTransition = try XCTUnwrap(ISO8601DateFormatter().date(from: "2026-03-08T06:30:00Z"))
    let afterTransition = try XCTUnwrap(ISO8601DateFormatter().date(from: "2026-03-08T07:30:00Z"))
    XCTAssertEqual(PickerCalendarDateCodec.dateParts(at: beforeTransition, timeZone: newYork).hour, 1)
    XCTAssertEqual(PickerCalendarDateCodec.dateParts(at: afterTransition, timeZone: newYork).hour, 3)
  }

  func testSelectionEngineKeepsManualAndAutomaticPoliciesDistinct() throws {
    let timeZone = try XCTUnwrap(TimeZone(secondsFromGMT: 0))
    let calendar = gregorianCalendar(timeZone: timeZone)
    let day10 = try date("10/09/2026", timeZone: timeZone)
    let day12 = try date("12/09/2026", timeZone: timeZone)
    let day15 = try date("15/09/2026", timeZone: timeZone)

    let firstTap = PickerSelectionEngine.select(
      current: PickerSelectionState(fromDate: nil, toDate: nil),
      tappedDate: day12,
      isSingleMode: false,
      policy: .automatic,
      hasInitialValue: false,
      calendar: calendar
    )
    XCTAssertEqual(firstTap.state.fromDate, day12)
    XCTAssertFalse(firstTap.shouldSubmit)

    let autoComplete = PickerSelectionEngine.select(
      current: firstTap.state,
      tappedDate: day15,
      isSingleMode: false,
      policy: .automatic,
      hasInitialValue: false,
      calendar: calendar
    )
    XCTAssertTrue(autoComplete.isComplete)
    XCTAssertTrue(autoComplete.shouldSubmit)
    XCTAssertEqual(PickerCalendarDateCodec.stringFromDate(try XCTUnwrap(autoComplete.state.toDate), timeZone: timeZone), "15/09/2026")

    let manualInitialEarlier = PickerSelectionEngine.select(
      current: PickerSelectionState(fromDate: day12, toDate: nil),
      tappedDate: day10,
      isSingleMode: false,
      policy: .manual,
      hasInitialValue: true,
      calendar: calendar
    )
    XCTAssertEqual(manualInitialEarlier.state.fromDate, day10)
    XCTAssertNil(manualInitialEarlier.state.toDate)
    XCTAssertFalse(manualInitialEarlier.isComplete)
    XCTAssertFalse(manualInitialEarlier.shouldSubmit)

    let manualWithoutInitialEarlier = PickerSelectionEngine.select(
      current: PickerSelectionState(fromDate: day12, toDate: nil),
      tappedDate: day10,
      isSingleMode: false,
      policy: .manual,
      hasInitialValue: false,
      calendar: calendar
    )
    XCTAssertTrue(manualWithoutInitialEarlier.isComplete)
    XCTAssertEqual(manualWithoutInitialEarlier.state.fromDate, day10)
    XCTAssertEqual(PickerCalendarDateCodec.stringFromDate(try XCTUnwrap(manualWithoutInitialEarlier.state.toDate), timeZone: timeZone), "12/09/2026")
    XCTAssertFalse(manualWithoutInitialEarlier.shouldSubmit)
  }

  func testSingleDateSelectionWaitsForManualConfirmAndAutoSubmits() throws {
    let timeZone = try XCTUnwrap(TimeZone(secondsFromGMT: 0))
    let calendar = gregorianCalendar(timeZone: timeZone)
    let selectedDay = try date("12/09/2026", timeZone: timeZone)

    for policy in [PickerSelectionPolicy.manual, .automatic] {
      let result = PickerSelectionEngine.select(
        current: PickerSelectionState(fromDate: nil, toDate: nil),
        tappedDate: selectedDay,
        isSingleMode: true,
        policy: policy,
        hasInitialValue: false,
        calendar: calendar
      )
      XCTAssertEqual(result.state.fromDate, selectedDay)
      XCTAssertNil(result.state.toDate)
      XCTAssertTrue(result.isComplete)
      XCTAssertEqual(result.shouldSubmit, policy == .automatic)
    }
  }

  func testAutomaticRangeResetsEarlierTapAndStartsAgainAfterCompletion() throws {
    let timeZone = try XCTUnwrap(TimeZone(secondsFromGMT: 0))
    let calendar = gregorianCalendar(timeZone: timeZone)
    let day10 = try date("10/09/2026", timeZone: timeZone)
    let day12 = try date("12/09/2026", timeZone: timeZone)
    let day15 = try date("15/09/2026", timeZone: timeZone)

    func tap(_ current: PickerSelectionState, _ date: Date) -> PickerSelectionResult {
      PickerSelectionEngine.select(
        current: current,
        tappedDate: date,
        isSingleMode: false,
        policy: .automatic,
        hasInitialValue: false,
        calendar: calendar
      )
    }

    let start = tap(PickerSelectionState(fromDate: nil, toDate: nil), day12)
    let reset = tap(start.state, day10)
    let complete = tap(reset.state, day10)
    let restart = tap(complete.state, day15)

    XCTAssertFalse(start.shouldSubmit)
    XCTAssertEqual(reset.state.fromDate, day10)
    XCTAssertNil(reset.state.toDate)
    XCTAssertFalse(reset.shouldSubmit)
    XCTAssertTrue(complete.shouldSubmit)
    XCTAssertEqual(PickerCalendarDateCodec.stringFromDate(try XCTUnwrap(complete.state.toDate), timeZone: timeZone), "10/09/2026")
    XCTAssertEqual(restart.state.fromDate, day15)
    XCTAssertNil(restart.state.toDate)
    XCTAssertFalse(restart.shouldSubmit)
  }

  func testInclusiveRangeEndUsesCalendarDaysAcrossDst() throws {
    let timeZone = try XCTUnwrap(TimeZone(identifier: "America/New_York"))
    let calendar = gregorianCalendar(timeZone: timeZone)
    let march7 = try date("07/03/2026", timeZone: timeZone)
    let march8 = try date("08/03/2026", timeZone: timeZone)
    let result = PickerSelectionEngine.select(
      current: PickerSelectionState(fromDate: march7, toDate: nil),
      tappedDate: march8,
      isSingleMode: false,
      policy: .manual,
      hasInitialValue: false,
      calendar: calendar
    )
    let end = try XCTUnwrap(result.state.toDate)
    let endComponents = calendar.dateComponents([.day, .hour, .minute, .second], from: end)

    XCTAssertTrue(result.isComplete)
    XCTAssertEqual(endComponents.day, 8)
    XCTAssertEqual(endComponents.hour, 23)
    XCTAssertEqual(endComponents.minute, 59)
    XCTAssertEqual(endComponents.second, 59)
    XCTAssertEqual(end.timeIntervalSince(march7), 169_199, accuracy: 0.1)
  }

  private func loadFixture() throws -> [String: Any] {
    let sourceURL = URL(fileURLWithPath: #filePath)
    let fixtureURL = sourceURL.deletingLastPathComponent()
      .appendingPathComponent("../fixtures/date-cases.json")
      .standardizedFileURL
    let data = try Data(contentsOf: fixtureURL)
    return try XCTUnwrap(JSONSerialization.jsonObject(with: data) as? [String: Any])
  }

  private func timeZone(from testCase: [String: Any]) throws -> TimeZone {
    if let identifier = testCase["timeZoneId"] as? String {
      return try XCTUnwrap(TimeZone(identifier: identifier))
    }
    let offsetHours = try XCTUnwrap(testCase["offsetHours"] as? Double)
    return try XCTUnwrap(TimeZone(secondsFromGMT: Int(offsetHours * 3_600)))
  }

  private func gregorianCalendar(timeZone: TimeZone) -> Calendar {
    var calendar = Calendar(identifier: .gregorian)
    calendar.timeZone = timeZone
    return calendar
  }

  private func date(_ value: String, timeZone: TimeZone) throws -> Date {
    try XCTUnwrap(PickerCalendarDateCodec.dateFromString(value, timeZone: timeZone))
  }
}
