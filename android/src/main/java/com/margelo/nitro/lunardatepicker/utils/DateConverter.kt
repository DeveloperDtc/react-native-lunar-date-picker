package com.margelo.nitro.lunardatepicker.utils

import android.util.LruCache
import com.margelo.nitro.lunardatepicker.LDP_Range
import java.time.LocalDate
import java.time.ZoneId

/** Cache and persistence boundary around the platform-independent calculator. */
class DateConverter {
  private val inMemoryCache = LruCache<String, LunarDate>(1000)
  private val persistentCache = LunarPersistentCache.getInstance()

  fun dateFromString(dateString: String): LocalDate? = CalendarDateCodec.dateFromString(dateString)

  fun stringFromDate(date: LocalDate): String = CalendarDateCodec.stringFromDate(date)

  fun rangeFromDates(fromDate: LocalDate, toDate: LocalDate): LDP_Range {
    return LDP_Range(
      from = stringFromDate(fromDate),
      to = stringFromDate(toDate)
    )
  }

  fun getVietnameseLunarDate(date: LocalDate, timeZone: ZoneId): LunarDate {
    val cacheKey = "v2_${date.toEpochDay()}_${timeZone.id}"
    inMemoryCache.get(cacheKey)?.let { return it }

    persistentCache.get(cacheKey)?.let { value ->
      val parts = value.split('|').map(String::toInt)
      val lunarDate = LunarDate(day = parts[0], month = parts[1], year = parts[2])
      inMemoryCache.put(cacheKey, lunarDate)
      return lunarDate
    }

    val offsetHours = timeZone.rules.getOffset(date.atStartOfDay()).totalSeconds / 3600.0
    val result = LunarCalculator.calculate(
      day = date.dayOfMonth,
      month = date.monthValue,
      year = date.year,
      timeZoneOffsetHours = offsetHours
    )
    inMemoryCache.put(cacheKey, result)
    persistentCache.set(cacheKey, "${result.day}|${result.month}|${result.year}")
    return result
  }

  fun preloadLunarDateCache(startDate: LocalDate, endDate: LocalDate, timeZone: ZoneId) {
    var currentDate = startDate
    while (!currentDate.isAfter(endDate)) {
      getVietnameseLunarDate(currentDate, timeZone)
      currentDate = currentDate.plusDays(1)
    }
  }
}
