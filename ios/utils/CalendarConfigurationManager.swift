//
//  CalendarConfigurationManager.swift
//  LunarDatePicker
//
//  Created by Nguyen Van Duong on 7/4/25.
//

import Foundation
import JTAppleCalendar

final class CalendarConfigurationManager {
  private let config: PickerConfig
  private let minimumDate: Date?
  private let maximumDate: Date?
  private let shouldShowPrices: Bool

  init(
    config: PickerConfig,
    minimumDate: Date?,
    maximumDate: Date?,
    shouldShowPrices: Bool = false
  ) {
    self.config = config
    self.minimumDate = minimumDate
    self.maximumDate = maximumDate
    self.shouldShowPrices = shouldShowPrices
  }

  func createConfigurationParameters() -> ConfigurationParameters {
    let dateFormatter = DateFormatter()
    dateFormatter.dateFormat = "yyyy MM dd"
    dateFormatter.timeZone = config.calendar.timeZone
    dateFormatter.locale = config.calendar.locale

    let currentDate = Date()
    let calendar = Calendar.current

    // Calculate date range (10 years before and after)
    let tenYearsBefore = calendar.date(
      byAdding: .year,
      value: -config.yearRangeOffset,
      to: currentDate
    )!
    let tenYearsAfter = calendar.date(
      byAdding: .year,
      value: config.yearRangeOffset,
      to: currentDate
    )!

    var startDate = dateFormatter.date(
      from: dateFormatter.string(from: tenYearsBefore)
    )!
    var endDate = dateFormatter.date(
      from: dateFormatter.string(from: tenYearsAfter)
    )!

    // Adjust end date based on maximum date constraint
    if let maximumDate = self.maximumDate,
      let endOfNextMonth = self.config.calendar.date(
        byAdding: .month,
        value: 0,
        to: maximumDate
      )?.endOfMonth(in: self.config.calendar)
    {
      endDate = endOfNextMonth
    }

    // Adjust start date based on minimum date constraint
    if let minimumDate = self.minimumDate,
      let startOfPreviousMonth = self.config.calendar.date(
        byAdding: .month,
        value: 0,
        to: minimumDate
      )?.startOfMonth(in: self.config.calendar)
    {
      startDate = startOfPreviousMonth
    }

    return ConfigurationParameters(
      startDate: startDate,
      endDate: endDate,
      numberOfRows: Constants.Calendar.numberOfRows,
      calendar: self.config.calendar,
      generateInDates: .forAllMonths,
      generateOutDates: .tillEndOfRow,
      firstDayOfWeek: nil,
      hasStrictBoundaries: true
    )
  }

  func createCalendarView<Value: PickerValue>(for valueType: Value.Type)
    -> JTACMonthView
  {
    let monthView = JTACMonthView()
    monthView.translatesAutoresizingMaskIntoConstraints = false
    monthView.backgroundColor = config.controller.backgroundColor.toUIColor()
    monthView.minimumLineSpacing = Constants.UI.minimumLineSpacing
    monthView.minimumInteritemSpacing = Constants.UI.minimumInteritemSpacing
    monthView.showsVerticalScrollIndicator = false
    monthView.cellSize =
      shouldShowPrices
      ? Constants.UI.cellSizeWithPrice : Constants.UI.cellSizeWithoutPrice
    monthView.allowsMultipleSelection = Value.isRangeMode
    monthView.allowsRangedSelection = true
    monthView.rangeSelectionMode = .continuous
    monthView.contentInsetAdjustmentBehavior = .always

    return monthView
  }
}
