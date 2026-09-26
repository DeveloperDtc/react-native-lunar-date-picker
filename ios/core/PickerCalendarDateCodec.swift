import Foundation

/// Converts between picker calendar days and instants at a specific timezone.
enum PickerCalendarDateCodec {
  static func gregorianCalendar(timeZone: TimeZone, locale: Locale = .current) -> Calendar {
    var calendar = Calendar(identifier: .gregorian)
    calendar.timeZone = timeZone
    calendar.locale = locale
    return calendar
  }

  static func dateFromString(_ value: String, timeZone: TimeZone) -> Date? {
    let formatter = makeFormatter(timeZone: timeZone)
    guard let date = formatter.date(from: value), formatter.string(from: date) == value else {
      return nil
    }
    return date
  }

  static func stringFromDate(_ date: Date, timeZone: TimeZone) -> String {
    makeFormatter(timeZone: timeZone).string(from: date)
  }

  static func dateParts(at instant: Date, timeZone: TimeZone) -> DateComponents {
    let calendar = gregorianCalendar(timeZone: timeZone)
    return calendar.dateComponents([.year, .month, .day, .hour, .minute], from: instant)
  }

  private static func makeFormatter(timeZone: TimeZone) -> DateFormatter {
    let formatter = DateFormatter()
    formatter.dateFormat = "dd/MM/yyyy"
    formatter.locale = Locale(identifier: "en_US_POSIX")
    formatter.calendar = gregorianCalendar(timeZone: timeZone, locale: formatter.locale)
    formatter.timeZone = timeZone
    formatter.isLenient = false
    return formatter
  }
}
