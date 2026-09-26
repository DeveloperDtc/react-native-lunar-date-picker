package com.margelo.nitro.lunardatepicker.coordinators

import android.util.Log
import androidx.fragment.app.FragmentActivity
import com.facebook.react.bridge.UiThreadUtil
import com.margelo.nitro.NitroModules
import com.margelo.nitro.lunardatepicker.LDP_ConfigParams
import com.margelo.nitro.lunardatepicker.LDP_PresentParams
import com.margelo.nitro.lunardatepicker.constants.DataConstants
import com.margelo.nitro.lunardatepicker.exceptions.LunarDatePickerException
import com.margelo.nitro.lunardatepicker.models.PickerConfig
import com.margelo.nitro.lunardatepicker.services.ConfigurationBuilder
import com.margelo.nitro.lunardatepicker.services.PickerTimeZoneResolver
import com.margelo.nitro.lunardatepicker.ui.fragments.LunarDatePickerFragment
import com.margelo.nitro.lunardatepicker.utils.DateConverter
import com.margelo.nitro.lunardatepicker.LDP_NativeAssetSource
import java.time.ZoneId

data class PickerPresentationContext(
  val config: PickerConfig,
  val timeZone: ZoneId
)

class LunarDatePickerCoordinator(
  private val configurationBuilder: ConfigurationBuilder = ConfigurationBuilder(),
  private val dateConverter: DateConverter = DateConverter(),
  private val timeZoneResolver: PickerTimeZoneResolver = PickerTimeZoneResolver()
) {

  companion object {
    private const val TAG = DataConstants.LogTags.COORDINATOR
  }

  private var globalConfig: LDP_ConfigParams? = null
  private var currentFragment: LunarDatePickerFragment? = null

  fun cleanup() {
    currentFragment?.let { fragment ->
      if (fragment.isAdded && !fragment.isDetached) {
        fragment.dismiss()
      }
    }
    currentFragment = null
  }

  fun configure(config: LDP_ConfigParams) {
    this.globalConfig = config
    Log.d(TAG, "Global configuration applied")
  }

  fun resolveConfiguredTimeZone(): ZoneId {
    return timeZoneResolver.resolve(globalConfig?.timeZoneOffset)
  }

  fun createPresentationContext(params: LDP_PresentParams): PickerPresentationContext {
    val configSnapshot = globalConfig
    val timeZone = timeZoneResolver.resolve(configSnapshot?.timeZoneOffset)
    return PickerPresentationContext(
      config = configurationBuilder.buildPickerConfig(params, configSnapshot, timeZone),
      timeZone = timeZone
    )
  }

  suspend fun present(
    params: LDP_PresentParams,
    context: PickerPresentationContext,
    imageLoader: ((LDP_NativeAssetSource?, (android.graphics.Bitmap?) -> Unit) -> Unit)? = null
  ) {
    try {
      val activity = getCurrentActivity()
        ?: throw LunarDatePickerException.NoContextAvailable("No FragmentActivity available for presentation. Make sure your Activity extends FragmentActivity.")

      UiThreadUtil.runOnUiThread {
        presentRangePicker(activity, params, context, imageLoader)
      }

    } catch (e: Exception) {
      Log.e(TAG, "Failed to present date picker", e)
      when (e) {
        is LunarDatePickerException -> throw e
        else -> throw LunarDatePickerException.PresentationFailed("Presentation failed: ${e.message}")
      }
    }
  }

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

  private fun presentRangePicker(
    activity: FragmentActivity,
    params: LDP_PresentParams,
    context: PickerPresentationContext,
    imageLoader: ((LDP_NativeAssetSource?, (android.graphics.Bitmap?) -> Unit) -> Unit)? = null
  ) {
    try {
      val pickerFragment = LunarDatePickerFragment.newInstance(
        config = context.config,
        minimumDate = params.minimumDate?.let { dateConverter.dateFromString(it) },
        maximumDate = params.maximumDate?.let { dateConverter.dateFromString(it) },
        initialValue = params.initialValue,
        onResult = { result ->
          currentFragment = null
          params.onDone(result)
        }
      ).apply {
        this.imageLoader = imageLoader
        this.presentationTimeZone = context.timeZone
      }

      currentFragment = pickerFragment
      pickerFragment.show(activity.supportFragmentManager, "LunarDatePickerRange")

    } catch (e: Exception) {
      Log.e(TAG, "Failed to present range picker", e)
      throw LunarDatePickerException.PresentationFailed("Failed to present range picker: ${e.message}")
    }
  }
}
