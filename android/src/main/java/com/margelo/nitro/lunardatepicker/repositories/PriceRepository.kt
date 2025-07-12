package com.margelo.nitro.lunardatepicker.repositories

import android.util.Log
import com.margelo.nitro.lunardatepicker.constants.DataConstants
import com.margelo.nitro.lunardatepicker.LDP_PriceData
import java.time.LocalDate
import java.time.YearMonth

/**
 * Repository for managing price data with optimized O(1) operations
 * Uses IndexedPriceRepository internally for superior performance
 */
class PriceRepository {
    
    companion object {
        private const val TAG = DataConstants.LogTags.FRAGMENT
    }
    
    // Use IndexedPriceRepository for O(1) operations instead of flat map
    private val indexedRepository = IndexedPriceRepository()
    
    // Cache for current month data to avoid repeated calls
    private var currentMonthCache: String? = null
    private var currentMonthData: Map<String, LDP_PriceData>? = null
    
    /**
     * Updates prices for a specific month with O(1) performance
     * @param month Month in format "YYYY-MM"
     * @param prices List of price data
     */
    fun updatePricesForMonth(month: String, prices: List<LDP_PriceData>) {
        // Use indexed repository for O(1) update instead of O(n) scan
        indexedRepository.updatePricesForMonth(month, prices)
        
        // Invalidate cache if updating current month
        if (month == currentMonthCache) {
            currentMonthCache = null
            currentMonthData = null
        }
        
        // Preload adjacent months for better UX
        indexedRepository.preloadAdjacentMonths(month)
        
        Log.d(TAG, "Updated ${prices.size} prices for month $month (O(1) indexed operation)")
    }
    
    /**
     * Gets all prices as immutable map (backward compatibility)
     * Optimized to avoid unnecessary data copying for single month access
     */
    fun getAllPrices(): Map<String, LDP_PriceData> {
        return indexedRepository.getAllPrices()
    }
    
    /**
     * Gets prices for a specific month with O(1) performance
     * @param month Month in format "YYYY-MM"
     * @return Map of date keys to price data
     */
    fun getPricesForMonth(month: String): Map<String, LDP_PriceData> {
        // Use cache for repeated access to same month
        if (month == currentMonthCache && currentMonthData != null) {
            return currentMonthData!!
        }
        
        // Get from indexed repository and cache
        val monthData = indexedRepository.getPricesForMonth(month)
        
        // Convert day-based keys to full date keys for backward compatibility
        val fullDateMap = mutableMapOf<String, LDP_PriceData>()
        monthData.forEach { (_, priceData) ->
            fullDateMap[priceData.date] = priceData
        }
        
        // Cache for repeated access
        currentMonthCache = month
        currentMonthData = fullDateMap
        
        return fullDateMap
    }
    
    /**
     * Gets price for a specific date with O(1) lookup
     * @param dateKey Date in format "YYYY-MM-DD"
     */
    fun getPriceForDate(dateKey: String): LDP_PriceData? {
        return indexedRepository.getPriceForDate(dateKey)
    }
    
    /**
     * Checks if prices should be shown
     */
    fun shouldShowPrices(): Boolean = indexedRepository.shouldShowPrices()
    
    /**
     * Clears all price data and caches
     */
    fun clearPrices() {
        indexedRepository.clearAll()
        currentMonthCache = null
        currentMonthData = null
    }
    
    /**
     * Gets price statistics for a month with O(1) cached performance
     * @param month Month in format "YYYY-MM"
     * @return Pre-computed price statistics
     */
    fun getMonthPriceStats(month: String): PriceStats? {
        // Use indexed repository's O(1) cached stats instead of O(n) computation
        return indexedRepository.getStatsForMonth(month)?.let { indexedStats ->
            // Convert to original PriceStats format for backward compatibility
            PriceStats(
                count = indexedStats.count,
                minPrice = indexedStats.minPrice,
                maxPrice = indexedStats.maxPrice,
                avgPrice = indexedStats.avgPrice,
                cheapestCount = indexedStats.cheapestCount
            )
        }
    }
    
    /**
     * Gets list of months that have price data
     * @return Sorted list of months in "YYYY-MM" format
     */
    fun getAvailableMonths(): List<String> {
        return indexedRepository.getAvailableMonths()
    }
    
    /**
     * Gets total count of all prices across all months
     * @return Total price count
     */
    fun getTotalPriceCount(): Int {
        return indexedRepository.getTotalPriceCount()
    }
    
    /**
     * Performs memory cleanup by removing old months
     * @param monthsToKeep Number of months to keep (default 6)
     */
    fun performMemoryCleanup(monthsToKeep: Int = 6) {
        val cutoffDate = LocalDate.now().minusMonths(monthsToKeep.toLong())
        indexedRepository.cleanupOldMonths(cutoffDate)
        
        // Clear month cache if it's old
        currentMonthCache?.let { cachedMonth ->
            try {
                val yearMonth = YearMonth.parse(cachedMonth)
                if (yearMonth.isBefore(YearMonth.from(cutoffDate))) {
                    currentMonthCache = null
                    currentMonthData = null
                }
            } catch (e: Exception) {
                // Clear cache on parse error
                currentMonthCache = null
                currentMonthData = null
            }
        }
    }
    
    /**
     * Gets performance statistics for monitoring
     * @return Performance stats including cache hit rates
     */
    fun getPerformanceStats(): RepositoryPerformanceStats {
        val indexStats = indexedRepository.getPerformanceStats()
        return RepositoryPerformanceStats(
            indexedStats = indexStats,
            currentMonthCached = currentMonthCache != null,
            currentMonthCacheKey = currentMonthCache
        )
    }
    
    /**
     * Data class for price statistics (backward compatibility)
     */
    data class PriceStats(
        val count: Int,
        val minPrice: Double,
        val maxPrice: Double,
        val avgPrice: Double,
        val cheapestCount: Int
    )
    
    /**
     * Data class for repository performance monitoring
     */
    data class RepositoryPerformanceStats(
        val indexedStats: IndexedPriceRepository.IndexPerformanceStats,
        val currentMonthCached: Boolean,
        val currentMonthCacheKey: String?
    ) {
        override fun toString(): String {
            return "RepoStats($indexedStats, monthCache=${if (currentMonthCached) currentMonthCacheKey else "none"})"
        }
    }
} 