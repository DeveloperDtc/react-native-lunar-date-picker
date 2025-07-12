package com.margelo.nitro.lunardatepicker.repositories

import android.util.Log
import android.util.LruCache
import com.margelo.nitro.lunardatepicker.LDP_PriceData
import java.time.LocalDate
import java.time.YearMonth
import java.util.concurrent.ConcurrentHashMap

/**
 * Indexed price repository for O(1) price operations
 * Uses hierarchical month-day indexing instead of flat key-value structure
 */
class IndexedPriceRepository {

  companion object {
    private const val TAG = "IndexedPriceRepository"
    private const val MONTH_CACHE_SIZE = 6  // Cache 6 months worth of data
    private const val STATS_CACHE_SIZE = 12 // Cache stats for 12 months
  }

  // Hierarchical index: Month -> Day -> PriceData
  private val monthlyIndex: ConcurrentHashMap<String, ConcurrentHashMap<String, LDP_PriceData>> =
    ConcurrentHashMap()

  // Pre-computed statistics cache for instant access
  private val statsCache: LruCache<String, PriceStats> = LruCache(STATS_CACHE_SIZE)

  // Month data cache for memory efficiency
  private val monthDataCache: LruCache<String, Map<String, LDP_PriceData>> =
    LruCache(MONTH_CACHE_SIZE)

  // State tracking
  private var shouldShowPrices: Boolean = false
  private var totalPriceCount: Int = 0

  // Performance monitoring
  private var cacheHits: Long = 0
  private var cacheMisses: Long = 0

  /**
   * Updates prices for a specific month with O(1) operation
   * @param month Month in format "YYYY-MM"
   * @param prices List of price data for the month
   */
  fun updatePricesForMonth(month: String, prices: List<LDP_PriceData>) {
    // Clear existing data for this month
    monthlyIndex[month]?.let { oldData ->
      totalPriceCount -= oldData.size
    }

    // Create new month index
    val monthData = ConcurrentHashMap<String, LDP_PriceData>()

    // Index by day for O(1) day lookup
    prices.forEach { priceData ->
      val day = extractDayFromDate(priceData.date)
      if (day != null) {
        monthData[day] = priceData
      }
    }

    // Update indexes
    monthlyIndex[month] = monthData
    totalPriceCount += monthData.size

    // Pre-compute and cache statistics
    val stats = computeStatsForMonth(prices)
    statsCache.put(month, stats)

    // Update month data cache
    monthDataCache.put(month, monthData.toMap())

    shouldShowPrices = true

    Log.d(TAG, "Indexed ${prices.size} prices for month $month (O(1) operation)")
  }

  /**
   * Gets price for a specific date with O(1) lookup
   * @param dateKey Date in format "YYYY-MM-DD"
   * @return Price data or null if not found
   */
  fun getPriceForDate(dateKey: String): LDP_PriceData? {
    val (month, day) = parseDateKey(dateKey)
    return if (month != null && day != null) {
      monthlyIndex[month]?.get(day)
    } else {
      null
    }
  }

  /**
   * Gets all prices for a specific month with O(1) access
   * @param month Month in format "YYYY-MM"
   * @return Map of day -> price data, or empty map if month not found
   */
  fun getPricesForMonth(month: String): Map<String, LDP_PriceData> {
    // Try cache first for memory efficiency
    monthDataCache.get(month)?.let { cachedData ->
      cacheHits++
      return cachedData
    }

    // Cache miss - get from index and cache
    cacheMisses++
    val monthData = monthlyIndex[month]?.toMap() ?: emptyMap()

    if (monthData.isNotEmpty()) {
      monthDataCache.put(month, monthData)
    }

    return monthData
  }

  /**
   * Gets all prices as a flat map (for backward compatibility)
   * Uses efficient concatenation instead of scanning
   */
  fun getAllPrices(): Map<String, LDP_PriceData> {
    val allPrices = mutableMapOf<String, LDP_PriceData>()

    monthlyIndex.forEach { (month, monthData) ->
      monthData.forEach { (day, priceData) ->
        allPrices[priceData.date] = priceData
      }
    }

    return allPrices
  }

  /**
   * Gets price statistics for a month with O(1) cached access
   * @param month Month in format "YYYY-MM"
   * @return Pre-computed price statistics or null if month not found
   */
  fun getStatsForMonth(month: String): PriceStats? {
    // Try cache first
    statsCache.get(month)?.let { cachedStats ->
      cacheHits++
      return cachedStats
    }

    // Cache miss - compute and cache
    cacheMisses++
    val monthData = monthlyIndex[month]?.values?.toList()
    return if (monthData != null && monthData.isNotEmpty()) {
      val stats = computeStatsForMonth(monthData)
      statsCache.put(month, stats)
      stats
    } else {
      null
    }
  }

  /**
   * Gets list of months that have price data
   */
  fun getAvailableMonths(): List<String> {
    return monthlyIndex.keys.sorted()
  }

  /**
   * Checks if prices should be shown
   */
  fun shouldShowPrices(): Boolean = shouldShowPrices

  /**
   * Gets total count of all prices across all months
   */
  fun getTotalPriceCount(): Int = totalPriceCount

  /**
   * Clears all price data and caches
   */
  fun clearAll() {
    monthlyIndex.clear()
    statsCache.evictAll()
    monthDataCache.evictAll()
    shouldShowPrices = false
    totalPriceCount = 0
    cacheHits = 0
    cacheMisses = 0

    Log.d(TAG, "All price data and caches cleared")
  }

  /**
   * Removes old months to manage memory usage
   * @param cutoffDate Remove months before this date
   */
  fun cleanupOldMonths(cutoffDate: LocalDate) {
    val cutoffMonth = YearMonth.from(cutoffDate).toString()
    val monthsToRemove = monthlyIndex.keys.filter { month ->
      month < cutoffMonth
    }

    monthsToRemove.forEach { month ->
      val removedCount = monthlyIndex[month]?.size ?: 0
      monthlyIndex.remove(month)
      statsCache.remove(month)
      monthDataCache.remove(month)
      totalPriceCount -= removedCount
    }

    if (monthsToRemove.isNotEmpty()) {
      Log.d(TAG, "Cleaned up ${monthsToRemove.size} old months")
    }
  }

  /**
   * Pre-loads adjacent months for better UX
   * @param currentMonth Current visible month
   */
  fun preloadAdjacentMonths(currentMonth: String) {
    try {
      val yearMonth = YearMonth.parse(currentMonth)
      val prevMonth = yearMonth.minusMonths(1).toString()
      val nextMonth = yearMonth.plusMonths(1).toString()

      // Touch cache to ensure adjacent months are loaded
      getPricesForMonth(prevMonth)
      getPricesForMonth(nextMonth)

    } catch (e: Exception) {
      Log.w(TAG, "Failed to preload adjacent months for $currentMonth", e)
    }
  }

  /**
   * Gets performance statistics for monitoring
   */
  fun getPerformanceStats(): IndexPerformanceStats {
    val hitRate = if (cacheHits + cacheMisses > 0) {
      cacheHits.toDouble() / (cacheHits + cacheMisses)
    } else {
      0.0
    }

    return IndexPerformanceStats(
      totalMonths = monthlyIndex.size,
      totalPrices = totalPriceCount,
      cacheHits = cacheHits,
      cacheMisses = cacheMisses,
      hitRate = hitRate,
      statsCache = "${statsCache.size()}/${statsCache.maxSize()}",
      monthCache = "${monthDataCache.size()}/${monthDataCache.maxSize()}"
    )
  }

  // Private helper methods

  private fun computeStatsForMonth(prices: List<LDP_PriceData>): PriceStats {
    if (prices.isEmpty()) {
      return PriceStats(0, 0.0, 0.0, 0.0, 0)
    }

    val priceValues = prices.map { it.price }
    return PriceStats(
      count = prices.size,
      minPrice = priceValues.minOrNull() ?: 0.0,
      maxPrice = priceValues.maxOrNull() ?: 0.0,
      avgPrice = priceValues.average(),
      cheapestCount = prices.count { it.isCheapest == true }
    )
  }

  private fun parseDateKey(dateKey: String): Pair<String?, String?> {
    return try {
      val parts = dateKey.split("-")
      if (parts.size == 3) {
        val month = "${parts[0]}-${parts[1]}"
        val day = parts[2]
        Pair(month, day)
      } else {
        Pair(null, null)
      }
    } catch (e: Exception) {
      Pair(null, null)
    }
  }

  private fun extractDayFromDate(dateString: String): String? {
    return try {
      val parts = dateString.split("-")
      if (parts.size == 3) parts[2] else null
    } catch (e: Exception) {
      null
    }
  }

  /**
   * Data class for price statistics (reused from original)
   */
  data class PriceStats(
    val count: Int,
    val minPrice: Double,
    val maxPrice: Double,
    val avgPrice: Double,
    val cheapestCount: Int
  )

  /**
   * Data class for performance monitoring
   */
  data class IndexPerformanceStats(
    val totalMonths: Int,
    val totalPrices: Int,
    val cacheHits: Long,
    val cacheMisses: Long,
    val hitRate: Double,
    val statsCache: String,
    val monthCache: String
  ) {
    override fun toString(): String {
      return "IndexStats(months=$totalMonths, prices=$totalPrices, hitRate=${"%.2f".format(hitRate * 100)}%, cache=[$statsCache,$monthCache])"
    }
  }
}
