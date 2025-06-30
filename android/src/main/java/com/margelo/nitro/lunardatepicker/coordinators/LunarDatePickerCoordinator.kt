package com.margelo.nitro.lunardatepicker.coordinators

import com.margelo.nitro.lunardatepicker.*
import com.margelo.nitro.lunardatepicker.models.*
import com.margelo.nitro.lunardatepicker.services.*
import com.margelo.nitro.lunardatepicker.utils.*
import com.margelo.nitro.lunardatepicker.exceptions.*

import android.util.Log
import com.facebook.react.bridge.UiThreadUtil
import com.margelo.nitro.NitroModules
import androidx.fragment.app.FragmentActivity

/**
 * Coordinator responsible for managing the lunar date picker presentation flow
 */
class LunarDatePickerCoordinator(
  private val configurationBuilder: ConfigurationBuilder = ConfigurationBuilder(),
  private val dateConverter: DateConverter = DateConverter()
) {

  companion object {
    private const val TAG = "LunarDatePickerCoordinator"
  }

  // MARK: - Properties
  private var globalConfig: LDP_ConfigParams? = null
  // Use weak reference to prevent memory leaks
  private var currentFragment: LunarDatePickerFragment? = null
  private var pendingPrices: List<LDP_PriceData>? = null

  // Store the onMonthVisible callback with weak reference
  private var onMonthVisibleCallback: ((String) -> Unit)? = null

  // MARK: - Public Methods

  /**
   * Cleanup method to clear all references and prevent memory leaks
   */
  fun cleanup() {
    onMonthVisibleCallback = null
    currentFragment?.let { fragment ->
      if (fragment.isAdded && !fragment.isDetached) {
        fragment.dismiss()
      }
    }
    currentFragment = null
    pendingPrices = null
  }

  /**
   * Configures the global settings for the date picker
   * @param config Global configuration parameters
   */
  fun configure(config: LDP_ConfigParams) {
    this.globalConfig = config
    Log.d(TAG, "Global configuration applied")
  }

  /**
   * Updates prices for the currently active date picker
   * @param params Price update parameters with mode and data
   */
  fun updatePrices(params: LDP_PriceUpdateParams) {
    when (params.mode) {
      LDP_UpdateMode.REPLACE -> {
        // Full replace mode (backward compatibility)
        val prices = params.allPrices?.toList() ?: emptyList()
        pendingPrices = prices
        currentFragment?.updatePrices(prices)
      }

      LDP_UpdateMode.MERGE -> {
        // Partial merge mode
        params.monthData?.let { monthData ->
          currentFragment?.updatePricesPartial(monthData) ?: run {
            // Store for later if fragment not ready
            pendingPrices = monthData.prices.toList()
          }
        }
      }
    }
  }

  /**
   * Called when a month becomes visible in the calendar
   * @param month Month in format "YYYY-MM"
   */
  fun notifyMonthVisible(month: String) {
    onMonthVisibleCallback?.invoke(month)
  }

  /**
   * Presents the date picker with the specified parameters
   * @param params Presentation parameters
   * @throws LunarDatePickerException if the presentation fails
   */
  suspend fun present(params: LDP_PresentParams) {
    try {
      val activity = getCurrentActivity()
        ?: throw LunarDatePickerException.NoContextAvailable("No FragmentActivity available for presentation. Make sure your Activity extends FragmentActivity.")

      val pickerConfig = configurationBuilder.buildPickerConfig(params, globalConfig)

      // Ensure we're on the UI thread
      UiThreadUtil.runOnUiThread {
        when (params.mode) {
          LDP_PickerMode.RANGE -> presentRangePicker(activity, params, pickerConfig)
          LDP_PickerMode.SINGLE -> presentSinglePicker(activity, params, pickerConfig)
        }
      }

    } catch (e: Exception) {
      Log.e(TAG, "Failed to present date picker", e)
      when (e) {
        is LunarDatePickerException -> throw e
        else -> throw LunarDatePickerException.PresentationFailed("Presentation failed: ${e.message}")
      }
    }
  }

  // MARK: - Private Methods

  /**
   * Gets the current activity using NitroModules (recommended way)
   * @return Current FragmentActivity or null if not available
   */
  private fun getCurrentActivity(): FragmentActivity? {
    return try {
      val context = NitroModules.applicationContext ?: return null
      val currentActivity = context.currentActivity
      currentActivity as? FragmentActivity
    } catch (e: Exception) {
      Log.w(TAG, "Failed to get current activity from NitroModules", e)
      null
    }
  }

  /**
   * Presents a range date picker
   * @param activity FragmentActivity to present on
   * @param params Presentation parameters
   * @param config Picker configuration
   */
  private fun presentRangePicker(
    activity: FragmentActivity,
    params: LDP_PresentParams,
    config: PickerConfig
  ) {
    try {
      // Store the onMonthVisible callback
      onMonthVisibleCallback = params.onMonthVisible

      // Get timezone from config, fallback to system default
      val timeZone = config.calendar.timeZone

      val pickerFragment = LunarDatePickerFragment.newInstance(
        config = config,
        mode = LDP_PickerMode.RANGE,
        minimumDate = params.minimumDate?.let { dateConverter.dateFromString(it, timeZone) },
        maximumDate = params.maximumDate?.let { dateConverter.dateFromString(it, timeZone) },
        initialValue = params.initialValue,
        onResult = { result ->
          currentFragment = null
          onMonthVisibleCallback = null
          params.onDone(result)
        },
        onMonthVisible = if (params.onMonthVisible != null) { month ->
          notifyMonthVisible(month)
        } else null,
        onSelectFromDate = params.onSelectFromDate
      )

      currentFragment = pickerFragment
      pickerFragment.show(activity.supportFragmentManager, "LunarDatePickerRange")

      // Handle price initialization based on params
      if (params.prices != null) {
        // Explicit prices provided in params - use them and clear pending
        pickerFragment.updatePrices(params.prices.toList())
        pendingPrices = null
      } else {
        // No prices in params - clear pending prices and force "no prices" mode
        pendingPrices = null
        // Force empty prices to ensure UI shows no prices
        pickerFragment.updatePrices(emptyList(), showPrices = false)
      }

    } catch (e: Exception) {
      Log.e(TAG, "Failed to present range picker", e)
      throw LunarDatePickerException.PresentationFailed("Failed to present range picker: ${e.message}")
    }
  }

  /**
   * Presents a single date picker
   * @param activity FragmentActivity to present on
   * @param params Presentation parameters
   * @param config Picker configuration
   */
  private fun presentSinglePicker(
    activity: FragmentActivity,
    params: LDP_PresentParams,
    config: PickerConfig
  ) {
    try {
      // Store the onMonthVisible callback
      onMonthVisibleCallback = params.onMonthVisible

      // Get timezone from config, fallback to system default
      val timeZone = config.calendar.timeZone

      val pickerFragment = LunarDatePickerFragment.newInstance(
        config = config,
        mode = LDP_PickerMode.SINGLE,
        minimumDate = params.minimumDate?.let { dateConverter.dateFromString(it, timeZone) },
        maximumDate = params.maximumDate?.let { dateConverter.dateFromString(it, timeZone) },
        initialValue = params.initialValue,
        onResult = { result ->
          currentFragment = null
          onMonthVisibleCallback = null
          params.onDone(result)
        },
        onMonthVisible = if (params.onMonthVisible != null) { month ->
          notifyMonthVisible(month)
        } else null,
        onSelectFromDate = params.onSelectFromDate
      )

      currentFragment = pickerFragment
      pickerFragment.show(activity.supportFragmentManager, "LunarDatePickerSingle")

      // Handle price initialization based on params
      if (params.prices != null) {
        // Explicit prices provided in params - use them and clear pending
        pickerFragment.updatePrices(params.prices.toList())
        pendingPrices = null
      } else {
        // No prices in params - clear pending prices and force "no prices" mode
        pendingPrices = null
        // Force empty prices to ensure UI shows no prices
        pickerFragment.updatePrices(emptyList(), showPrices = false)
      }

    } catch (e: Exception) {
      Log.e(TAG, "Failed to present single picker", e)
      throw LunarDatePickerException.PresentationFailed("Failed to present single picker: ${e.message}")
    }
  }
}
