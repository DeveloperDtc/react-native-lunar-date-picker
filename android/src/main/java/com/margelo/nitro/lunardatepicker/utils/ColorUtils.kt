package com.margelo.nitro.lunardatepicker.utils

import android.graphics.Color
import com.margelo.nitro.lunardatepicker.exceptions.*
import androidx.core.graphics.toColorInt

/**
 * Utility class for color operations
 */
object ColorUtils {

  /**
   * Converts a hex color string to an Android color integer
   * @param hex Hex color string (e.g., "#FF0000" or "#FFFF0000")
   * @return Android color integer
   * @throws LunarDatePickerException.ThemeError if the hex string is invalid
   */
  fun colorFromHex(hex: String): Int {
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

}
