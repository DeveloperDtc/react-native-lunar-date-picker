package com.lunardatepicker.utils

import java.util.*
import kotlin.math.PI
import kotlin.math.sin

data class LunarDate(val day: Int, val month: Int, val year: Int)

fun jdFromDate(day: Int, month: Int, year: Int): Int {
    val a = kotlin.math.floor(((14 - month) / 12).toDouble()).toInt()
    val y = year + 4800 - a
    val m = month + 12 * a - 3

    var jd = day + ((153 * m + 2) / 5) + 365 * y + y / 4 - y / 100 + y / 400 - 32045
    if (jd < 2299161) {
        jd = day + ((153 * m + 2) / 5) + 365 * y + y / 4 - 32083
    }
    return jd
}

fun getNewMoonDay(k: Int, timeZone: Int): Int {
    val T: Double = k / 1236.85 // Time in Julian centuries from 1900 January 0.5
    val T2: Double = T * T
    val T3: Double = T2 * T
    val dr: Double = PI / 180.0
    val expres1: Double = 29.53058868 * k.toDouble()
    var Jd1: Double = 2415020.75933 + expres1 + 0.0001178 * T2 - 0.000000155 * T3
    Jd1 += 0.00033 * sin((166.56 + 132.87 * T - 0.009173 * T2) * dr) // Mean new moon
    val M: Double =
        359.2242 + 29.10535608 * k.toDouble() - 0.0000333 * T2 - 0.00000347 * T3 // Sun's mean anomaly
    val Mpr: Double =
        306.0253 + 385.81691806 * k.toDouble() + 0.0107306 * T2 + 0.00001236 * T3 // Moon's mean anomaly
    val F =
        21.2964 + 390.67050646 * k.toDouble() - 0.0016528 * T2 - 0.00000239 * T3 // Moon's argument of latitude

    var C1: Double = (0.1734 - 0.000393 * T) * sin(M * dr) + 0.0021 * sin(2 * dr * M)
    C1 = C1 - 0.4068 * sin(Mpr * dr) + 0.0161 * sin(dr * 2 * Mpr)
    C1 -= 0.0004 * sin(dr * 3 * Mpr)
    C1 = C1 + 0.0104 * sin(dr * 2 * F) - 0.0051 * sin(dr * (M + Mpr))
    C1 = C1 - 0.0074 * sin(dr * (M - Mpr)) + 0.0004 * sin(dr * (2 * F + M))
    C1 = C1 - 0.0004 * sin(dr * (2 * F - M)) - 0.0006 * sin(dr * (2 * F + Mpr))
    C1 += 0.0010 * sin(dr * (2 * F - Mpr)) + 0.0005 * sin(dr * (2 * Mpr + M))
    var delta: Double = 0.0
    delta = if (T < -11) {
        0.001 + 0.000839 * T + 0.0002261 * T2 - 0.00000845 * T3 - 0.000000081 * T * T3
    } else {
        -0.000278 + 0.000265 * T + 0.000262 * T2
    }
    val JdNew = Jd1 + C1 - delta
    return kotlin.math.floor((JdNew + 0.5 + timeZone / 24.0)).toInt()
}

fun getSunLongitude(jdn: Int, timeZone: Int): Int {
    val T: Double =
        (jdn - 2451545.5 - timeZone / 24.0) / 36525.0 // Time in Julian centuries from 2000-01-01 12:00:00 GMT
    val T2 = T * T
    val dr = Math.PI / 180.0 // degree to radian
    val M: Double =
        357.52910 + 35999.05030 * T - 0.0001559 * T2 - 0.00000048 * T * T2 // mean anomaly, degree
    val L0 = 280.46645 + 36000.76983 * T + 0.0003032 * T2 // mean longitude, degree
    var DL = (1.914600 - 0.004817 * T - 0.000014 * T2) * sin(dr * M)
    DL += (0.019993 - 0.000101 * T) * sin(dr * 2 * M) + 0.000290 * sin(dr * 3 * M)
    var L = L0 + DL // true longitude, degree
    L *= dr
    L -= Math.PI * 2 * (L / (Math.PI * 2).toInt()) // Normalize to (0, 2*PI)
    return kotlin.math.floor((L / Math.PI * 6)).toInt()
}

fun getLunarMonth11(year: Int, timeZone: Int, solarCalendar: Calendar): Int {
    val comps = Calendar.getInstance()
    comps.set(year, Calendar.DECEMBER, 31) // December 31st of the given year

    val dayOfMonth = solarCalendar.get(Calendar.DAY_OF_MONTH)
    val month =
        solarCalendar.get(Calendar.MONTH) + 1 // Lưu ý rằng tháng trong Calendar là 0-based, nên bạn cần cộng thêm 1
    val year = solarCalendar.get(Calendar.YEAR)

    val off = jdFromDate(dayOfMonth, month, year) - 2415021


    val k = kotlin.math.floor((off.toDouble() / 29.530588853)).toInt()
    var nm = getNewMoonDay(k, timeZone)
    val sunLong = getSunLongitude(nm, timeZone) // sun longitude at local midnight
    if (sunLong >= 9) {
        nm = getNewMoonDay(k - 1, timeZone)
    }
    return nm
}


fun getLeapMonthOffset(a11: Int, timeZone: Int): Int {
    val k = kotlin.math.floor(((a11 - 2415021.076998695) / 29.530588853 + 0.5)).toInt()
    var last = 0
    var i = 1 // We start with the month following lunar month 11
    var arc = getSunLongitude(getNewMoonDay(k + 1, timeZone), timeZone)
    while (arc != last && i < 14) {
        last = arc
        i++
        arc = getSunLongitude(getNewMoonDay(k + i, timeZone), timeZone)
    }
    return i - 1
}

fun calculateLunarDate(
    dayNumber: Int,
    timeZone: Int,
    solarCalendar: Calendar,
    year: Int
): Triple<Int, Int, Int> {
    val k = kotlin.math.floor((dayNumber - 2415021.076998695) / 29.530588853).toInt()
    var monthStart = getNewMoonDay(k + 1, timeZone)
    if (monthStart > dayNumber) {
        monthStart = getNewMoonDay(k, timeZone)
    }

    var lunarYear = 0
    var a11 = getLunarMonth11(year, timeZone, solarCalendar)
    var b11 = a11
    if (a11 >= monthStart) {
        lunarYear = year
        a11 = getLunarMonth11(year - 1, timeZone, solarCalendar)
    } else {
        lunarYear = year + 1
        b11 = getLunarMonth11(year + 1, timeZone, solarCalendar)
    }

    val lunarDay = dayNumber - monthStart + 1
    val diff = kotlin.math.floor((monthStart.toDouble() - a11.toDouble()) / 29).toInt()
    var lunarMonth = diff + 11

    if (b11 - a11 > 365) {
        val leapMonthDiff = getLeapMonthOffset(a11, timeZone)
        if (diff >= leapMonthDiff) {
            lunarMonth = diff + 10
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

fun getVietnameseDate(dayOfMonth: Int, month: Int, year: Int): LunarDate {
    val timeZone = 7
    val dayNumber = jdFromDate(dayOfMonth, month, year)
    val (lunarYear, lunarMonth, lunarDay) = calculateLunarDate(
        dayNumber,
        timeZone,
        Calendar.getInstance(),
        year
    )

    return LunarDate(lunarDay, lunarMonth, lunarYear)
}
