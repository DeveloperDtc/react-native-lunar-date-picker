//
//  Value.swift
//  Pods
//  Pods
//
//  Created by Nguyen Van Duong on 26/3/25.
//  Created by Nguyen Van Duong on 26/3/25.
//
import Foundation

public protocol PickerValue {
  static var mode: PickerMode { get }

  func outOfRange(minDate: Date?, maxDate: Date?) -> Bool
}

public struct PickerRange: PickerValue, Hashable {

  public var fromDate: Date

  public var toDate: Date

  public static let mode: PickerMode = .range

  public init(from fromDate: Date, to toDate: Date) {
    self.fromDate = fromDate
    self.toDate = toDate
  }

  public static func from(_ fromDate: Date, to toDate: Date) -> PickerRange {
    PickerRange(from: fromDate, to: toDate)
  }

  public var onSameDay: Bool {
    self.fromDate.isInSameDay(date: self.toDate)
  }

  public func outOfRange(minDate: Date?, maxDate: Date?) -> Bool {
    self.fromDate < minDate ?? self.fromDate
      || self.toDate > maxDate ?? self.toDate
  }

  public static func == (lhs: PickerRange, rhs: PickerRange) -> Bool {
    lhs.fromDate == rhs.fromDate && lhs.toDate == rhs.toDate
  }
}

public enum PickerModeSingle {
  case single
}

public enum PickerModeRange {
  case range
}

extension Date: PickerValue {

  public static var mode: PickerMode = .single

  public func outOfRange(minDate: Date?, maxDate: Date?) -> Bool {
    self < minDate ?? self || self > maxDate ?? self
  }

  public override func outOfRange(minDate: Date?, maxDate: Date?) -> Bool {
    let min = minDate ?? .distantPast
    let max = maxDate ?? .distantFuture
    return date < min || date > max
  }
}
