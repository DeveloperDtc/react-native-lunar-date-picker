package com.margelo.nitro.lunardatepicker.utils

import android.util.Log
import com.margelo.nitro.lunardatepicker.constants.DataConstants

object MemoryOptimizer {

  private const val TAG = DataConstants.LogTags.MAIN

  fun preloadObjectPools() {
    try {
      val gradientPool = ObjectPoolManager.gradientDrawablePool
      repeat(10) {
        val drawable = gradientPool.acquire()
        gradientPool.release(drawable)
      }

      val lunarPool = ObjectPoolManager.lunarDatePool
      repeat(20) {
        val lunarDate = lunarPool.acquire()
        lunarPool.release(lunarDate)
      }

      DimensionUtils.precomputeCommonDimensions()

      Log.i(TAG, "Object pools and dimensions preloaded successfully")
    } catch (e: Exception) {
      Log.e(TAG, "Failed to preload object pools", e)
    }
  }
}
