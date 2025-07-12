package com.margelo.nitro.lunardatepicker.repositories

import android.util.Log
import com.margelo.nitro.lunardatepicker.constants.DataConstants
import com.margelo.nitro.lunardatepicker.LDP_PriceData
import java.time.YearMonth

/**
 * Repository for managing price data with optimized updates
 */
class PriceRepository {
    
    private var pricesByDate: MutableMap<String, LDP_PriceData> = mutableMapOf()
    private var shouldShowPrices: Boolean = false
    
    /**
     * Updates prices for a specific month
     * @param month Month in format "YYYY-MM"
     * @param prices List of price data
     */
    fun updatePricesForMonth(month: String, prices: List<LDP_PriceData>) {
        // Remove existing prices for this month
        pricesByDate.entries.removeAll { it.key.startsWith(month) }
        
        // Add new prices
        prices.forEach { priceData ->
            pricesByDate[priceData.date] = priceData
        }
        
        shouldShowPrices = true
        
        Log.d(DataConstants.LogTags.FRAGMENT, "Updated ${prices.size} prices for month $month")
    }
    
    /**
     * Gets all prices as immutable map
     */
    fun getAllPrices(): Map<String, LDP_PriceData> = pricesByDate.toMap()
    
    /**
     * Gets price for a specific date
     * @param dateKey Date in format "YYYY-MM-DD"
     */
    fun getPriceForDate(dateKey: String): LDP_PriceData? = pricesByDate[dateKey]
    
    /**
     * Checks if prices should be shown
     */
    fun shouldShowPrices(): Boolean = shouldShowPrices
    
    /**
     * Clears all price data
     */
    fun clearPrices() {
        pricesByDate.clear()
        shouldShowPrices = false
    }
    
    /**
     * Gets price statistics for a month
     */
    fun getMonthPriceStats(month: String): PriceStats? {
        val monthPrices = pricesByDate
            .filter { it.key.startsWith(month) }
            .values
            .toList()
        
        if (monthPrices.isEmpty()) return null
        
        val prices = monthPrices.map { it.price }
        return PriceStats(
            count = monthPrices.size,
            minPrice = prices.minOrNull() ?: 0.0,
            maxPrice = prices.maxOrNull() ?: 0.0,
            avgPrice = prices.average(),
            cheapestCount = monthPrices.count { it.isCheapest == true }
        )
    }
    
    /**
     * Data class for price statistics
     */
    data class PriceStats(
        val count: Int,
        val minPrice: Double,
        val maxPrice: Double,
        val avgPrice: Double,
        val cheapestCount: Int
    )
} 