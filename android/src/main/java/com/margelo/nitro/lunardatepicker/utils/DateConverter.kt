package com.margelo.nitro.lunardatepicker.utils

import android.util.LruCache
import com.margelo.nitro.lunardatepicker.LDP_Range
import java.time.LocalDate
import java.time.ZoneId
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive

/** Cache and persistence boundary around the platform-independent calculator. */
class DateConverter {
  companion object {
    private val lunarMonthSpanCache = LunarMonthSpanCache()

    internal fun calculateWithMonthSpanCache(
      date: LocalDate,
      timeZone: ZoneId,
      cache: LunarMonthSpanCache = lunarMonthSpanCache
    ): LunarDate {
      val offsetSeconds = date.atStartOfDay(timeZone).offset.totalSeconds
      return cache.getOrCalculate(date, timeZone, offsetSeconds) {
        LunarCalculator.calculate(date, offsetSeconds / 3600.0)
      }
    }
  }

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

    val result = calculateWithMonthSpanCache(date, timeZone)
    inMemoryCache.put(cacheKey, result)
    persistentCache.set(cacheKey, "${result.day}|${result.month}|${result.year}")
    return result
  }

  suspend fun preloadLunarDateCache(startDate: LocalDate, endDate: LocalDate, timeZone: ZoneId) {
    var currentDate = startDate
    while (!currentDate.isAfter(endDate)) {
      currentCoroutineContext().ensureActive()
      getVietnameseLunarDate(currentDate, timeZone)
      currentDate = currentDate.plusDays(1)
    }
  }
}
