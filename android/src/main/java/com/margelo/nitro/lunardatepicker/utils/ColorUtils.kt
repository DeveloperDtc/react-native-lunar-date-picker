package com.margelo.nitro.lunardatepicker.utils

import android.graphics.Color
import android.util.Log
import androidx.core.graphics.toColorInt
import com.margelo.nitro.lunardatepicker.exceptions.LunarDatePickerException
import com.margelo.nitro.lunardatepicker.services.ConfigurationCacheService

/**
 * Utility class for color operations with caching support
 */
object ColorUtils {

  private const val TAG = "ColorUtils"

  // Lazy initialization of cache service
  private val cacheService by lazy { ConfigurationCacheService() }

  /**
   * Converts a hex color string to an Android color integer with caching
   * @param hex Hex color string (e.g., "#FF0000" or "#FFFF0000")
   * @return Android color integer
   * @throws LunarDatePickerException.ThemeError if the hex string is invalid
   */
  fun colorFromHex(hex: String): Int {
    return try {
      cacheService.parseColor(hex)
    } catch (e: Exception) {
      Log.e(TAG, "Failed to parse color: $hex", e)
      throw LunarDatePickerException.ThemeError("Invalid hex color: $hex")
    }
  }

  /**
   * Converts a hex color string to an Android color integer without caching
   * @param hex Hex color string (e.g., "#FF0000" or "#FFFF0000")
   * @return Android color integer
   * @throws LunarDatePickerException.ThemeError if the hex string is invalid
   */
  fun colorFromHexDirect(hex: String): Int {
    return try {
      hex.toColorInt()
    } catch (_: IllegalArgumentException) {
      throw LunarDatePickerException.ThemeError("Invalid hex color: $hex")
    }
  }

  /**
   * Creates a color with adjusted alpha
   * @param color Base color
   * @param alpha Alpha value (0.0 to 1.0)
   * @return Color with adjusted alpha
   */
  fun colorWithAlpha(color: Int, alpha: Float): Int {
    val a = (alpha * 255).toInt().coerceIn(0, 255)
    return Color.argb(a, Color.red(color), Color.green(color), Color.blue(color))
  }

  /**
   * Gets color cache statistics for performance monitoring
   * @return Cache statistics or null if cache service is not available
   */
  fun getCacheStats(): String? {
    return try {
      val stats = cacheService.getCacheStats()
      "Color Cache: ${stats.getColorCacheHitRate() * 100}% hit rate, ${stats.colorCacheSize} cached"
    } catch (e: Exception) {
      Log.w(TAG, "Failed to get cache stats", e)
      null
    }
  }

  /**
   * Clears the color cache
   */
  fun clearCache() {
    try {
      cacheService.clearAllCaches()
      Log.d(TAG, "Color cache cleared")
    } catch (e: Exception) {
      Log.w(TAG, "Failed to clear cache", e)
    }
  }

}
