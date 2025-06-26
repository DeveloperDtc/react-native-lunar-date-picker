package com.margelo.nitro.lunardatepicker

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
    private var globalConfig: ConfigParams? = null

    // MARK: - Public Methods

    /**
     * Configures the global settings for the date picker
     * @param config Global configuration parameters
     */
    fun configure(config: ConfigParams) {
        this.globalConfig = config
        Log.d(TAG, "Global configuration applied")
    }

    /**
     * Presents the date picker with the specified parameters
     * @param params Presentation parameters
     * @throws LunarDatePickerException if the presentation fails
     */
    suspend fun present(params: PresentParams) {
        try {
            val activity = getCurrentActivity()
                ?: throw LunarDatePickerException.NoContextAvailable("No FragmentActivity available for presentation. Make sure your Activity extends FragmentActivity.")

            val pickerConfig = configurationBuilder.buildPickerConfig(params, globalConfig)

            // Ensure we're on the UI thread
            UiThreadUtil.runOnUiThread {
                when (params.mode) {
                    PickerMode.RANGE -> presentRangePicker(activity, params, pickerConfig)
                    PickerMode.SINGLE -> presentSinglePicker(activity, params, pickerConfig)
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
        params: PresentParams,
        config: PickerConfig
    ) {
        try {
            val pickerFragment = LunarDatePickerFragment.newInstance(
                config = config,
                mode = PickerMode.RANGE,
                minimumDate = params.minimumDate?.let { dateConverter.dateFromJavaScriptTimestamp(it) },
                maximumDate = params.maximumDate?.let { dateConverter.dateFromJavaScriptTimestamp(it) },
                initialValue = params.initialValue,
                onResult = { result ->
                    params.onDone(result)
                }
            )

            pickerFragment.show(activity.supportFragmentManager, "LunarDatePickerRange")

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
        params: PresentParams,
        config: PickerConfig
    ) {
        try {
            val pickerFragment = LunarDatePickerFragment.newInstance(
                config = config,
                mode = PickerMode.SINGLE,
                minimumDate = params.minimumDate?.let { dateConverter.dateFromJavaScriptTimestamp(it) },
                maximumDate = params.maximumDate?.let { dateConverter.dateFromJavaScriptTimestamp(it) },
                initialValue = params.initialValue,
                onResult = { result ->
                    params.onDone(result)
                }
            )

            pickerFragment.show(activity.supportFragmentManager, "LunarDatePickerSingle")

        } catch (e: Exception) {
            Log.e(TAG, "Failed to present single picker", e)
            throw LunarDatePickerException.PresentationFailed("Failed to present single picker: ${e.message}")
        }
    }
}
