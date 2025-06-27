//
//  PickerController.swift
//  LunarDatePicker
//
//  Main picker controller for displaying calendar view
//

import Foundation
import JTAppleCalendar
import UIKit

/// Generic picker controller that handles both single date and date range selection
/// - Parameter Value: The type of value being selected (Date or PickerRange)
final class PickerController<Value: PickerValue>: UIViewController {

  // MARK: - UI Components

  /// Cancel button in navigation bar
  private lazy var cancelBarButtonItem: UIBarButtonItem = {
    let barButtonItem = UIBarButtonItem(
      title: self.config.controller.cancelButtonTitle,
      style: .plain,
      target: self,
      action: #selector(self.cancel)
    )
    barButtonItem.tintColor = self.config.controller.cancelColor.toUIColor()
    return barButtonItem
  }()

  /// Title label displayed in navigation bar
  private lazy var titleUI: UIView = {
    let titleLabel = UILabel()
    titleLabel.text = self.config.controller.title
    titleLabel.font = UIFont.systemFont(
      ofSize: Constants.FontSize.title,
      weight: .semibold
    )
    titleLabel.textAlignment = .center
    titleLabel.contentMode = .center
    titleLabel.textColor = self.config.controller.titleColor.toUIColor()

    return titleLabel
  }()

  /// Main calendar view
  private lazy var calendarView: JTACMonthView = {
    let configManager = CalendarConfigurationManager(
      config: self.config,
      minimumDate: self.privateMinimumDate,
      maximumDate: self.privateMaximumDate,
      shouldShowPrices: self.shouldShowPrices
    )
    let monthView = configManager.createCalendarView(for: Value.self)
    monthView.ibCalendarDelegate = self
    monthView.ibCalendarDataSource = self
    return monthView
  }()

  /// Week day names header view
  private lazy var weekView: WeekView = {
    let view = WeekView(
      calendar: self.config.calendar,
      config: self.config.weekView
    )
    view.translatesAutoresizingMaskIntoConstraints = false
    return view
  }()

  // MARK: - Properties

  /// Configuration for the picker
  internal let config: PickerConfig

  /// Reuse identifiers for collection view cells
  internal let dayCellReuseIdentifier = "DayCellReuseIdentifier"
  internal let monthHeaderReuseIdentifier = "MonthHeaderReuseIdentifier"

  /// Cache for cell view configurations
  internal var viewConfigs: [IndexPath: DayCell.ViewConfig] = [:]

  /// Cache for prices
  private var prices: [Double: PriceData] = [:]

  /// Flag to control whether price labels should be shown
  internal var shouldShowPrices: Bool = false

  /// Date constraints
  internal var privateMinimumDate: Date?
  internal var privateMaximumDate: Date?

  /// Date formatter for day labels
  private var dayFormatter = DateFormatter()

  /// Currently selected value
  private var value: Value?

  /// The block to execute after "Done" button will be tapped
  public var doneHandler: ((Value?) -> Void)?

  /// And initial value which will be selected by default
  public var initialValue: Value?

  /// Minimal selection date. Dates less then current will be marked as unavailable
  public var minimumDate: Date? {
    get {
      self.privateMinimumDate
    }
    set {
      self.privateMinimumDate = newValue?.startOfDay()
    }
  }

  /// Maximum selection date. Dates greater then current will be marked as unavailable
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

  // MARK: - Public Methods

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
      navVc.preferredContentSize = Constants.UI.defaultPickerSize
    }

    viewController.present(navVc, animated: flag, completion: completion)
  }

  /// Updates prices for the calendar
  /// - Parameter newPrices: List of price data to update
  public func updatePrices(_ newPrices: [PriceData]) {
    prices.removeAll()
    for (index, priceData) in newPrices.enumerated() {
      // Use index as key since we'll search by date comparison anyway
      prices[Double(index)] = priceData

      let priceDate = Date(timeIntervalSince1970: priceData.date / 1000)
    }

    // Refresh calendar view
    viewConfigs.removeAll()

    // Force reload all visible cells
    DispatchQueue.main.async {
      self.calendarView.reloadData()
    }
  }

  // MARK: - Private Methods

  private func configureUI() {
    self.view.backgroundColor = self.config.controller.backgroundColor
      .toUIColor()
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
        constant: Constants.Layout.weekViewSidePadding
      ),
      self.weekView.rightAnchor.constraint(
        equalTo: self.view.rightAnchor,
        constant: -Constants.Layout.weekViewSidePadding
      ),
    ])

    NSLayoutConstraint.activate([
      self.calendarView.topAnchor.constraint(
        equalTo: self.weekView.bottomAnchor
      ),
      self.calendarView.leftAnchor.constraint(
        equalTo: self.view.leftAnchor,
        constant: Constants.Layout.calendarHorizontalPadding
      ),
      self.calendarView.rightAnchor.constraint(
        equalTo: self.view.rightAnchor,
        constant: -Constants.Layout.calendarHorizontalPadding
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

  internal func configureCell(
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
      )

      if newConfig.dateLabelText != nil {
        newConfig.dateLabelText = self.dayFormatter.string(from: date)
      }

      newConfig.dateLabelColor =
        self.config.calendar.isDateInWeekend(date)
        ? self.config.dayCell.weekendLabelColor
        : self.config.dayCell.dateLabelColor

      let lunarDate = getVietnameseLunarDate(
        date,
        self.config.calendar.timeZone
      )

      newConfig.lunarDateLabelText =
        lunarDate.day == 1
        ? "\(lunarDate.day)/\(lunarDate.month)" : "\(lunarDate.day)"
      newConfig.lunarDateLabelColor =
        lunarDate.day == 1
        ? self.config.dayCell.specialDateLabelColor
        : self.config.dayCell.lunarDateLabelColor

      // Add price information if prices should be shown
      if shouldShowPrices {
        // Find price by comparing dates instead of exact timestamps
        var foundPriceData: PriceData? = nil

        // Create calendar for date comparison
        let calendar = Calendar.current

        for (_, priceData) in prices {
          // Convert JS timestamp to Date
          let priceDate = Date(timeIntervalSince1970: priceData.date / 1000)

          // Compare dates (ignore time)
          if calendar.isDate(date, inSameDayAs: priceDate) {
            foundPriceData = priceData
            break
          }
        }

        if let foundData = foundPriceData {
        } else {
          for (_, priceData) in prices {
            let priceDate = Date(timeIntervalSince1970: priceData.date / 1000)
          }
        }

        if let priceData = foundPriceData {
          newConfig.priceLabelText = formatPrice(priceData.price)
          newConfig.priceLabelColor =
            (priceData.isCheapest == true)
            ? self.config.dayCell.cheapestPriceLabelColor
            : self.config.dayCell.priceLabelColor
        } else {
          // If prices should be shown but no data for this date, show empty text
          newConfig.priceLabelText = ""
        }
      }
      // If prices should not be shown, priceLabelText remains nil

      self.viewConfigs[indexPath] = newConfig
      cell.configure(for: newConfig)
    }
  }

  // MARK: - Actions

  @objc
  private func cancel() {
    self.navigationController?.dismiss(animated: true)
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

  internal func handleDateTap(in calendar: JTACMonthView, date: Date) {
    switch Value.mode {
    case .single:
      self.value = date as? Value
      self.selectValue(date as? Value, in: calendar)
      done()
      return

    case .range:
      var newValue: PickerRange!
      var shouldComplete = false

      if let currentValue = self.value as? PickerRange {
        let rangeSelected = !currentValue.fromDate.isInSameDay(
          date: currentValue.toDate
        )

        // Special case: We have initialValue.from but no 'to' selected yet
        // This means user provided initialValue with 'from' and now wants to select 'to'
        if !rangeSelected && self.initialValue != nil {
          if date < currentValue.fromDate {
            // User selected earlier date, update from date and continue waiting for to date
            newValue = .from(
              date.startOfDay(in: self.config.calendar),
              to: date.startOfDay(in: self.config.calendar)
            )
            shouldComplete = false
          } else {
            // User selected later date, set as to date and complete
            let newToDate = date.endOfDay(in: self.config.calendar)
            newValue = .from(currentValue.fromDate, to: newToDate)
            shouldComplete = true
          }
        }
        // nếu không cho thay đổi khoảng và from, to không cùng ngày
        else if rangeSelected {
          newValue = .from(
            date.startOfDay(in: self.config.calendar),
            to: date.endOfDay(in: self.config.calendar)
          )
        }
        // nếu ngày vừa chọn cùng 1 ngày với ngày from
        else if date.isInSameDay(
          in: self.config.calendar,
          date: currentValue.fromDate
        ) {
          let newToDate = date.endOfDay(in: self.config.calendar)
          newValue = .from(currentValue.fromDate, to: newToDate)
          shouldComplete = true
        }
        // nếu ngày vừa chọn cùng 1 ngày với ngày to
        else if date.isInSameDay(
          in: self.config.calendar,
          date: currentValue.toDate
        ) {
          let newFromDate = date.startOfDay(in: self.config.calendar)
          newValue = .from(newFromDate, to: currentValue.toDate)
          shouldComplete = true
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
          shouldComplete = true
        }

      } else {
        newValue = .from(
          date.startOfDay(in: self.config.calendar),
          to: date.startOfDay(in: self.config.calendar)
        )
      }

      self.value = newValue as? Value
      self.selectValue(newValue as? Value, in: calendar)

      if shouldComplete {
        done()
      }
    }
  }

  private func formatPrice(_ price: Double) -> String {
    let millions = price / 1_000_000
    if millions > 1 {
      return String(format: "%.2ftr", millions)
    }

    let k = price / 1_000
    return String(format: "%.0fk", k)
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
}

// MARK: - Configuration Extension

extension PickerConfig {
  public struct PickerController {
    public var title = ""
    public var cancelButtonTitle = "Cancel"
    public var cancelColor = ColorWrapper.systemBlue
    public var titleColor = ColorWrapper.customBlack
    public var backgroundColor = ColorWrapper.customWhite
  }
}
