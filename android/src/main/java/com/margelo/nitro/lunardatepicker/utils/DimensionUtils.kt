package com.margelo.nitro.lunardatepicker.utils

import android.content.res.Resources

object DimensionUtils {

  /**
   * Convert dp to px using system density (global)
   */
  fun dpToPx(dp: Int): Int {
    return (dp * Resources.getSystem().displayMetrics.density).toInt()
  }

  /**
   * Convert dp to px using provided density
   */
  fun dpToPx(dp: Int, density: Float): Int {
    return (dp * density).toInt()
  }

  /**
   * Convert dp to px using system density (global) - Float version
   */
  fun dpToPx(dp: Float): Int {
    return (dp * Resources.getSystem().displayMetrics.density).toInt()
  }

  /**
   * Convert dp to px using provided density - Float version
   */
  fun dpToPx(dp: Float, density: Float): Int {
    return (dp * density).toInt()
  }

  /**
   * Get system density
   */
  fun getDensity(): Float {
    return Resources.getSystem().displayMetrics.density
  }
}
