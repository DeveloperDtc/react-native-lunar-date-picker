import Foundation

public func getVietnameseLunarDate(_ date: Date, _ timeZone: TimeZone) -> LunarDate {
  var calendar = Calendar(identifier: .gregorian)
  calendar.timeZone = timeZone
  let components = calendar.dateComponents([.day, .month, .year], from: date)
  let offsetHours = Double(timeZone.secondsFromGMT(for: date)) / 3600
  let result = LunarCalculator.calculate(
    day: components.day ?? 0,
    month: components.month ?? 0,
    year: components.year ?? 0,
    timeZoneOffsetHours: offsetHours
  )
  return LunarDate(day: result.day, month: result.month, year: result.year)
}
