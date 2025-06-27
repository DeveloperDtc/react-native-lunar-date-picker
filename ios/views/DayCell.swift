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

  // VIEW 1: Container cho ngày dương lịch và âm lịch
  lazy var dateContainerView: UIView = {
    let view = UIView()
    view.translatesAutoresizingMaskIntoConstraints = false
    return view
  }()

  lazy var dateLabel: UILabel = {
    let label = UILabel()
    label.textAlignment = .center
    label.translatesAutoresizingMaskIntoConstraints = false
    label.alpha = 1.0
    label.font = UIFont.boldSystemFont(
      ofSize: Constants.FontSize.dateLabel
    )
    return label
  }()

  lazy var lunarDateLabel: UILabel = {
    let label = UILabel()
    label.textAlignment = .center
    label.translatesAutoresizingMaskIntoConstraints = false
    label.font = UIFont.systemFont(ofSize: Constants.FontSize.lunarDateLabel)
    label.alpha = 1.0
    return label
  }()

  // VIEW 2: Container cho giá tiền
  lazy var priceContainerView: UIView = {
    let view = UIView()
    view.translatesAutoresizingMaskIntoConstraints = false
    return view
  }()

  lazy var priceLabel: UILabel = {
    let label = UILabel()
    label.textAlignment = .center
    label.translatesAutoresizingMaskIntoConstraints = false
    label.font = UIFont.systemFont(ofSize: Constants.FontSize.priceLabel)
    label.alpha = 1.0
    return label
  }()

  lazy var selectionBackgroundView: UIView = {
    let view = UIView()
    view.isHidden = true
    view.translatesAutoresizingMaskIntoConstraints = false
    view.layer.masksToBounds = true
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

  // MARK: - Variables

  private var config: PickerConfig = PickerConfig.default
  private var isPriceContainerAdded: Bool = false

  // MARK: - Private Methods

  private func setupPriceContainerIfNeeded() {
    if !isPriceContainerAdded {
      self.contentView.addSubview(self.priceContainerView)
      self.priceContainerView.addSubview(self.priceLabel)
      isPriceContainerAdded = true

      // Setup constraints for VIEW 2
      NSLayoutConstraint.activate([
        self.priceContainerView.centerXAnchor.constraint(
          equalTo: contentView.centerXAnchor
        ),
        self.priceContainerView.topAnchor.constraint(
          equalTo: dateContainerView.bottomAnchor,
          constant: Constants.Layout.priceLabelTopSpacing
        ),
        self.priceContainerView.widthAnchor.constraint(
          equalTo: contentView.widthAnchor
        ),

        // Setup constraints for priceLabel inside priceContainerView
        self.priceLabel.centerXAnchor.constraint(
          equalTo: priceContainerView.centerXAnchor
        ),
        self.priceLabel.topAnchor.constraint(
          equalTo: priceContainerView.topAnchor
        ),
        self.priceLabel.bottomAnchor.constraint(
          equalTo: priceContainerView.bottomAnchor
        ),
      ])
    }
  }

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

  override func layoutSubviews() {
    super.layoutSubviews()

    // Update corner radius to make it circular (half of width since it's square)
    self.selectionBackgroundView.layer.cornerRadius =
      max(
        self.selectionBackgroundView.layer.frame.width,
        self.selectionBackgroundView.layer.frame.height
      ) / 2
  }

  // MARK: - Configurations

  public func applyConfig(_ config: PickerConfig) {
    self.config = config

    let backgroundColor = config.dayCell.rangeBackgroundColor.toUIColor()

    self.rightRangeView.backgroundColor = backgroundColor
    self.leftRangeView.backgroundColor = backgroundColor
    self.rightRangeView.layer.cornerRadius = Constants.UI.rangeViewCornerRadius
    self.leftRangeView.layer.cornerRadius = Constants.UI.rangeViewCornerRadius
    self.selectionBackgroundView.backgroundColor = config.dayCell
      .selectedBackgroundColor.toUIColor()
    self.dateLabel.textColor = config.dayCell.dateLabelColor.toUIColor()
    self.lunarDateLabel.textColor = config.dayCell.lunarDateLabelColor
      .toUIColor()
  }

  public func configureSubviews() {
    self.contentView.addSubview(self.leftRangeView)
    self.contentView.addSubview(self.rightRangeView)

    // Luôn add VIEW 1 (dateContainerView)
    self.contentView.addSubview(self.dateContainerView)

    // Add selectionBackgroundView đầu tiên để nó nằm phía sau text
    self.dateContainerView.addSubview(self.selectionBackgroundView)
    self.dateContainerView.addSubview(self.dateLabel)
    self.dateContainerView.addSubview(self.lunarDateLabel)

    // VIEW 2 (priceContainerView) sẽ được add dynamically khi cần thiết
  }

  public func configureConstraints() {
    // Constraints cho VIEW 1 (dateContainerView)
    NSLayoutConstraint.activate([
      self.dateContainerView.centerXAnchor.constraint(
        equalTo: contentView.centerXAnchor
      ),
      self.dateContainerView.topAnchor.constraint(
        equalTo: contentView.topAnchor,
      ),
      self.dateContainerView.widthAnchor.constraint(
        equalTo: contentView.widthAnchor
      ),
    ])

    // Constraints cho các element trong dateContainerView
    NSLayoutConstraint.activate([
      self.dateLabel.centerXAnchor.constraint(
        equalTo: dateContainerView.centerXAnchor
      ),
      self.dateLabel.topAnchor.constraint(
        equalTo: dateContainerView.topAnchor
      ),

      self.lunarDateLabel.centerXAnchor.constraint(
        equalTo: dateContainerView.centerXAnchor
      ),
      self.lunarDateLabel.topAnchor.constraint(
        equalTo: dateLabel.bottomAnchor,
        constant: Constants.Layout.lunarDateLabelTopSpacing
      ),
      self.lunarDateLabel.bottomAnchor.constraint(
        equalTo: dateContainerView.bottomAnchor
      ),
    ])

    // Note: priceContainerView constraints sẽ được add dynamically
    NSLayoutConstraint.activate([
      self.leftRangeView.leftAnchor.constraint(
        equalTo: self.contentView.leftAnchor
      ),
      self.leftRangeView.rightAnchor.constraint(
        equalTo: self.contentView.centerXAnchor
      ),
      self.leftRangeView.topAnchor.constraint(
        equalTo: self.dateContainerView.topAnchor
      ),
      self.leftRangeView.bottomAnchor.constraint(
        equalTo: self.dateContainerView.bottomAnchor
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
      self.rightRangeView.topAnchor.constraint(
        equalTo: self.dateContainerView.topAnchor
      ),
      self.rightRangeView.bottomAnchor.constraint(
        equalTo: self.dateContainerView.bottomAnchor
      ),
    ])

    // Constraints cho selectionBackgroundView trong dateContainerView
    NSLayoutConstraint.activate([
      self.selectionBackgroundView.centerXAnchor.constraint(
        equalTo: self.dateContainerView.centerXAnchor
      ),
      self.selectionBackgroundView.centerYAnchor.constraint(
        equalTo: self.dateContainerView.centerYAnchor
      ),
      self.selectionBackgroundView.widthAnchor.constraint(
        equalTo: self.dateContainerView.heightAnchor,
        constant: 6
      ),
      self.selectionBackgroundView.heightAnchor.constraint(
        equalTo: self.dateContainerView.heightAnchor,
        constant: 8
      ),
    ])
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

    config.dateLabelColor = dateLabelColor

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
    var priceLabelText: String?
    var isSelectedViewHidden = true
    var isDateEnabled = true
    var rangeView = RangeViewConfig()
    // Thay thế UIColor bằng ColorWrapper
    var dateLabelColor: ColorWrapper = ColorWrapper.label
    var lunarDateLabelColor: ColorWrapper = ColorWrapper.label
    var priceLabelColor: ColorWrapper = ColorWrapper.label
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

      // Add/remove VIEW 2 (priceContainerView) based on whether price text is provided
      if let priceLabelText = config.priceLabelText {
        // Setup priceContainerView if needed
        setupPriceContainerIfNeeded()

        // Show and configure VIEW 2
        self.priceContainerView.isHidden = false
        self.priceLabel.text = priceLabelText
        self.priceLabel.textColor = config.priceLabelColor.toUIColor()
        self.priceLabel.alpha = 1.0

      } else {
        // Hide VIEW 2 when no price is needed
        if isPriceContainerAdded {
          self.priceContainerView.isHidden = true
        }
      }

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
        if !self.priceContainerView.isHidden {
          self.priceLabel.alpha = 0.4
        }
      } else if !config.isSelectedViewHidden {
        self.dateLabel.textColor = self.config.dayCell.selectedTextColor
          .toUIColor()
        self.lunarDateLabel.textColor = self.config.dayCell.selectedTextColor
          .toUIColor()
      }

    } else {
      self.dateLabel.isHidden = true
      self.lunarDateLabel.isHidden = true

      // Hide VIEW 2 when date is not shown
      if isPriceContainerAdded {
        self.priceContainerView.isHidden = true
      }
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

    public var rangeBackgroundColor: ColorWrapper = ColorWrapper.customBlack

    public var selectedBackgroundColor: ColorWrapper = ColorWrapper.systemBlue

    public var selectedTextColor: ColorWrapper = ColorWrapper.customWhite

    public var priceLabelColor: ColorWrapper = ColorWrapper.systemBlue

    public var cheapestPriceLabelColor: ColorWrapper = ColorWrapper.systemRed
  }

}
