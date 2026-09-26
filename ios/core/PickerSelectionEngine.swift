import Foundation

struct PickerSelectionState: Equatable {
  var fromDate: Date?
  var toDate: Date?
}

enum PickerSelectionPolicy: Equatable {
  case manual
  case automatic
}

struct PickerSelectionResult {
  let state: PickerSelectionState
  let isComplete: Bool
  let shouldSubmit: Bool
}

/// Calendar selection rules without view, callback, or presentation side effects.
enum PickerSelectionEngine {
  static func select(
    current: PickerSelectionState,
    tappedDate: Date,
    isSingleMode: Bool,
    policy: PickerSelectionPolicy,
    hasInitialValue: Bool,
    calendar: Calendar
  ) -> PickerSelectionResult {
    let tappedStart = calendar.startOfDay(for: tappedDate)

    if isSingleMode {
      return PickerSelectionResult(
        state: PickerSelectionState(fromDate: tappedStart, toDate: nil),
        isComplete: true,
        shouldSubmit: policy == .automatic
      )
    }

    if policy == .automatic {
      guard let start = current.fromDate, current.toDate == nil else {
        return incomplete(from: tappedStart)
      }
      guard tappedStart >= calendar.startOfDay(for: start) else {
        return incomplete(from: tappedStart)
      }
      return completed(from: start, to: tappedStart, calendar: calendar, shouldSubmit: true)
    }

    guard let start = current.fromDate else { return incomplete(from: tappedStart) }
    if current.toDate != nil { return incomplete(from: tappedStart) }

    if hasInitialValue {
      if tappedStart < calendar.startOfDay(for: start) {
        return incomplete(from: tappedStart)
      }
      return completed(from: start, to: tappedStart, calendar: calendar, shouldSubmit: false)
    }

    if tappedStart < calendar.startOfDay(for: start) {
      return completed(from: tappedStart, to: start, calendar: calendar, shouldSubmit: false)
    }
    return completed(from: start, to: tappedStart, calendar: calendar, shouldSubmit: false)
  }

  private static func incomplete(from date: Date) -> PickerSelectionResult {
    PickerSelectionResult(
      state: PickerSelectionState(fromDate: date, toDate: nil),
      isComplete: false,
      shouldSubmit: false
    )
  }

  private static func completed(
    from start: Date,
    to end: Date,
    calendar: Calendar,
    shouldSubmit: Bool
  ) -> PickerSelectionResult {
    let startOfDay = calendar.startOfDay(for: start)
    let endOfDay = calendar.startOfDay(for: end)
    let endOfNextDay = calendar.date(byAdding: .day, value: 1, to: endOfDay) ?? endOfDay
    let inclusiveEnd = calendar.date(byAdding: .second, value: -1, to: endOfNextDay) ?? endOfDay
    return PickerSelectionResult(
      state: PickerSelectionState(fromDate: startOfDay, toDate: inclusiveEnd),
      isComplete: true,
      shouldSubmit: shouldSubmit
    )
  }
}
