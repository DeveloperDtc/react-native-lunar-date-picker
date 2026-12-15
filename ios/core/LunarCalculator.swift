import Foundation

struct LunarCalculationResult: Equatable {
  let day: Int
  let month: Int
  let year: Int
}

/// Vietnamese lunar calendar calculation, independent of UIKit and persistence.
enum LunarCalculator {
  private static let dayOffset = 2_415_021.076998695
  private static let lunarMonthDays = 29.530588853
  private static let dayThreshold = 2_299_161
  private static let dayConstant = 32_045
  private static let dayConstantOld = 32_083

  static func calculate(
    day: Int,
    month: Int,
    year: Int,
    timeZoneOffsetHours: Double
  ) -> LunarCalculationResult {
    let dayNumber = julianDayFromDate(day: day, month: month, year: year)
    let result = calculateLunarDate(
      dayNumber: dayNumber,
      timeZoneOffsetHours: timeZoneOffsetHours,
      year: year
    )
    return LunarCalculationResult(day: result.2, month: result.1, year: result.0)
  }

  /// Shared Julian Day Number helper so caches can key off the same day number
  /// as the exact calculation without duplicating the arithmetic.
  static func julianDayFromDate(day: Int, month: Int, year: Int) -> Int {
    let a = (14 - month) / 12
    let y = year + 4800 - a
    let m = month + 12 * a - 3
    let julianDay = day + (153 * m + 2) / 5 + 365 * y + y / 4 - y / 100 + y / 400
      - dayConstant
    if julianDay < dayThreshold {
      return day + (153 * m + 2) / 5 + 365 * y + y / 4 - dayConstantOld
    }
    return julianDay
  }

  private static func getNewMoonDay(k: Int, timeZoneOffsetHours: Double) -> Int {
    let t = Double(k) / 1236.85
    let t2 = t * t
    let t3 = t2 * t
    let dr = Double.pi / 180
    let jd1 = 2415020.75933 + lunarMonthDays * Double(k) + 0.0001178 * t2 - 0.000000155 * t3
      + 0.00033 * sin((166.56 + 132.87 * t - 0.009173 * t2) * dr)

    let meanAnomaly = 359.2242 + 29.10535608 * Double(k) - 0.0000333 * t2 - 0.00000347 * t3
    let lunarAnomaly = 306.0253 + 385.81691806 * Double(k) + 0.0107306 * t2 + 0.00001236 * t3
    let latitudeArgument = 21.2964 + 390.67050646 * Double(k) - 0.0016528 * t2 - 0.00000239 * t3

    var correction = (0.1734 - 0.000393 * t) * sin(dr * meanAnomaly)
    correction += 0.0021 * sin(2 * dr * meanAnomaly)
    correction -= 0.4068 * sin(dr * lunarAnomaly)
    correction += 0.0161 * sin(2 * dr * lunarAnomaly)
    correction -= 0.0004 * sin(3 * dr * lunarAnomaly)
    correction += 0.0104 * sin(2 * dr * latitudeArgument)
    correction -= 0.0051 * sin(dr * (meanAnomaly + lunarAnomaly))
    correction -= 0.0074 * sin(dr * (meanAnomaly - lunarAnomaly))
    correction += 0.0004 * sin(dr * (2 * latitudeArgument + meanAnomaly))
    correction -= 0.0004 * sin(dr * (2 * latitudeArgument - meanAnomaly))
    correction -= 0.0006 * sin(dr * (2 * latitudeArgument + lunarAnomaly))
    correction += 0.0010 * sin(dr * (2 * latitudeArgument - lunarAnomaly))
    correction += 0.0005 * sin(dr * (2 * lunarAnomaly + meanAnomaly))

    let deltaT: Double
    if t < -11 {
      deltaT = 0.001 + 0.000839 * t + 0.0002261 * t2 - 0.00000845 * t3 - 0.000000081 * t * t3
    } else {
      deltaT = -0.000278 + 0.000265 * t + 0.000262 * t2
    }

    return Int(floor(jd1 + correction - deltaT + 0.5 + timeZoneOffsetHours / 24))
  }

  private static func getSunLongitude(julianDay: Int, timeZoneOffsetHours: Double) -> Int {
    let t = (Double(julianDay) - 2451545.5 - timeZoneOffsetHours / 24) / 36525
    let t2 = t * t
    let dr = Double.pi / 180
    let meanAnomaly = 357.52910 + 35999.05030 * t - 0.0001559 * t2 - 0.00000048 * t * t2
    let longitude0 = 280.46645 + 36000.76983 * t + 0.0003032 * t2

    var correction = (1.914600 - 0.004817 * t - 0.000014 * t2) * sin(dr * meanAnomaly)
    correction += (0.019993 - 0.000101 * t) * sin(dr * 2 * meanAnomaly)
    correction += 0.000290 * sin(dr * 3 * meanAnomaly)

    var longitude = (longitude0 + correction) * dr
    longitude -= 2 * Double.pi * floor(longitude / (2 * Double.pi))
    return Int(floor(longitude / Double.pi * 6))
  }

  private static func getLunarMonth11(year: Int, timeZoneOffsetHours: Double) -> Int {
    let offset = julianDayFromDate(day: 31, month: 12, year: year) - 2_415_021
    let k = Int(floor(Double(offset) / lunarMonthDays))
    var newMoon = getNewMoonDay(k: k, timeZoneOffsetHours: timeZoneOffsetHours)
    if getSunLongitude(julianDay: newMoon, timeZoneOffsetHours: timeZoneOffsetHours) >= 9 {
      newMoon = getNewMoonDay(k: k - 1, timeZoneOffsetHours: timeZoneOffsetHours)
    }
    return newMoon
  }

  private static func getLeapMonthOffset(a11: Int, timeZoneOffsetHours: Double) -> Int {
    let k = Int(floor((Double(a11) - dayOffset) / lunarMonthDays + 0.5))
    var last = getSunLongitude(
      julianDay: getNewMoonDay(k: k + 1, timeZoneOffsetHours: timeZoneOffsetHours),
      timeZoneOffsetHours: timeZoneOffsetHours
    )
    for i in 2...14 {
      let arc = getSunLongitude(
        julianDay: getNewMoonDay(k: k + i, timeZoneOffsetHours: timeZoneOffsetHours),
        timeZoneOffsetHours: timeZoneOffsetHours
      )
      if arc == last { return i - 1 }
      last = arc
    }
    return 0
  }

  private static func calculateLunarDate(
    dayNumber: Int,
    timeZoneOffsetHours: Double,
    year: Int
  ) -> (Int, Int, Int) {
    let k = Int(floor((Double(dayNumber) - dayOffset) / lunarMonthDays))
    var monthStart = getNewMoonDay(k: k + 1, timeZoneOffsetHours: timeZoneOffsetHours)
    if monthStart > dayNumber {
      monthStart = getNewMoonDay(k: k, timeZoneOffsetHours: timeZoneOffsetHours)
    }

    var a11 = getLunarMonth11(year: year, timeZoneOffsetHours: timeZoneOffsetHours)
    var b11 = getLunarMonth11(year: year + 1, timeZoneOffsetHours: timeZoneOffsetHours)
    var lunarYear = year + 1
    if a11 >= monthStart {
      lunarYear = year
      a11 = getLunarMonth11(year: year - 1, timeZoneOffsetHours: timeZoneOffsetHours)
      b11 = getLunarMonth11(year: year, timeZoneOffsetHours: timeZoneOffsetHours)
    }

    let lunarDay = dayNumber - monthStart + 1
    let diff = Int(floor(Double(monthStart - a11) / 29))
    var lunarMonth = diff + 11
    if b11 - a11 > 365 {
      let leapMonth = getLeapMonthOffset(a11: a11, timeZoneOffsetHours: timeZoneOffsetHours)
      if diff >= leapMonth { lunarMonth -= 1 }
    }
    if lunarMonth > 12 { lunarMonth -= 12 }
    if lunarMonth >= 11 && diff < 4 { lunarYear -= 1 }
    return (lunarYear, lunarMonth, lunarDay)
  }
}
