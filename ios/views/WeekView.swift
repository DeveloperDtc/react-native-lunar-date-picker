//
//  WeekView.swift
//  Pods
//  Pods
//
//  Created by Nguyen Van Duong on 26/3/25.
//  Created by Nguyen Van Duong on 26/3/25.
//

import Foundation
import UIKit

let vietnameseWeekdayNames = ["TH2", "TH3", "TH4", "TH5", "TH6", "TH7", "CN"]
let englishWeekdayNames = ["MON", "TUE", "WED", "THU", "FRI", "SAT", "SUN"]
let vietnameseWeekdayNames = ["TH2", "TH3", "TH4", "TH5", "TH6", "TH7", "CN"]
let englishWeekdayNames = ["MON", "TUE", "WED", "THU", "FRI", "SAT", "SUN"]

final class WeekView: UIView {


  // MARK: - Outlets


  public lazy var stackView: UIStackView = {
    let stackView = UIStackView()
    stackView.backgroundColor = .clear
    stackView.spacing = 0
    stackView.axis = .horizontal
    stackView.distribution = .fillEqually
    stackView.alignment = .center
    stackView.translatesAutoresizingMaskIntoConstraints = false
    return stackView
  }()


  // MARK: - Variables

  private let config: PickerConfig.WeekView

  private let config: PickerConfig.WeekView
  private let calendar: Calendar


  // MARK: - Lifecycle

  init(calendar: Calendar, config: PickerConfig.WeekView) {

  init(calendar: Calendar, config: PickerConfig.WeekView) {
    self.config = config
    self.calendar = calendar
    super.init(frame: .zero)
    self.configureUI()
    self.configureSubviews()
    self.configureConstraints()
  }


  @available(*, unavailable)
  required init?(coder: NSCoder) {
    fatalError("init(coder:) has not been implemented")
  }


  // MARK: - Configuration


  private func configureUI() {
    self.translatesAutoresizingMaskIntoConstraints = false
    self.backgroundColor = self.config.backgroundColor
    self.layer.cornerRadius = 8
    self.layer.cornerRadius = 8
  }


  private func configureSubviews() {
    if config.language == .vi {
    if config.language == .vi {
      for weekdaySymbol in vietnameseWeekdayNames {
        self.stackView.addArrangedSubview(
          self.makeWeekLabel(for: weekdaySymbol))
        self.stackView.addArrangedSubview(
          self.makeWeekLabel(for: weekdaySymbol))
      }
    } else {
      for weekdaySymbol in englishWeekdayNames {
        self.stackView.addArrangedSubview(
          self.makeWeekLabel(for: weekdaySymbol))
        self.stackView.addArrangedSubview(
          self.makeWeekLabel(for: weekdaySymbol))
      }
    }


    self.addSubview(self.stackView)
  }


  func makeWeekLabel(for symbol: String) -> UILabel {
    let label = UILabel()
    label.text = symbol.uppercased()
    label.font = .systemFont(ofSize: 10, weight: .bold)
    label.text = symbol.uppercased()
    label.font = .systemFont(ofSize: 10, weight: .bold)
    label.textAlignment = .center


    let isWeekend = isWeekendDay(weekdaySymbol: symbol)
    // Đặt màu chữ cho cuối tuần thành màu đỏ, ngược lại là màu textColor đã cấu hình trong config
    label.textColor =
      isWeekend
      ? .weekendColor
      : self.config.textColor

    label.textColor =
      isWeekend
      ? .weekendColor
      : self.config.textColor

    return label
  }


  private func configureConstraints() {
    NSLayoutConstraint.activate([
      self.stackView.leftAnchor.constraint(
        equalTo: self.leftAnchor, constant: 4),
      self.stackView.rightAnchor.constraint(
        equalTo: self.rightAnchor, constant: -4),
      self.stackView.leftAnchor.constraint(
        equalTo: self.leftAnchor, constant: 4),
      self.stackView.rightAnchor.constraint(
        equalTo: self.rightAnchor, constant: -4),
      self.stackView.topAnchor.constraint(equalTo: self.topAnchor),
      self.stackView.bottomAnchor.constraint(equalTo: self.bottomAnchor),
      self.stackView.bottomAnchor.constraint(equalTo: self.bottomAnchor),
    ])
    NSLayoutConstraint.activate([
      self.heightAnchor.constraint(equalToConstant: 28)
      self.heightAnchor.constraint(equalToConstant: 28)
    ])
  }


  private func isWeekendDay(weekdaySymbol: String) -> Bool {

    return weekdaySymbol == "CN" || weekdaySymbol == "TH7"
      || weekdaySymbol == "SUN" || weekdaySymbol == "SAT"

    return weekdaySymbol == "CN" || weekdaySymbol == "TH7"
      || weekdaySymbol == "SUN" || weekdaySymbol == "SAT"
  }

}

extension PickerConfig {

  public struct WeekView {
    public var language: Language
    public var darkTheme = false

    public var backgroundColor: UIColor {
      darkTheme ? .darkDateLabel : .lightDateLabel
    }

    public var textColor: UIColor {
      darkTheme ? .lightDateLabel : .darkDateLabel
    }
  }
}
