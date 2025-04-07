//
//  PickerController.swift
//  Pods
//
//  Created by Nguyen Van Duong on 7/4/25.
//

import Foundation
import JTAppleCalendar
import UIKit

final class PickerController<Value: PickerValue>: UIViewController,
  JTACMonthViewDelegate, JTACMonthViewDataSource
{

  // MARK: - Outlets
  private lazy var cancelBarButtonItem: UIBarButtonItem = {
    let barButtonItem = UIBarButtonItem(
      title: self.defaultConfig.cancelButtonTitle,
      style: .plain,
      target: self,
      action: #selector(self.cancel)
    )
    barButtonItem.tintColor = .systemBlue
    return barButtonItem
  }()

  private lazy var titleUI: UIView = {

    let titleLabel = UILabel()

    // Đặt văn bản cho titleLabel
    titleLabel.text = self.defaultConfig.title

    // Đặt font size và weight
    titleLabel.font = UIFont.systemFont(ofSize: 17, weight: .semibold)

    // Đặt alignment
    titleLabel.textAlignment = .center
    titleLabel.contentMode = .center

    // Đặt màu sắc
    titleLabel.textColor =
      self.defaultConfig.darkTheme ? .lightDateLabel : .darkDateLabel

    return titleLabel
  }()

  private lazy var calendarView: JTACMonthView = {
    let monthView = JTACMonthView()
    monthView.translatesAutoresizingMaskIntoConstraints = false
    monthView.backgroundColor = self.defaultConfig.backgroundColor
    monthView.ibCalendarDelegate = self
    monthView.ibCalendarDataSource = self
    monthView.minimumLineSpacing = 2
    monthView.minimumInteritemSpacing = 0
    monthView.showsVerticalScrollIndicator = false
    monthView.cellSize = 46
    monthView.allowsMultipleSelection = Value.mode == .range
    monthView.allowsRangedSelection = true
    monthView.rangeSelectionMode = .continuous
    monthView.contentInsetAdjustmentBehavior = .always

    return monthView
  }()

  private lazy var weekView: WeekView = {
    let view = WeekView(
      calendar: self.config.calendar,
      config: self.config.weekView
    )
    view.translatesAutoresizingMaskIntoConstraints = false
    return view
  }()

  // MARK: - Variables

  private let config: PickerConfig
  private var defaultConfig: PickerConfig.PickerController = PickerConfig
    .default
    .controller
  private let dayCellReuseIdentifier = "DayCellReuseIdentifier"
  private let monthHeaderReuseIdentifier = "MonthHeaderReuseIdentifier"
  private var viewConfigs: [IndexPath: DayCell.ViewConfig] = [:]
  private var privateMinimumDate: Date?
  private var privateMaximumDate: Date?
  private var dayFormatter = DateFormatter()

  private var value: Value?

  /**
     The block to execute after "Done" button will be tapped
     */
  public var doneHandler: ((Value?) -> Void)?

  /**
     date label color
     */
  public var dateLabelColor: UIColor {
    defaultConfig.darkTheme ? .lightDateLabel : .darkDateLabel
  }

  /**
     lunar date label color
     */
  public var lunarDateLabelColor: UIColor {
    defaultConfig.darkTheme ? .lightLunarDateColor : .darkLunarDateColor
  }

  /**
     And initial value which will be selected by default
     */
  public var initialValue: Value?

  /**
     Minimal selection date. Dates less then current will be marked as unavailable
     */
  public var minimumDate: Date? {
    get {
      self.privateMinimumDate
    }
    set {
      self.privateMinimumDate = newValue?.startOfDay()
    }
  }

  /**
     Maximum selection date. Dates greater then current will be marked as unavailable
     */
  public var maximumDate: Date? {
    get {
      self.privateMaximumDate
    }
    set {
      self.privateMaximumDate = newValue?.endOfDay()
    }
  }

  // MARK: - Lifecycle
  public init(config: PickerConfig = .default) {
    self.config = config
    self.defaultConfig = config.controller
    self.dayFormatter.locale = config.calendar.locale
    self.dayFormatter.dateFormat = "d"
    super.init(nibName: nil, bundle: nil)
  }

  public convenience init(
    mode: PickerModeRange,
    config: PickerConfig = .default
  ) where Value == PickerRange {
    self.init(config: config)
  }

  public convenience init(
    mode: PickerModeSingle,
    config: PickerConfig = .default
  ) where Value == Date {
    self.init(config: config)
  }

  @available(*, unavailable)
  public required init?(coder: NSCoder) {
    fatalError("init(coder:) has not been implemented")
  }

  override public func viewDidLoad() {
    super.viewDidLoad()
    self.configureUI()
    self.configureSubviews()
    self.configureConstraints()
    self.configureInitialState()
  }

  public func present(
    above viewController: UIViewController,
    animated flag: Bool = true,
    completion: (() -> Void)? = nil
  ) {
    let navVc = UINavigationController(rootViewController: self)
    navVc.modalPresentationStyle = .formSheet
    if viewController.preferredContentSize != .zero {
      navVc.preferredContentSize = viewController.preferredContentSize
    } else {
      navVc.preferredContentSize = CGSize(width: 445, height: 550)
    }

    viewController.present(navVc, animated: flag, completion: completion)
  }

  private func configureUI() {
    self.view.backgroundColor = self.defaultConfig.backgroundColor
    self.navigationItem.largeTitleDisplayMode = .never
    self.navigationItem.titleView = self.titleUI
    self.navigationItem.leftBarButtonItem = self.cancelBarButtonItem
  }

  private func configureSubviews() {
    self.calendarView.register(
      DayCell.self,
      forCellWithReuseIdentifier: self.dayCellReuseIdentifier
    )
    self.calendarView.register(
      MonthHeader.self,
      forSupplementaryViewOfKind: UICollectionView.elementKindSectionHeader,
      withReuseIdentifier: self.monthHeaderReuseIdentifier
    )
    self.view.addSubview(self.weekView)
    self.view.addSubview(self.calendarView)
  }

  private func configureConstraints() {
    NSLayoutConstraint.activate([
      self.weekView.topAnchor.constraint(
        equalTo: self.view.safeAreaLayoutGuide.topAnchor
      ),
      self.weekView.leftAnchor.constraint(
        equalTo: self.view.leftAnchor,
        constant: 12
      ),
      self.weekView.rightAnchor.constraint(
        equalTo: self.view.rightAnchor,
        constant: -12
      ),
    ])
    NSLayoutConstraint.activate([
      self.calendarView.topAnchor.constraint(
        equalTo: self.weekView.bottomAnchor
      ),
      self.calendarView.leftAnchor.constraint(
        equalTo: self.view.leftAnchor,
        constant: 16
      ),
      self.calendarView.rightAnchor.constraint(
        equalTo: self.view.rightAnchor,
        constant: -16
      ),
    ])

    NSLayoutConstraint.activate([
      self.calendarView.bottomAnchor.constraint(
        equalTo: self.view.safeAreaLayoutGuide.bottomAnchor
      )
    ])
  }

  private func configureInitialState() {
    self.value = self.initialValue
    if let date = self.value as? Date {
      self.calendarView.selectDates([date])
      self.calendarView.scrollToHeaderForDate(date)
    } else if let rangeValue = self.value as? PickerRange {
      self.selectRange(rangeValue, in: self.calendarView)
      self.calendarView.scrollToHeaderForDate(rangeValue.fromDate)
    } else {
      let nowDate = Date()
      let targetDate = self.privateMaximumDate ?? nowDate
      if targetDate < nowDate {
        self.calendarView.scrollToHeaderForDate(targetDate)
      } else {
        self.calendarView.scrollToHeaderForDate(Date())
      }
    }
  }

  private func configureCell(
    _ cell: JTACDayCell,
    forItemAt date: Date,
    cellState: CellState,
    indexPath: IndexPath
  ) {
    guard let cell = cell as? DayCell else { return }
    cell.applyConfig(self.config)
    if let cachedConfig = self.viewConfigs[indexPath] {
      cell.configure(for: cachedConfig)
    } else {
      var newConfig = DayCell.makeViewConfig(
        for: cellState,
        minimumDate: self.privateMinimumDate,
        maximumDate: self.privateMaximumDate,
        rangeValue: self.value as? PickerRange,
        calendar: self.config.calendar,
        dateLabelColor: self.dateLabelColor
      )

      if newConfig.dateLabelText != nil {
        newConfig.dateLabelText = self.dayFormatter.string(from: date)
      }

      let lunarDate = getVietnameseDate(date)
      newConfig.lunarDateLabelText =
        lunarDate.day == 1
        ? "\(lunarDate.day)/\(lunarDate.month)" : "\(lunarDate.day)"
      newConfig.lunarDateLabelColor =
        lunarDate.day == 1 ? .red : self.lunarDateLabelColor

      self.viewConfigs[indexPath] = newConfig
      cell.configure(for: newConfig)
    }
  }

  // MARK: - Actions
  @objc
  private func cancel() {
    self.navigationController?.dismiss(
      animated: true
    )
  }

  @objc
  private func done() {
    self.doneHandler?(self.value)
    self.navigationController?.dismiss(animated: true)
  }

  private func selectValue(_ value: Value?, in calendar: JTACMonthView) {
    if let date = value as? Date {
      calendar.selectDates([date])
    } else if let range = value as? PickerRange {
      self.selectRange(range, in: calendar)
    }
  }

  private func handleDateTap(in calendar: JTACMonthView, date: Date) {

    switch Value.mode {
    case .single:
      self.value = date as? Value
      self.selectValue(date as? Value, in: calendar)
      done()
      return

    case .range:
      var newValue: PickerRange!
      if let currentValue = self.value as? PickerRange {

        // nếu ngày vừa chọn cùng 1 ngày với ngày from
        if date.isInSameDay(
          in: self.config.calendar,
          date: currentValue.fromDate
        ) {
          let newToDate = date.endOfDay(in: self.config.calendar)
          newValue = .from(currentValue.fromDate, to: newToDate)
        }
        // nếu ngày vừa chọn cùng 1 ngày với ngày to
        else if date.isInSameDay(
          in: self.config.calendar,
          date: currentValue.toDate
        ) {
          let newFromDate = date.startOfDay(in: self.config.calendar)
          newValue = .from(newFromDate, to: currentValue.toDate)
        }
        // nếu ngày vừa chọn nằm trước ngày from
        else if date < currentValue.fromDate {
          newValue = .from(
            date.startOfDay(in: self.config.calendar),
            to: date.endOfDay(in: self.config.calendar)
          )
        } else {
          let newToDate = date.endOfDay(in: self.config.calendar)
          newValue = .from(currentValue.fromDate, to: newToDate)
        }

      } else {
        newValue = .from(
          date.startOfDay(in: self.config.calendar),
          to: date.startOfDay(in: self.config.calendar)
        )
      }

      self.value = newValue as? Value
      self.selectValue(newValue as? Value, in: calendar)
    // Removed call to done() when hideWhenDone is true.

    }

  }

  private func selectRange(_ range: PickerRange, in calendar: JTACMonthView) {
    calendar.deselectAllDates(triggerSelectionDelegate: false)
    calendar.selectDates(
      from: range.fromDate,
      to: range.toDate,
      triggerSelectionDelegate: true,
      keepSelectionIfMultiSelectionAllowed: false
    )
    calendar.visibleDates { segment in
      UIView.performWithoutAnimation {
        calendar.reloadItems(
          at: (segment.outdates + segment.indates).map(\.indexPath)
        )
      }
    }
  }

  public func configureCalendar(_ calendar: JTACMonthView)
    -> ConfigurationParameters
  {

    let dateFormatter = DateFormatter()
    dateFormatter.dateFormat = "yyyy MM dd"
    dateFormatter.timeZone = self.config.calendar.timeZone
    dateFormatter.locale = self.config.calendar.locale

    // Ngày hiện tại
    let currentDate = Date()
    let calendar = Calendar.current

    // Tính toán ngày 10 năm trước và 10 năm sau
    let tenYearsBefore = calendar.date(
      byAdding: .year,
      value: -10,
      to: currentDate
    )!
    let tenYearsAfter = calendar.date(
      byAdding: .year,
      value: 10,
      to: currentDate
    )!

    // Thiết lập giá trị startDate và endDate
    var startDate = dateFormatter.date(
      from: dateFormatter.string(from: tenYearsBefore)
    )!
    var endDate = dateFormatter.date(
      from: dateFormatter.string(from: tenYearsAfter)
    )!

    if let maximumDate = self.privateMaximumDate,
      let endOfNextMonth = self.config.calendar.date(
        byAdding: .month,
        value: 0,
        to: maximumDate
      )?
      .endOfMonth(in: self.config.calendar)
    {
      endDate = endOfNextMonth
    }

    if let minimumDate = self.privateMinimumDate,
      let startOfPreviousMonth = self.config.calendar.date(
        byAdding: .month,
        value: -0,
        to: minimumDate
      )?
      .startOfMonth(in: self.config.calendar)
    {
      startDate = startOfPreviousMonth
    }

    let parameters = ConfigurationParameters(
      startDate: startDate,
      endDate: endDate,
      numberOfRows: 6,
      calendar: self.config.calendar,
      generateInDates: .forAllMonths,
      generateOutDates: .tillEndOfRow,
      firstDayOfWeek: nil,
      hasStrictBoundaries: true
    )
    return parameters
  }

  public func calendar(
    _ calendar: JTACMonthView,
    headerViewForDateRange range: (start: Date, end: Date),
    at indexPath: IndexPath
  ) -> JTACMonthReusableView {
    let header =
      calendar.dequeueReusableJTAppleSupplementaryView(
        withReuseIdentifier: self.monthHeaderReuseIdentifier,
        for: indexPath
      ) as! MonthHeader
    header.applyConfig(self.config.monthHeader)
    header.configure(for: range.start)

    return header
  }

  public func calendar(
    _ calendar: JTACMonthView,
    cellForItemAt date: Date,
    cellState: CellState,
    indexPath: IndexPath
  ) -> JTACDayCell {
    let cell = calendar.dequeueReusableJTAppleCell(
      withReuseIdentifier: self.dayCellReuseIdentifier,
      for: indexPath
    )
    self.configureCell(
      cell,
      forItemAt: date,
      cellState: cellState,
      indexPath: indexPath
    )
    return cell
  }

  public func calendar(
    _ calendar: JTACMonthView,
    willDisplay cell: JTACDayCell,
    forItemAt date: Date,
    cellState: CellState,
    indexPath: IndexPath
  ) {
    self.configureCell(
      cell,
      forItemAt: date,
      cellState: cellState,
      indexPath: indexPath
    )
  }

  public func calendar(
    _ calendar: JTACMonthView,
    didSelectDate date: Date,
    cell: JTACDayCell?,
    cellState: CellState,
    indexPath: IndexPath
  ) {
    if cellState.selectionType == .some(.userInitiated) {
      self.handleDateTap(in: calendar, date: date)
    } else if let cell {
      self.configureCell(
        cell,
        forItemAt: date,
        cellState: cellState,
        indexPath: indexPath
      )
    }
  }

  public func calendar(
    _ calendar: JTACMonthView,
    didDeselectDate date: Date,
    cell: JTACDayCell?,
    cellState: CellState,
    indexPath: IndexPath
  ) {
    if cellState.selectionType == .some(.userInitiated), Value.mode == .range {
      self.handleDateTap(in: calendar, date: date)
    } else if let cell {
      self.configureCell(
        cell,
        forItemAt: date,
        cellState: cellState,
        indexPath: indexPath
      )
    }
  }

  public func calendar(
    _ calendar: JTACMonthView,
    shouldSelectDate date: Date,
    cell: JTACDayCell?,
    cellState: CellState,
    indexPath: IndexPath
  ) -> Bool {
    self.viewConfigs.removeAll()
    return true
  }

  public func calendar(
    _ calendar: JTACMonthView,
    shouldDeselectDate date: Date,
    cell: JTACDayCell?,
    cellState: CellState,
    indexPath: IndexPath
  ) -> Bool {
    self.viewConfigs.removeAll()
    return true
  }

}

extension PickerConfig {

  public struct PickerController {

    public var title = ""

    public var cancelButtonTitle = "Cancel"

    public var darkTheme: Bool = false

    public var backgroundColor: UIColor {
      darkTheme ? .darkDateLabel : .lightDateLabel
    }

  }
}
