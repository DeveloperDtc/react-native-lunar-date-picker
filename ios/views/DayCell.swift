//
//  DayCell.swift
//  Pods
//
//  Created by Nguyen Van Duong on 7/4/25.
//

import Foundation
import JTAppleCalendar
import UIKit

final class DayCell: JTACDayCell {

  lazy var dateLabel: UILabel = {
    let label = UILabel()
    label.textAlignment = .center
    label.translatesAutoresizingMaskIntoConstraints = false
    label.alpha = 1.0
    return label
  }()

  lazy var selectionBackgroundView: UIView = {
    let view = UIView()
    view.isHidden = true
    view.translatesAutoresizingMaskIntoConstraints = false
    return view
  }()

  lazy var leftRangeView: UIView = {
    let view = UIView()
    view.layer.masksToBounds = true
    view.layer.cornerCurve = .continuous
    view.translatesAutoresizingMaskIntoConstraints = false
    return view
  }()

  lazy var rightRangeView: UIView = {
    let view = UIView()
    view.layer.masksToBounds = true
    view.layer.cornerCurve = .continuous
    view.translatesAutoresizingMaskIntoConstraints = false
    return view
  }()

  // Thêm UILabel để hiển thị âm lịch
  lazy var lunarDateLabel: UILabel = {
    let label = UILabel()
    label.textAlignment = .center
    label.translatesAutoresizingMaskIntoConstraints = false
    label.font = UIFont.systemFont(ofSize: Constants.FontSize.lunarDateLabel)
    label.alpha = 1.0
    return label
  }()

  // MARK: - Variables

  private var config: PickerConfig = PickerConfig.default

  private enum LocalConstants {
    //    static let dateLabelUnavailableColor: UIColor = .tertiaryLabel
    //    static let selectedBackgroundColor: UIColor = Constants.SelectionColors
    //      .selectedBackground.toUIColor()
    //    static let selectedLabelColor: UIColor = Constants.SelectionColors
    //      .selectedText.toUIColor()
    static let rangeViewCornerRadius: CGFloat = Constants.UI
      .rangeViewCornerRadius
    static let rangedBackgroundViewVerticalInset: CGFloat = Constants.UI
      .rangedBackgroundViewVerticalInset
    static let dateLabelFontSize: CGFloat = Constants.FontSize.dateLabel
  }

  private var rangeViewTopAnchorConstraints: [NSLayoutConstraint] = []
  private var rangeViewBottomAnchorConstraints: [NSLayoutConstraint] = []

  // MARK: - Lifecycle

  override init(frame: CGRect) {
    super.init(frame: frame)
    self.configureSubviews()
    self.configureConstraints()
    self.applyConfig(.default)
  }

  @available(*, unavailable)
  required init?(coder aDecoder: NSCoder) {
    fatalError("init(coder:) has not been implemented")
  }

  // MARK: - Configurations

  public func applyConfig(_ config: PickerConfig) {
    self.config = config

    let backgroundColor = config.dayCell.rangeBackgroundColor.toUIColor()
      .withAlphaComponent(config.dayCell.rangeBackgroundAlpha)

    self.rightRangeView.backgroundColor = backgroundColor
    self.leftRangeView.backgroundColor = backgroundColor
    self.rightRangeView.layer.cornerRadius =
      LocalConstants.rangeViewCornerRadius
    self.leftRangeView.layer.cornerRadius = LocalConstants.rangeViewCornerRadius
    self.selectionBackgroundView.backgroundColor = config.dayCell
      .selectedBackgroundColor.toUIColor()
    self.dateLabel.font = UIFont.boldSystemFont(
      ofSize: LocalConstants.dateLabelFontSize
    )
    self.dateLabel.textColor = config.dayCell.dateLabelColor.toUIColor()
    self.lunarDateLabel.textColor = config.dayCell.lunarDateLabelColor
      .toUIColor()
    self.selectionBackgroundView.layer.cornerRadius =
      min(self.frame.width, self.frame.height) / 2
    self.rangeViewTopAnchorConstraints.forEach({
      $0.constant = LocalConstants.rangedBackgroundViewVerticalInset
    })
    self.rangeViewBottomAnchorConstraints.forEach({
      $0.constant = -LocalConstants.rangedBackgroundViewVerticalInset
    })
  }

  public func configureSubviews() {
    self.contentView.addSubview(self.leftRangeView)
    self.contentView.addSubview(self.rightRangeView)
    self.contentView.addSubview(self.selectionBackgroundView)
    self.contentView.addSubview(self.dateLabel)
    self.contentView.addSubview(self.lunarDateLabel)  // Thêm âm lịch
    self.selectionBackgroundView.layer.cornerRadius =
      .minimum(self.frame.width, self.frame.height) / 2
  }

  public func configureConstraints() {
    let inset = LocalConstants.rangedBackgroundViewVerticalInset

    NSLayoutConstraint.activate([
      self.dateLabel.centerXAnchor.constraint(
        equalTo: contentView.centerXAnchor
      ),
      self.dateLabel.topAnchor.constraint(
        equalTo: contentView.topAnchor,
        constant: Constants.Layout.dateLabelTopPadding
      ),

      self.lunarDateLabel.centerXAnchor.constraint(
        equalTo: contentView.centerXAnchor
      ),
      self.lunarDateLabel.topAnchor.constraint(equalTo: dateLabel.bottomAnchor),
    ])
    NSLayoutConstraint.activate([
      self.leftRangeView.leftAnchor.constraint(
        equalTo: self.contentView.leftAnchor
      ),
      self.leftRangeView.rightAnchor.constraint(
        equalTo: self.contentView.centerXAnchor
      ),
    ])
    NSLayoutConstraint.activate([
      self.rightRangeView.leftAnchor.constraint(
        equalTo: self.contentView.centerXAnchor
      ),
      // Add small offset to prevent spacing between cells
      self.rightRangeView.rightAnchor.constraint(
        equalTo: self.contentView.rightAnchor,
        constant: Constants.Layout.cellPadding
      ),
    ])
    NSLayoutConstraint.activate([
      {
        let constraint = self.selectionBackgroundView.heightAnchor.constraint(
          equalToConstant: 100
        )
        constraint.priority = .defaultLow
        return constraint
      }(),
      self.selectionBackgroundView.leftAnchor.constraint(
        greaterThanOrEqualTo: self.contentView.leftAnchor,
        constant: Constants.Layout.cellPadding
      ),
      self.selectionBackgroundView.topAnchor.constraint(
        greaterThanOrEqualTo: self.contentView.topAnchor,
        constant: Constants.Layout.cellPadding
      ),
      self.selectionBackgroundView.rightAnchor.constraint(
        lessThanOrEqualTo: self.contentView.rightAnchor,
        constant: -Constants.Layout.cellPadding
      ),
      self.selectionBackgroundView.bottomAnchor.constraint(
        lessThanOrEqualTo: self.contentView.bottomAnchor,
        constant: -Constants.Layout.cellPadding
      ),
      self.selectionBackgroundView.centerXAnchor.constraint(
        equalTo: self.contentView.centerXAnchor
      ),
      self.selectionBackgroundView.centerYAnchor.constraint(
        equalTo: self.contentView.centerYAnchor
      ),
      self.selectionBackgroundView.widthAnchor.constraint(
        equalTo: self.selectionBackgroundView.heightAnchor
      ),
    ])
    self.rangeViewTopAnchorConstraints = [
      self.leftRangeView.topAnchor.constraint(
        equalTo: self.contentView.topAnchor,
        constant: inset
      ),
      self.rightRangeView.topAnchor.constraint(
        equalTo: self.contentView.topAnchor,
        constant: inset
      ),
    ]
    self.rangeViewBottomAnchorConstraints = [
      self.leftRangeView.bottomAnchor.constraint(
        equalTo: self.contentView.bottomAnchor,
        constant: -inset
      ),
      self.rightRangeView.bottomAnchor.constraint(
        equalTo: self.contentView.bottomAnchor,
        constant: -inset
      ),
    ]
    NSLayoutConstraint.activate(self.rangeViewTopAnchorConstraints)
    NSLayoutConstraint.activate(self.rangeViewBottomAnchorConstraints)
  }

  public static func makeViewConfig(
    for state: CellState,
    minimumDate: Date?,
    maximumDate: Date?,
    rangeValue: PickerRange?,
    calendar: Calendar,
    dateLabelColor: ColorWrapper = ColorWrapper.label,
    lunarDateLabelColor: ColorWrapper = ColorWrapper.label
  ) -> ViewConfig {

    var config = ViewConfig()

    // Check if the date is a weekend (Saturday or Sunday)
    if calendar.isDateInWeekend(state.date) {
      config.dateLabelColor = ColorWrapper.weekendColor  // Set the desired color for weekend days
    } else {
      config.dateLabelColor = dateLabelColor  // Default color for other days
    }

    config.lunarDateLabelColor = lunarDateLabelColor

    if state.dateBelongsTo != .thisMonth {

      config.isSelectedViewHidden = true

      if let value = rangeValue {

        let calendar = Calendar.current
        var showRangeView = false

        if state.dateBelongsTo == .followingMonthWithinBoundary {
          let endOfPreviousMonth = calendar.date(
            byAdding: .month,
            value: -1,
            to: state.date
          )!.endOfMonth(
            in: calendar
          )
          let startOfCurrentMonth = state.date.startOfMonth(in: calendar)
          let fromDateIsInPast = value.fromDate < endOfPreviousMonth
          let toDateIsInFutureOrCurrent = value.toDate > startOfCurrentMonth
          showRangeView = fromDateIsInPast && toDateIsInFutureOrCurrent
        } else if state.dateBelongsTo == .previousMonthWithinBoundary {
          let startOfNextMonth = calendar.date(
            byAdding: .month,
            value: 1,
            to: state.date
          )!.startOfMonth(
            in: calendar
          )
          let endOfCurrentMonth = state.date.endOfMonth(in: calendar)
          let toDateIsInFuture = value.toDate > startOfNextMonth
          let fromDateIsInPastOrCurrent = value.fromDate < endOfCurrentMonth
          showRangeView = toDateIsInFuture && fromDateIsInPastOrCurrent
        }

        if showRangeView {

          if state.day.rawValue == calendar.firstWeekday {
            config.rangeView.leftSideState = .rounded
            config.rangeView.rightSideState = .squared
          } else if state.day.rawValue == calendar.lastWeekday {
            config.rangeView.leftSideState = .squared
            config.rangeView.rightSideState = .rounded
          } else {
            config.rangeView.leftSideState = .squared
            config.rangeView.rightSideState = .squared
          }
        }

      }

      return config
    }

    config.dateLabelText = state.text

    if let minimumDate, state.date < minimumDate.startOfDay() {
      config.isDateEnabled = false
      return config
    } else if let maximumDate, state.date > maximumDate.endOfDay() {
      config.isDateEnabled = false
      return config
    }

    if state.isSelected {

      let position = state.selectedPosition()

      switch position {

      case .full:
        config.isSelectedViewHidden = false

      case .left,
        .right,
        .middle:
        config.isSelectedViewHidden = position == .middle

        if position == .right, state.day.rawValue == calendar.firstWeekday {
          config.rangeView.leftSideState = .rounded

        } else if position == .left, state.day.rawValue == calendar.lastWeekday
        {
          config.rangeView.rightSideState = .rounded

        } else if position == .left {
          config.rangeView.rightSideState = .squared

        } else if position == .right {
          config.rangeView.leftSideState = .squared

        } else if state.day.rawValue == calendar.firstWeekday {
          config.rangeView.leftSideState = .rounded
          config.rangeView.rightSideState = .squared

        } else if state.day.rawValue == calendar.lastWeekday {
          config.rangeView.leftSideState = .squared
          config.rangeView.rightSideState = .rounded

        } else {
          config.rangeView.leftSideState = .squared
          config.rangeView.rightSideState = .squared
        }

      default:
        break
      }

    }

    return config
  }

  enum RangeSideState {
    case squared
    case rounded
    case hidden
  }

  struct RangeViewConfig: Hashable {

    var leftSideState: RangeSideState = .hidden
    var rightSideState: RangeSideState = .hidden

    var isHidden: Bool {
      self.leftSideState == .hidden && self.rightSideState == .hidden
    }

  }

  struct ViewConfig {
    var dateLabelText: String?
    var lunarDateLabelText: String?
    var isSelectedViewHidden = true
    var isDateEnabled = true
    var rangeView = RangeViewConfig()
    // Thay thế UIColor bằng ColorWrapper
    var dateLabelColor: ColorWrapper = ColorWrapper.label
    var lunarDateLabelColor: ColorWrapper = ColorWrapper.label
  }

  internal func configure(for config: ViewConfig) {

    self.selectionBackgroundView.isHidden = config.isSelectedViewHidden
    self.isUserInteractionEnabled =
      config.dateLabelText != nil && config.isDateEnabled
      && config.lunarDateLabelText != nil
    self.clipsToBounds =
      config.dateLabelText == nil || config.lunarDateLabelText == nil

    if let dateLabelText = config.dateLabelText {
      self.dateLabel.isHidden = false
      self.lunarDateLabel.isHidden = false
      self.lunarDateLabel.text = config.lunarDateLabelText
      // Sử dụng .toUIColor() để convert ColorWrapper thành UIColor
      self.lunarDateLabel.textColor = config.lunarDateLabelColor.toUIColor()
      self.dateLabel.text = dateLabelText
      self.dateLabel.textColor = config.dateLabelColor.toUIColor()
      self.dateLabel.alpha = 1.0
      self.lunarDateLabel.alpha = 1.0
      if !config.isDateEnabled {
        self.dateLabel.alpha = 0.4
        self.lunarDateLabel.alpha = 0.4
      } else if !config.isSelectedViewHidden {
        self.dateLabel.textColor = self.config.dayCell.selectedTextColor
          .toUIColor()
        self.lunarDateLabel.textColor = self.config.dayCell.selectedTextColor
          .toUIColor()
      }

    } else {
      self.dateLabel.isHidden = true
      self.lunarDateLabel.isHidden = true
    }

    switch config.rangeView.rightSideState {
    case .squared:
      self.rightRangeView.isHidden = false
      self.rightRangeView.layer.maskedCorners = []
    case .rounded:
      self.rightRangeView.isHidden = false
      self.rightRangeView.layer.maskedCorners = [
        .layerMaxXMinYCorner, .layerMaxXMaxYCorner,
      ]
    case .hidden:
      self.rightRangeView.isHidden = true
    }

    switch config.rangeView.leftSideState {
    case .squared:
      self.leftRangeView.isHidden = false
      self.leftRangeView.layer.maskedCorners = []
    case .rounded:
      self.leftRangeView.isHidden = false
      self.leftRangeView.layer.maskedCorners = [
        .layerMinXMinYCorner, .layerMinXMaxYCorner,
      ]
    case .hidden:
      self.leftRangeView.isHidden = true
    }

  }

}

extension PickerConfig {

  public struct DayCell {

    // Thay thế UIColor bằng ColorWrapper
    public var dateLabelColor: ColorWrapper = ColorWrapper.customBlack

    public var weekendLabelColor: ColorWrapper = ColorWrapper.customBlack

    public var lunarDateLabelColor: ColorWrapper = ColorWrapper
      .darkLunarDateColor

    public var specialDateLabelColor: ColorWrapper = ColorWrapper
      .darkLunarDateColor

    public var rangeBackgroundAlpha = 0.2

    public var rangeBackgroundColor: ColorWrapper = ColorWrapper.customBlack

    public var selectedBackgroundColor: ColorWrapper = ColorWrapper.systemBlue

    public var selectedTextColor: ColorWrapper = ColorWrapper.customWhite
  }

}
