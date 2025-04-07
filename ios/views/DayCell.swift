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
    label.font = UIFont.systemFont(ofSize: 10)  // Thay 16 bằng kích thước font mong m
    label.alpha = 1.0
    return label
  }()

  // MARK: - Variables

  private var config: PickerConfig.DayCell = PickerConfig.default.dayCell

  private enum Constants {
    static let dateLabelUnavailableColor: UIColor = .tertiaryLabel
    static let selectedBackgroundColor: UIColor = .systemBlue
    static let selectedLabelColor: UIColor = .white
    static let rangeViewCornerRadius: CGFloat = 6
    static let onRangeBackgroundColor: UIColor = .systemBlue
      .withAlphaComponent(0.2)
    static let rangedBackgroundViewVerticalInset: CGFloat = 3
    static let dateLabelFontSize: CGFloat = 17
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
    self.backgroundColor = config.controller.backgroundColor
    let config = config.dayCell
    self.config = config
    self.rightRangeView.backgroundColor = Constants.onRangeBackgroundColor
    self.leftRangeView.backgroundColor = Constants.onRangeBackgroundColor
    self.rightRangeView.layer.cornerRadius = Constants.rangeViewCornerRadius
    self.leftRangeView.layer.cornerRadius = Constants.rangeViewCornerRadius
    self.selectionBackgroundView.backgroundColor =
      Constants.selectedBackgroundColor
    self.dateLabel.font = UIFont.boldSystemFont(
      ofSize: Constants.dateLabelFontSize
    )
    self.dateLabel.textColor = config.dateLabelColor
    self.lunarDateLabel.textColor = config.lunarDateLabelColor
    self.selectionBackgroundView.layer.cornerRadius =
      min(self.frame.width, self.frame.height) / 2
    self.rangeViewTopAnchorConstraints.forEach({
      $0.constant = Constants.rangedBackgroundViewVerticalInset
    })
    self.rangeViewBottomAnchorConstraints.forEach({
      $0.constant = -Constants.rangedBackgroundViewVerticalInset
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
    let inset = Constants.rangedBackgroundViewVerticalInset

    NSLayoutConstraint.activate([
      self.dateLabel.centerXAnchor.constraint(
        equalTo: contentView.centerXAnchor
      ),
      self.dateLabel.topAnchor.constraint(
        equalTo: contentView.topAnchor,
        constant: 8
      ),

      self.lunarDateLabel.centerXAnchor.constraint(
        equalTo: contentView.centerXAnchor
      ),
      self.lunarDateLabel.topAnchor.constraint(equalTo: dateLabel.bottomAnchor),  // Điều chỉnh khoảng cách phía dưới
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
        constant: 1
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
        constant: 1
      ),
      self.selectionBackgroundView.topAnchor.constraint(
        greaterThanOrEqualTo: self.contentView.topAnchor,
        constant: 1
      ),
      self.selectionBackgroundView.rightAnchor.constraint(
        lessThanOrEqualTo: self.contentView.rightAnchor,
        constant: -1
      ),
      self.selectionBackgroundView.bottomAnchor.constraint(
        lessThanOrEqualTo: self.contentView.bottomAnchor,
        constant: -1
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
    dateLabelColor: UIColor = .label,
    lunarDateLabelColor: UIColor = .label
  ) -> ViewConfig {

    var config = ViewConfig()

    // Check if the date is a weekend (Saturday or Sunday)
    if calendar.isDateInWeekend(state.date) {
      config.dateLabelColor = .weekendColor  // Set the desired color for weekend days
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
    var dateLabelColor: UIColor = .label
    var lunarDateLabelColor: UIColor = .label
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
      self.lunarDateLabel.textColor = config.lunarDateLabelColor
      self.dateLabel.text = dateLabelText
      self.dateLabel.textColor = config.dateLabelColor
      self.dateLabel.alpha = 1.0
      self.lunarDateLabel.alpha = 1.0
      if !config.isDateEnabled {
        self.dateLabel.alpha = 0.4
        self.lunarDateLabel.alpha = 0.4
      } else if !config.isSelectedViewHidden {
        self.dateLabel.textColor = Constants.selectedLabelColor
        self.lunarDateLabel.textColor = Constants.selectedLabelColor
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

    public var dateLabelColor: UIColor = UIColor(
      red: 18.0 / 255.0,
      green: 18.0 / 255.0,
      blue: 18.0 / 255.0,
      alpha: 1.0
    )

    public var lunarDateLabelColor: UIColor = .darkLunarDateColor
  }

}
