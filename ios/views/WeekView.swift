//
//  WeekView.swift
//  Base
//
//  Created by Datacom Vietnam on 20/07/2023.
//

import Foundation
import UIKit

let vietnameseWeekdayNames = [ "TH2", "TH3", "TH4", "TH5", "TH6", "TH7", "CN"]
let englishWeekdayNames = ["MON", "TUE", "WED", "THU", "FRI", "SAT","SUN"]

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
  
  private let config: FastisConfig.WeekView
  private let calendar: Calendar
  
  // MARK: - Lifecycle
  
  init(calendar: Calendar, config: FastisConfig.WeekView) {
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
    self.layer.cornerRadius = self.config.cornerRadius
  }
  
  private func configureSubviews() {
    let numDays = self.calendar.shortStandaloneWeekdaySymbols.count
    let first = self.calendar.firstWeekday - 1
    let end = first + numDays - 1
    //      let days = (first ... end).map({ self.calendar.shortStandaloneWeekdaySymbols[$0 % numDays] })
    //      for weekdaySymbol in days {
    //          self.stackView.addArrangedSubview(self.makeWeekLabel(for: weekdaySymbol))
    //      }
    if config.language == "vi" {
      for weekdaySymbol in vietnameseWeekdayNames {
        self.stackView.addArrangedSubview(self.makeWeekLabel(for: weekdaySymbol))
      }
    } else {
      for weekdaySymbol in englishWeekdayNames {
        self.stackView.addArrangedSubview(self.makeWeekLabel(for: weekdaySymbol))
      }
    }
    
    self.addSubview(self.stackView)
  }
  
  func makeWeekLabel(for symbol: String) -> UILabel {
    let label = UILabel()
    label.text = self.config.uppercaseWeekName ? symbol.uppercased() : symbol
    label.font = self.config.textFont
    label.textAlignment = .center
    
    let isWeekend = isWeekendDay(weekdaySymbol: symbol)
    // Đặt màu chữ cho cuối tuần thành màu đỏ, ngược lại là màu textColor đã cấu hình trong config
    label.textColor = isWeekend ? UIColor(
      red: 2.0 / 255.0,
      green: 88.0 / 255.0,
      blue: 156.0 / 255.0,
      alpha: 1.0
    ) : self.config.textColor
    
    return label
  }
  
  private func configureConstraints() {
    NSLayoutConstraint.activate([
      self.stackView.leftAnchor.constraint(equalTo: self.leftAnchor, constant: 4),
      self.stackView.rightAnchor.constraint(equalTo: self.rightAnchor, constant: -4),
      self.stackView.topAnchor.constraint(equalTo: self.topAnchor),
      self.stackView.bottomAnchor.constraint(equalTo: self.bottomAnchor)
    ])
    NSLayoutConstraint.activate([
      self.heightAnchor.constraint(equalToConstant: self.config.height)
    ])
  }
  
  private func isWeekendDay(weekdaySymbol: String) -> Bool {
    
    return weekdaySymbol == "CN" || weekdaySymbol == "TH7" || weekdaySymbol == "SUN" || weekdaySymbol == "SAT"
  }
  
}

public extension FastisConfig {
  
  /**
   Top header view with week day names
   
   Configurable in FastisConfig.``FastisConfig/weekView-swift.property`` property
   */
  struct WeekView {
    
    /**
     Background color of the view
     
     Default value — `.secondarySystemBackground`
     */
    public var backgroundColor: UIColor = .secondarySystemBackground
    
    /**
     Text color of labels
     
     Default value — `.secondaryLabel`
     */
    public var textColor: UIColor = .secondaryLabel
    
    /**
     Text font of labels
     
     Default value — `.systemFont(ofSize: 10, weight: .bold)`
     */
    public var textFont: UIFont = .systemFont(ofSize: 10, weight: .bold)
    
    /**
     Height of the view
     
     Default value — `28pt`
     */
    public var height: CGFloat = 28
    
    /**
     Corner radius of the view
     
     Default value — `8pt`
     */
    public var cornerRadius: CGFloat = 8
    
    /**
     Make week names uppercased
     
     Default value — `true`
     */
    public var uppercaseWeekName = true
    
    public var language = "en"
    
  }
}

