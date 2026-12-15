package com.margelo.nitro.lunardatepicker.utils

import java.time.LocalDate
import kotlin.math.PI
import kotlin.math.floor
import kotlin.math.sin

data class LunarDate(val day: Int, val month: Int, val year: Int)

/** Vietnamese lunar date calculation with no Android or cache dependencies. */
object LunarCalculator {
  private const val DAY_OFFSET = 2415021.076998695
  private const val LUNAR_MONTH_DAYS = 29.530588853
  private const val DAY_THRESHOLD = 2299161
  private const val DAY_CONSTANT = 32045
  private const val DAY_CONSTANT_OLD = 32083

  fun calculate(day: Int, month: Int, year: Int, timeZoneOffsetHours: Double): LunarDate {
    val dayNumber = julianDayFromDate(day, month, year)
    val (lunarYear, lunarMonth, lunarDay) = calculateLunarDate(
      dayNumber = dayNumber,
      timeZoneOffsetHours = timeZoneOffsetHours,
      year = year
    )
    return LunarDate(lunarDay, lunarMonth, lunarYear)
  }

  fun calculate(date: LocalDate, timeZoneOffsetHours: Double): LunarDate =
    calculate(date.dayOfMonth, date.monthValue, date.year, timeZoneOffsetHours)

  private fun julianDayFromDate(day: Int, month: Int, year: Int): Int {
    val a = (14 - month) / 12
    val y = year + 4800 - a
    val m = month + 12 * a - 3
    val julianDay = day + (153 * m + 2) / 5 + 365 * y + y / 4 - y / 100 + y / 400 - DAY_CONSTANT
    return if (julianDay < DAY_THRESHOLD) {
      day + (153 * m + 2) / 5 + 365 * y + y / 4 - DAY_CONSTANT_OLD
    } else {
      julianDay
    }
  }

  private fun getNewMoonDay(k: Int, timeZoneOffsetHours: Double): Int {
    val t = k.toDouble() / 1236.85
    val t2 = t * t
    val t3 = t2 * t
    val dr = PI / 180
    val jd1 = 2415020.75933 + LUNAR_MONTH_DAYS * k + 0.0001178 * t2 - 0.000000155 * t3 +
      0.00033 * sin((166.56 + 132.87 * t - 0.009173 * t2) * dr)

    val meanAnomaly = 359.2242 + 29.10535608 * k - 0.0000333 * t2 - 0.00000347 * t3
    val lunarAnomaly = 306.0253 + 385.81691806 * k + 0.0107306 * t2 + 0.00001236 * t3
    val latitudeArgument = 21.2964 + 390.67050646 * k - 0.0016528 * t2 - 0.00000239 * t3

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

    val deltaT = if (t < -11) {
      0.001 + 0.000839 * t + 0.0002261 * t2 - 0.00000845 * t3 - 0.000000081 * t * t3
    } else {
      -0.000278 + 0.000265 * t + 0.000262 * t2
    }

    val newMoonJulianDay = jd1 + correction - deltaT
    return floor(newMoonJulianDay + 0.5 + timeZoneOffsetHours / 24).toInt()
  }

  private fun getSunLongitude(julianDay: Int, timeZoneOffsetHours: Double): Int {
    val t = (julianDay.toDouble() - 2451545.5 - timeZoneOffsetHours / 24) / 36525
    val t2 = t * t
    val dr = PI / 180
    val meanAnomaly = 357.52910 + 35999.05030 * t - 0.0001559 * t2 - 0.00000048 * t * t2
    val longitude0 = 280.46645 + 36000.76983 * t + 0.0003032 * t2

    var correction = (1.914600 - 0.004817 * t - 0.000014 * t2) * sin(dr * meanAnomaly)
    correction += (0.019993 - 0.000101 * t) * sin(dr * 2 * meanAnomaly)
    correction += 0.000290 * sin(dr * 3 * meanAnomaly)

    var longitude = (longitude0 + correction) * dr
    longitude -= 2 * PI * floor(longitude / (2 * PI))
    return floor(longitude / PI * 6).toInt()
  }

  private fun getLunarMonth11(year: Int, timeZoneOffsetHours: Double): Int {
    val offset = julianDayFromDate(31, 12, year) - 2415021
    val k = floor(offset.toDouble() / LUNAR_MONTH_DAYS).toInt()
    var newMoon = getNewMoonDay(k, timeZoneOffsetHours)
    if (getSunLongitude(newMoon, timeZoneOffsetHours) >= 9) {
      newMoon = getNewMoonDay(k - 1, timeZoneOffsetHours)
    }
    return newMoon
  }

  private fun getLeapMonthOffset(a11: Int, timeZoneOffsetHours: Double): Int {
    val k = floor((a11.toDouble() - DAY_OFFSET) / LUNAR_MONTH_DAYS + 0.5).toInt()
    var last = getSunLongitude(getNewMoonDay(k + 1, timeZoneOffsetHours), timeZoneOffsetHours)
    for (i in 2..14) {
      val arc = getSunLongitude(getNewMoonDay(k + i, timeZoneOffsetHours), timeZoneOffsetHours)
      if (arc == last) return i - 1
      last = arc
    }
    return 0
  }

  private fun calculateLunarDate(
    dayNumber: Int,
    timeZoneOffsetHours: Double,
    year: Int
  ): Triple<Int, Int, Int> {
    val k = floor((dayNumber.toDouble() - DAY_OFFSET) / LUNAR_MONTH_DAYS).toInt()
    var monthStart = getNewMoonDay(k + 1, timeZoneOffsetHours)
    if (monthStart > dayNumber) monthStart = getNewMoonDay(k, timeZoneOffsetHours)

    var a11 = getLunarMonth11(year, timeZoneOffsetHours)
    var b11 = getLunarMonth11(year + 1, timeZoneOffsetHours)
    var lunarYear = year + 1
    if (a11 >= monthStart) {
      lunarYear = year
      a11 = getLunarMonth11(year - 1, timeZoneOffsetHours)
      b11 = getLunarMonth11(year, timeZoneOffsetHours)
    }

    val lunarDay = dayNumber - monthStart + 1
    val diff = floor((monthStart - a11).toDouble() / 29).toInt()
    var lunarMonth = diff + 11
    if (b11 - a11 > 365) {
      val leapMonth = getLeapMonthOffset(a11, timeZoneOffsetHours)
      if (diff >= leapMonth) lunarMonth -= 1
    }
    if (lunarMonth > 12) lunarMonth -= 12
    if (lunarMonth >= 11 && diff < 4) lunarYear -= 1
    return Triple(lunarYear, lunarMonth, lunarDay)
  }
}
