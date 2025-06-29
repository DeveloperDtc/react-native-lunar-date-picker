package com.margelo.nitro.lunardatepicker.utils

import com.margelo.nitro.lunardatepicker.models.*
import com.margelo.nitro.lunardatepicker.LDP_Range

import java.util.*
import java.text.SimpleDateFormat
import kotlin.math.*

/**
 * Data class for lunar date information
 */
data class LunarDate(val day: Int, val month: Int, val year: Int)

/**
 * Service for converting between JavaScript timestamps and Java Date objects
 * Also provides lunar calendar conversion functionality
 */
class DateConverter {

  companion object {
    // Constants matching iOS Julian constants
    private const val DAY_OFFSET = 2415021.076998695
    private const val LUNAR_MONTH_DAYS = 29.530588853
    private const val DAY_THRESHOLD = 2299161
    private const val DAY_CONSTANT = 32045
    private const val DAY_CONSTANT_OLD = 32083
  }

  /**
   * Converts a JavaScript timestamp (milliseconds since epoch) to a Java Date
   * @param timestamp JavaScript timestamp in milliseconds
   * @return Java Date object
   */
  fun dateFromJavaScriptTimestamp(timestamp: Double): Date {
    return Date(timestamp.toLong())
  }

  /**
   * Converts a Java Date to a JavaScript timestamp (milliseconds since epoch)
   * @param date Java Date object
   * @return JavaScript timestamp in milliseconds
   */
  fun javaScriptTimestampFromDate(date: Date): Double {
    return date.time.toDouble()
  }

  /**
   * Parses a date string in YYYY-MM-DD format to a Java Date
   * @param dateString Date string in YYYY-MM-DD format
   * @param timeZone Optional timezone, defaults to system timezone
   * @return Java Date object, or null if parsing fails
   */
  fun dateFromString(dateString: String, timeZone: TimeZone = TimeZone.getDefault()): Date? {
    return try {
      val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.US)
      formatter.timeZone = timeZone
      formatter.parse(dateString)
    } catch (e: Exception) {
      null
    }
  }

  /**
   * Converts a Java Date to a string in YYYY-MM-DD format
   * @param date Java Date object
   * @param timeZone Optional timezone, defaults to system timezone
   * @return Date string in YYYY-MM-DD format
   */
  fun stringFromDate(date: Date, timeZone: TimeZone = TimeZone.getDefault()): String {
    val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    formatter.timeZone = timeZone
    return formatter.format(date)
  }

  /**
   * Creates a Range from a single Date (for single date selection)
   * @param date The selected date
   * @param timeZone Optional timezone, defaults to system timezone
   * @return Range with from date string and null to date string
   */
  fun rangeFromDate(date: Date, timeZone: TimeZone = TimeZone.getDefault()): LDP_Range {
    return LDP_Range(
      from = stringFromDate(date, timeZone),
      to = null
    )
  }

  /**
   * Creates a Range from two dates (for range selection)
   * @param fromDate The start date of the range
   * @param toDate The end date of the range
   * @param timeZone Optional timezone, defaults to system timezone
   * @return Range with both from and to date strings
   */
  fun rangeFromDates(fromDate: Date, toDate: Date, timeZone: TimeZone = TimeZone.getDefault()): LDP_Range {
    return LDP_Range(
      from = stringFromDate(fromDate, timeZone),
      to = stringFromDate(toDate, timeZone)
    )
  }

  /**
   * Creates a Calendar instance with the specified timezone
   * @param timeZoneOffsetHours Timezone offset in hours
   * @return Calendar instance with the specified timezone
   */
  fun createCalendar(timeZoneOffsetHours: Double): Calendar {
    val timeZone =
      TimeZone.getTimeZone("GMT${if (timeZoneOffsetHours >= 0) "+" else ""}${timeZoneOffsetHours.toInt()}")
    return Calendar.getInstance(timeZone)
  }

  /**
   * Gets the start of day for a given date
   * @param date Input date
   * @param timeZoneOffsetHours Timezone offset in hours
   * @return Date representing the start of the day
   */
  fun startOfDay(date: Date, timeZoneOffsetHours: Double = 0.0): Date {
    val calendar = createCalendar(timeZoneOffsetHours)
    calendar.time = date
    calendar.set(Calendar.HOUR_OF_DAY, 0)
    calendar.set(Calendar.MINUTE, 0)
    calendar.set(Calendar.SECOND, 0)
    calendar.set(Calendar.MILLISECOND, 0)
    return calendar.time
  }

  /**
   * Gets the end of day for a given date
   * @param date Input date
   * @param timeZoneOffsetHours Timezone offset in hours
   * @return Date representing the end of the day
   */
  fun endOfDay(date: Date, timeZoneOffsetHours: Double = 0.0): Date {
    val calendar = createCalendar(timeZoneOffsetHours)
    calendar.time = date
    calendar.set(Calendar.HOUR_OF_DAY, 23)
    calendar.set(Calendar.MINUTE, 59)
    calendar.set(Calendar.SECOND, 59)
    calendar.set(Calendar.MILLISECOND, 999)
    return calendar.time
  }

  /**
   * Adds days to a date
   * @param date Base date
   * @param days Number of days to add (can be negative)
   * @param timeZoneOffsetHours Timezone offset in hours
   * @return New date with days added
   */
  fun addDays(date: Date, days: Int, timeZoneOffsetHours: Double = 0.0): Date {
    val calendar = createCalendar(timeZoneOffsetHours)
    calendar.time = date
    calendar.add(Calendar.DAY_OF_MONTH, days)
    return calendar.time
  }

  /**
   * Adds months to a date
   * @param date Base date
   * @param months Number of months to add (can be negative)
   * @param timeZoneOffsetHours Timezone offset in hours
   * @return New date with months added
   */
  fun addMonths(date: Date, months: Int, timeZoneOffsetHours: Double = 0.0): Date {
    val calendar = createCalendar(timeZoneOffsetHours)
    calendar.time = date
    calendar.add(Calendar.MONTH, months)
    return calendar.time
  }

  /**
   * Converts a Gregorian date to Vietnamese lunar date
   * @param date Gregorian date to convert
   * @param timeZone TimeZone for conversion
   * @return LunarDate object with lunar day, month, year
   */
  fun getVietnameseLunarDate(date: Date, timeZone: TimeZone): LunarDate {
    val calendar = Calendar.getInstance(timeZone).apply { time = date }
    val day = calendar.get(Calendar.DAY_OF_MONTH)
    val month = calendar.get(Calendar.MONTH) + 1 // Calendar.MONTH is 0-based
    val year = calendar.get(Calendar.YEAR)

    val dayNumber = jdFromDate(day, month, year)
    val timeZoneOffset = timeZone.getOffset(date.time) / 3600000 // Convert to hours

    val (lunarYear, lunarMonth, lunarDay) = calculateLunarDate(
      dayNumber,
      timeZoneOffset,
      calendar,
      year
    )
    return LunarDate(lunarDay, lunarMonth, lunarYear)
  }

  // MARK: - Private Lunar Calendar Methods (ported from iOS)

  private fun jdFromDate(day: Int, month: Int, year: Int): Int {
    val a = (14 - month) / 12
    val y = year + 4800 - a
    val m = month + 12 * a - 3
    val jd = day + (153 * m + 2) / 5 + 365 * y + y / 4 - y / 100 + y / 400 - DAY_CONSTANT
    return if (jd < DAY_THRESHOLD) {
      day + (153 * m + 2) / 5 + 365 * y + y / 4 - DAY_CONSTANT_OLD
    } else {
      jd
    }
  }

  private fun getNewMoonDay(k: Int, timeZone: Int): Int {
    val T = k.toDouble() / 1236.85
    val T2 = T * T
    val T3 = T2 * T
    val dr = PI / 180
    val Jd1 = 2415020.75933 + LUNAR_MONTH_DAYS * k + 0.0001178 * T2 - 0.000000155 * T3 +
      0.00033 * sin((166.56 + 132.87 * T - 0.009173 * T2) * dr)

    val M = 359.2242 + 29.10535608 * k - 0.0000333 * T2 - 0.00000347 * T3
    val Mpr = 306.0253 + 385.81691806 * k + 0.0107306 * T2 + 0.00001236 * T3
    val F = 21.2964 + 390.67050646 * k - 0.0016528 * T2 - 0.00000239 * T3

    var C1 = (0.1734 - 0.000393 * T) * sin(dr * M)
    C1 += 0.0021 * sin(2 * dr * M)
    C1 -= 0.4068 * sin(dr * Mpr)
    C1 += 0.0161 * sin(2 * dr * Mpr)
    C1 -= 0.0004 * sin(3 * dr * Mpr)
    C1 += 0.0104 * sin(2 * dr * F)
    C1 -= 0.0051 * sin(dr * (M + Mpr))
    C1 -= 0.0074 * sin(dr * (M - Mpr))
    C1 += 0.0004 * sin(dr * (2 * F + M))
    C1 -= 0.0004 * sin(dr * (2 * F - M))
    C1 -= 0.0006 * sin(dr * (2 * F + Mpr))
    C1 += 0.0010 * sin(dr * (2 * F - Mpr))
    C1 += 0.0005 * sin(dr * (2 * Mpr + M))

    val deltaT = if (T < -11) {
      0.001 + 0.000839 * T + 0.0002261 * T2 - 0.00000845 * T3 - 0.000000081 * T * T3
    } else {
      -0.000278 + 0.000265 * T + 0.000262 * T2
    }

    val JdNew = Jd1 + C1 - deltaT
    return floor(JdNew + 0.5 + timeZone.toDouble() / 24).toInt()
  }

  private fun getSunLongitude(jdn: Int, timeZone: Int): Int {
    val T = (jdn.toDouble() - 2451545.5 - timeZone.toDouble() / 24) / 36525
    val T2 = T * T
    val dr = PI / 180
    val M = 357.52910 + 35999.05030 * T - 0.0001559 * T2 - 0.00000048 * T * T2
    val L0 = 280.46645 + 36000.76983 * T + 0.0003032 * T2

    var DL = (1.914600 - 0.004817 * T - 0.000014 * T2) * sin(dr * M)
    DL += (0.019993 - 0.000101 * T) * sin(dr * 2 * M)
    DL += 0.000290 * sin(dr * 3 * M)

    var L = (L0 + DL) * dr
    L -= 2 * PI * floor(L / (2 * PI))
    return floor(L / PI * 6).toInt()
  }

  private fun getLunarMonth11(year: Int, timeZone: Int, calendar: Calendar): Int {
    calendar.set(year, Calendar.DECEMBER, 31)
    val date = calendar.time
    calendar.time = date
    val d = calendar.get(Calendar.DAY_OF_MONTH)
    val m = calendar.get(Calendar.MONTH) + 1
    val y = calendar.get(Calendar.YEAR)

    val off = jdFromDate(d, m, y) - 2415021
    val k = floor(off.toDouble() / 29.530588853).toInt()
    var nm = getNewMoonDay(k, timeZone)
    if (getSunLongitude(nm, timeZone) >= 9) {
      nm = getNewMoonDay(k - 1, timeZone)
    }
    return nm
  }

  private fun getLeapMonthOffset(a11: Int, timeZone: Int): Int {
    val k = floor((a11.toDouble() - 2415021.076998695) / 29.530588853 + 0.5).toInt()
    var last = getSunLongitude(getNewMoonDay(k + 1, timeZone), timeZone)
    for (i in 2..14) {
      val arc = getSunLongitude(getNewMoonDay(k + i, timeZone), timeZone)
      if (arc == last) return i - 1
      last = arc
    }
    return 0
  }

  private fun calculateLunarDate(
    dayNumber: Int,
    timeZone: Int,
    calendar: Calendar,
    year: Int
  ): Triple<Int, Int, Int> {
    val k = floor((dayNumber.toDouble() - DAY_OFFSET) / LUNAR_MONTH_DAYS).toInt()
    var monthStart = getNewMoonDay(k + 1, timeZone)
    if (monthStart > dayNumber) {
      monthStart = getNewMoonDay(k, timeZone)
    }

    var a11 = getLunarMonth11(year, timeZone, calendar)
    var b11 = getLunarMonth11(year + 1, timeZone, calendar)
    var lunarYear = year + 1

    if (a11 >= monthStart) {
      lunarYear = year
      a11 = getLunarMonth11(year - 1, timeZone, calendar)
      b11 = getLunarMonth11(year, timeZone, calendar)
    }

    val lunarDay = dayNumber - monthStart + 1
    val diff = floor((monthStart - a11).toDouble() / 29).toInt()
    var lunarMonth = diff + 11

    if (b11 - a11 > 365) {
      val leapMonth = getLeapMonthOffset(a11, timeZone)
      if (diff >= leapMonth) {
        lunarMonth -= 1
      }
    }

    if (lunarMonth > 12) {
      lunarMonth -= 12
    }
    if (lunarMonth >= 11 && diff < 4) {
      lunarYear -= 1
    }

    return Triple(lunarYear, lunarMonth, lunarDay)
  }
}
