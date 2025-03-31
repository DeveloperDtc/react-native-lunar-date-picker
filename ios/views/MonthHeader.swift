//
//  MonthHeader.swift
//  Pods
//  Pods
//
//  Created by Nguyen Van Duong on 26/3/25.
//  Created by Nguyen Van Duong on 26/3/25.
//

import Foundation
import JTAppleCalendar
import UIKit

let vietnameseMonthNames = [
  "Tháng 1", "Tháng 2", "Tháng 3", "Tháng 4", "Tháng 5", "Tháng 6",
  "Tháng 7", "Tháng 8", "Tháng 9", "Tháng 10", "Tháng 11", "Tháng 12",
  "Tháng 7", "Tháng 8", "Tháng 9", "Tháng 10", "Tháng 11", "Tháng 12",
]

let englishMonthNames = [
  "January", "February", "March", "April", "May", "June",
  "July", "August", "September", "October", "November", "December",
  "July", "August", "September", "October", "November", "December",
]

final class MonthHeader: JTACMonthReusableView {


  // MARK: - Outlets


  private lazy var monthLabel: UILabel = {
    let label = UILabel()
    label.text = "Month name"
    label.translatesAutoresizingMaskIntoConstraints = false
    return label
  }()


  // MARK: - Variables


  private var leftAnchorConstraint: NSLayoutConstraint?
  private var rightAnchorConstraint: NSLayoutConstraint?
  private var topAnchorConstraint: NSLayoutConstraint?
  private var bottomAnchorConstraint: NSLayoutConstraint?
  private var language: Language?
  private var darkTheme: Bool = true

  private var language: Language?
  private var darkTheme: Bool = true

  internal var calculatedHeight: CGFloat = 0
  internal var tapHandler: (() -> Void)?
  private lazy var monthFormatter = DateFormatter()


  // MARK: - Lifecycle


  override init(frame: CGRect) {
    super.init(frame: frame)
    self.configureSubviews()
    self.configureConstraints()
    self.applyConfig(PickerConfig.default.monthHeader)
    let tapRecognizer = UITapGestureRecognizer(
      target: self, action: #selector(self.viewTapped))
    self.applyConfig(PickerConfig.default.monthHeader)
    let tapRecognizer = UITapGestureRecognizer(
      target: self, action: #selector(self.viewTapped))
    self.addGestureRecognizer(tapRecognizer)
  }


  @available(*, unavailable)
  public required init?(coder aDecoder: NSCoder) {
    fatalError("init(coder:) has not been implemented")
  }


  // MARK: - Configuration


  private func configureSubviews() {
    self.addSubview(self.monthLabel)
  }


  private func configureConstraints() {
    self.leftAnchorConstraint = self.monthLabel.leftAnchor.constraint(
      equalTo: self.leftAnchor)
    self.rightAnchorConstraint = self.monthLabel.rightAnchor.constraint(
      equalTo: self.rightAnchor)
    self.topAnchorConstraint = self.monthLabel.topAnchor.constraint(
      equalTo: self.topAnchor)
    self.bottomAnchorConstraint = self.monthLabel.bottomAnchor.constraint(
      equalTo: self.bottomAnchor)
    NSLayoutConstraint.activate(
      [
        self.leftAnchorConstraint, self.rightAnchorConstraint,
        self.topAnchorConstraint, self.bottomAnchorConstraint,
      ].compactMap({ $0 }))
    self.leftAnchorConstraint = self.monthLabel.leftAnchor.constraint(
      equalTo: self.leftAnchor)
    self.rightAnchorConstraint = self.monthLabel.rightAnchor.constraint(
      equalTo: self.rightAnchor)
    self.topAnchorConstraint = self.monthLabel.topAnchor.constraint(
      equalTo: self.topAnchor)
    self.bottomAnchorConstraint = self.monthLabel.bottomAnchor.constraint(
      equalTo: self.bottomAnchor)
    NSLayoutConstraint.activate(
      [
        self.leftAnchorConstraint, self.rightAnchorConstraint,
        self.topAnchorConstraint, self.bottomAnchorConstraint,
      ].compactMap({ $0 }))
  }


  internal func configure(for date: Date) {
    let calendar = Calendar.current
    let monthIndex = calendar.component(.month, from: date) - 1  // Month index is zero-based
    let monthIndex = calendar.component(.month, from: date) - 1  // Month index is zero-based
    let year = calendar.component(.year, from: date)
    let monthName =
      (language == Language.vi)
      ? vietnameseMonthNames[monthIndex] : englishMonthNames[monthIndex]
    let monthName =
      (language == Language.vi)
      ? vietnameseMonthNames[monthIndex] : englishMonthNames[monthIndex]
    self.monthLabel.text = "\(monthName) \(year)"
    self.monthLabel.textColor =
      darkTheme ? .lightDateLabel : .darkDateLabel
  }


  // MARK: - Actions

  internal func applyConfig(_ config: PickerConfig.MonthHeader) {
    self.darkTheme = config.darkTheme

  internal func applyConfig(_ config: PickerConfig.MonthHeader) {
    self.darkTheme = config.darkTheme
    self.language = config.language
    self.monthLabel.font = .systemFont(ofSize: 17, weight: .semibold)
    self.monthLabel.textColor = config.darkTheme ? .lightDateLabel : .darkDateLabel
    self.monthLabel.textAlignment = .left
    self.leftAnchorConstraint?.constant = 8
    self.rightAnchorConstraint?.constant = -16
    self.topAnchorConstraint?.constant = 24
    self.bottomAnchorConstraint?.constant = -4
    self.monthFormatter.dateFormat = "LLLL yyyy"
    self.monthFormatter.locale = .current
  }


  @objc
  private func viewTapped() {
    self.tapHandler?()
  }


}

extension PickerConfig {

  public struct MonthHeader {

    public var language: Language

    public var darkTheme = false
  }

}
extension PickerConfig {

  public struct MonthHeader {

    public var language: Language

    public var darkTheme = false
  }

}
