//
//  Value.swift
//  Pods
//
//  Created by Nguyen Van Duong on 26/3/25.
//
import Foundation

open class PickerValue {
  open class var mode: PickerMode {
    fatalError("Subclasses must override 'mode'")
  }
  
  open func outOfRange(minDate: Date?, maxDate: Date?) -> Bool {
    fatalError("Subclasses must override 'outOfRange'")
  }

  public init() {}
}

public class PickerRange: PickerValue, Hashable {
  public override class var mode: PickerMode {
    return .range
  }

  public let fromDate: Date
  public let toDate: Date

  public init(from fromDate: Date, to toDate: Date) {
    self.fromDate = fromDate
    self.toDate = toDate
    super.init()
  }
  
  public static func from(_ fromDate: Date, to toDate: Date) -> PickerRange {
    return PickerRange(from: fromDate, to: toDate)
  }

  public override func outOfRange(minDate: Date?, maxDate: Date?) -> Bool {
    let min = minDate ?? .distantPast
    let max = maxDate ?? .distantFuture
    return fromDate < min || toDate > max
  }

  public var onSameDay: Bool {
    Calendar.current.isDate(fromDate, inSameDayAs: toDate)
  }

  public func hash(into hasher: inout Hasher) {
    hasher.combine(fromDate)
    hasher.combine(toDate)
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

public class PickerDate: PickerValue {
  public override class var mode: PickerMode {
    return .single
  }

  public let date: Date

  public init(_ date: Date) {
    self.date = date
    super.init()
  }

  public override func outOfRange(minDate: Date?, maxDate: Date?) -> Bool {
    let min = minDate ?? .distantPast
    let max = maxDate ?? .distantFuture
    return date < min || date > max
  }
}
