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

  /// Cache for cell view configurations with size limit
  internal var viewConfigs: [IndexPath: DayCell.ViewConfig] = [:] {
    didSet {
      // Limit cache size to prevent memory issues
      if viewConfigs.count > Constants.Performance.maxCacheSize {
        viewConfigs.removeAll()
      }
    }
  }

  /// Optimized price lookup using date-based key for O(1) access
  private var pricesByDate: [String: LDP_PriceData] = [:]
  
  /// Reusable calendar instance for better performance
  private var calendar: Calendar {
    return self.config.calendar
  }

  /// Flag to control whether price labels should be shown
  internal var shouldShowPrices: Bool = false
  
  /// Callback for month visibility detection
  internal var onMonthVisible: ((String) -> Void)?

  /// Date constraints
  internal var privateMinimumDate: Date?
  internal var privateMaximumDate: Date?

  /// Date formatter for day labels
  private var dayFormatter = DateFormatter()
  
  /// Date formatter for price keys (reusable)
  private lazy var dateKeyFormatter: DateFormatter = {
    let formatter = DateFormatter()
    formatter.dateFormat = "yyyy-MM-dd"
    formatter.locale = Locale(identifier: "en_US_POSIX")
    formatter.timeZone = self.config.calendar.timeZone
    return formatter
  }()
  
  /// Date formatter for month keys (reusable)
  internal lazy var monthKeyFormatter: DateFormatter = {
    let formatter = DateFormatter()
    formatter.dateFormat = "yyyy-MM"
    formatter.locale = Locale(identifier: "en_US_POSIX")
    formatter.timeZone = self.config.calendar.timeZone
    return formatter
  }()
  
  /// Track visible months to avoid duplicate callbacks
  internal var visibleMonths: Set<String> = []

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
    self.setupCalendarContentInsets()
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

  /// Updates prices for the calendar with optimized O(1) lookup
  /// - Parameter params: Price update parameters with mode and data
  public func updatePrices(_ params: LDP_PriceUpdateParams) {
    switch params.mode {
    case .replace:
      // Full replace mode (backward compatibility)
      let prices = params.allPrices ?? []
      updatePricesReplace(prices)
      
    case .merge:
      // Partial merge mode
      if let monthData = params.monthData {
        updatePricesForMonth(monthData)
      }
    }
  }
  
  /// Full replace prices (backward compatibility)
  private func updatePricesReplace(_ newPrices: [LDP_PriceData]) {
    pricesByDate.removeAll()
    
    // Create O(1) lookup dictionary using date string keys
    for priceData in newPrices {
      // PriceData.date is now a string in format "YYYY-MM-DD"
      pricesByDate[priceData.date] = priceData
    }

    // Clear cache to force regeneration with new prices
    viewConfigs.removeAll()

    // Reload calendar on main queue
    DispatchQueue.main.async {
      self.calendarView.reloadData()
    }
  }
  
  /// Update prices for specific month (partial update)
  private func updatePricesForMonth(_ monthData: LDP_MonthPriceData) {
    // Remove old prices for this month
    let monthPrefix = monthData.month
    pricesByDate = pricesByDate.filter { !$0.key.hasPrefix(monthPrefix) }
    
    // Add new prices
    for priceData in monthData.prices {
      pricesByDate[priceData.date] = priceData
    }
    
    // Clear ALL cache to ensure fresh data (more aggressive approach)
    viewConfigs.removeAll()
    
    // Reload calendar on main thread
    DispatchQueue.main.async {
      self.calendarView.reloadData()
    }
  }
  


  // MARK: - Private Methods

  private func configureUI() {
    self.view.backgroundColor = self.config.controller.backgroundColor.toUIColor()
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
        equalTo: self.view.bottomAnchor
      )
    ])
  }
  
  private func setupCalendarContentInsets() {
    self.calendarView.contentInset.bottom = 20
    self.calendarView.verticalScrollIndicatorInsets.bottom = 20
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
      let scrollDate = targetDate < nowDate ? targetDate : nowDate
      self.calendarView.scrollToHeaderForDate(scrollDate)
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
      let newConfig = createCellConfig(for: cellState, date: date)
      self.viewConfigs[indexPath] = newConfig
      cell.configure(for: newConfig)
    }
  }
  
  /// Creates cell configuration with optimized price lookup
  private func createCellConfig(for cellState: CellState, date: Date) -> DayCell.ViewConfig {
    var config = DayCell.makeViewConfig(
      for: cellState,
      minimumDate: self.privateMinimumDate,
      maximumDate: self.privateMaximumDate,
      rangeValue: self.value as? PickerRange,
      calendar: self.config.calendar
    )

    // Only configure content for dates that belong to current month
    if cellState.dateBelongsTo == .thisMonth {
      // Configure date label
      if config.dateLabelText != nil {
        config.dateLabelText = self.dayFormatter.string(from: date)
      }

      // Configure date label color based on weekend
      config.dateLabelColor = self.config.calendar.isDateInWeekend(date)
        ? self.config.dayCell.weekendLabelColor
        : self.config.dayCell.dateLabelColor

      // Configure lunar date
      configureLunarDate(for: &config, date: date)
      
      // Configure price information if needed
      if shouldShowPrices {
        configurePriceInfo(for: &config, date: date)
      } else {
        // Ensure price is cleared when prices are disabled
        config.priceLabelText = ""
      }
    }

    return config
  }
  
  /// Configures lunar date information for the cell
  private func configureLunarDate(for config: inout DayCell.ViewConfig, date: Date) {
    let lunarDate = getVietnameseLunarDate(date, self.config.calendar.timeZone)
    
    config.lunarDateLabelText = lunarDate.day == 1
      ? "\(lunarDate.day)/\(lunarDate.month)"
      : "\(lunarDate.day)"
    
    config.lunarDateLabelColor = lunarDate.day == 1
      ? self.config.dayCell.specialDateLabelColor
      : self.config.dayCell.lunarDateLabelColor
  }
  
  /// Configures price information with O(1) lookup
  private func configurePriceInfo(for config: inout DayCell.ViewConfig, date: Date) {
    let normalizedDate = date.startOfDay(in: self.config.calendar)
    let dateKey = dateKeyFormatter.string(from: normalizedDate)
    
    if let priceData = pricesByDate[dateKey] {
      config.priceLabelText = formatPrice(priceData.price)
      config.priceLabelColor = priceData.isCheapest == true
        ? self.config.dayCell.cheapestPriceLabelColor
        : self.config.dayCell.priceLabelColor
    } else {
      config.priceLabelText = ""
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

  // MARK: - Range Selection Logic
  
  internal func handleDateTap(in calendar: JTACMonthView, date: Date) {
    switch Value.mode {
    case .single:
      handleSingleDateSelection(date: date, calendar: calendar)
    case .range:
      handleRangeDateSelection(date: date, calendar: calendar)
    }
  }
  
  private func handleSingleDateSelection(date: Date, calendar: JTACMonthView) {
    self.value = date as? Value
    self.selectValue(date as? Value, in: calendar)
    done()
  }
  
  private func handleRangeDateSelection(date: Date, calendar: JTACMonthView) {
    let dateHelper = DateRangeHelper(calendar: self.config.calendar)
    let newRange = dateHelper.calculateNewRange(
      currentRange: self.value as? PickerRange,
      selectedDate: date,
      hasInitialValue: self.initialValue != nil
    )
    
    self.value = newRange.range as? Value
    self.selectValue(newRange.range as? Value, in: calendar)
    
    if newRange.shouldComplete {
      done()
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

// MARK: - Helper Classes

/// Helper class to manage date range selection logic
private struct DateRangeHelper {
  let calendar: Calendar
  
  struct RangeResult {
    let range: PickerRange
    let shouldComplete: Bool
  }
  
  func calculateNewRange(
    currentRange: PickerRange?,
    selectedDate: Date,
    hasInitialValue: Bool
  ) -> RangeResult {
    
    guard let currentValue = currentRange else {
      return RangeResult(
        range: .from(
          selectedDate.startOfDay(in: calendar),
          to: selectedDate.startOfDay(in: calendar)
        ),
        shouldComplete: false
      )
    }
    
    let rangeSelected = !currentValue.fromDate.isInSameDay(date: currentValue.toDate)
    
    // Handle initial value case
    if !rangeSelected && hasInitialValue {
      return handleInitialValueCase(currentValue: currentValue, selectedDate: selectedDate)
    }
    
    // Handle range already selected case
    if rangeSelected {
      return RangeResult(
        range: .from(
          selectedDate.startOfDay(in: calendar),
          to: selectedDate.endOfDay(in: calendar)
        ),
        shouldComplete: false
      )
    }
    
    // Handle same day selections
    return handleSameDaySelection(currentValue: currentValue, selectedDate: selectedDate)
  }
  
  private func handleInitialValueCase(currentValue: PickerRange, selectedDate: Date) -> RangeResult {
    if selectedDate < currentValue.fromDate {
      return RangeResult(
        range: .from(
          selectedDate.startOfDay(in: calendar),
          to: selectedDate.startOfDay(in: calendar)
        ),
        shouldComplete: false
      )
    } else {
      return RangeResult(
        range: .from(
          currentValue.fromDate,
          to: selectedDate.endOfDay(in: calendar)
        ),
        shouldComplete: true
      )
    }
  }
  
  private func handleSameDaySelection(currentValue: PickerRange, selectedDate: Date) -> RangeResult {
    // Same day as from date
    if selectedDate.isInSameDay(in: calendar, date: currentValue.fromDate) {
      return RangeResult(
        range: .from(
          currentValue.fromDate,
          to: selectedDate.endOfDay(in: calendar)
        ),
        shouldComplete: true
      )
    }
    
    // Same day as to date
    if selectedDate.isInSameDay(in: calendar, date: currentValue.toDate) {
      return RangeResult(
        range: .from(
          selectedDate.startOfDay(in: calendar),
          to: currentValue.toDate
        ),
        shouldComplete: true
      )
    }
    
    // Date before from date
    if selectedDate < currentValue.fromDate {
      return RangeResult(
        range: .from(
          selectedDate.startOfDay(in: calendar),
          to: selectedDate.endOfDay(in: calendar)
        ),
        shouldComplete: false
      )
    }
    
    // Date after from date
    return RangeResult(
      range: .from(
        currentValue.fromDate,
        to: selectedDate.endOfDay(in: calendar)
      ),
      shouldComplete: true
    )
  }
}
