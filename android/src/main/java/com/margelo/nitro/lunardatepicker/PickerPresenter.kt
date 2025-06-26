package com.margelo.nitro.lunardatepicker

import android.app.Activity
import android.util.Log
import java.util.*

/**
 * Service for presenting picker controllers
 */
class PickerPresenter(
    private val configurationBuilder: ConfigurationBuilder = ConfigurationBuilder(),
    private val dateConverter: DateConverter = DateConverter()
) {

    companion object {
        private const val TAG = "PickerPresenter"
    }

    /**
     * Presents a date picker from the given activity
     * @param params Presentation parameters
     * @param activity Activity to present from
     * @param globalConfig Optional global configuration
     */
    fun presentPicker(
        params: PresentParams,
        activity: Activity,
        globalConfig: ConfigParams? = null
    ) {
        try {
            val pickerConfig = configurationBuilder.buildPickerConfig(params, globalConfig)

            when (params.mode) {
                PickerMode.RANGE -> {
                    presentRangePicker(activity, params, pickerConfig)
                }
                PickerMode.SINGLE -> {
                    presentSinglePicker(activity, params, pickerConfig)
                }
            }

        } catch (e: Exception) {
            Log.e(TAG, "Failed to present picker", e)
            throw LunarDatePickerException.PresentationFailed("Failed to present picker: ${e.message}")
        }
    }

    /**
     * Creates and configures a picker controller based on the mode
     * @param params Presentation parameters
     * @param globalConfig Optional global configuration
     * @return Configured picker controller data
     */
    fun createPickerController(
        params: PresentParams,
        globalConfig: ConfigParams?
    ): PickerControllerData {
        val pickerConfig = configurationBuilder.buildPickerConfig(params, globalConfig)

        return when (params.mode) {
            PickerMode.RANGE -> {
                val data = PickerControllerData(
                    config = pickerConfig,
                    mode = PickerMode.RANGE,
                    minimumDate = params.minimumDate?.let { dateConverter.dateFromJavaScriptTimestamp(it) },
                    maximumDate = params.maximumDate?.let { dateConverter.dateFromJavaScriptTimestamp(it) },
                    initialRange = params.initialValue
                )
                configureInitialRangeValue(data, params)
                data
            }
            PickerMode.SINGLE -> {
                val data = PickerControllerData(
                    config = pickerConfig,
                    mode = PickerMode.SINGLE,
                    minimumDate = params.minimumDate?.let { dateConverter.dateFromJavaScriptTimestamp(it) },
                    maximumDate = params.maximumDate?.let { dateConverter.dateFromJavaScriptTimestamp(it) },
                    initialRange = params.initialValue
                )
                configureInitialDateValue(data, params)
                data
            }
        }
    }

    // MARK: - Private Methods

    /**
     * Presents a range date picker
     * @param activity Activity to present from
     * @param params Presentation parameters
     * @param config Picker configuration
     */
    private fun presentRangePicker(
        activity: Activity,
        params: PresentParams,
        config: PickerConfig
    ) {
        val fragment = LunarDatePickerFragment.newInstance(
            config = config,
            mode = PickerMode.RANGE,
            minimumDate = params.minimumDate?.let { dateConverter.dateFromJavaScriptTimestamp(it) },
            maximumDate = params.maximumDate?.let { dateConverter.dateFromJavaScriptTimestamp(it) },
            initialValue = params.initialValue,
            onResult = { result ->
                params.onDone(result)
            }
        )

        if (activity is androidx.fragment.app.FragmentActivity) {
            fragment.show(activity.supportFragmentManager, "LunarDatePickerRange")
        } else {
            throw LunarDatePickerException.PresentationFailed("Activity must extend FragmentActivity")
        }
    }

    /**
     * Presents a single date picker
     * @param activity Activity to present from
     * @param params Presentation parameters
     * @param config Picker configuration
     */
    private fun presentSinglePicker(
        activity: Activity,
        params: PresentParams,
        config: PickerConfig
    ) {
        val fragment = LunarDatePickerFragment.newInstance(
            config = config,
            mode = PickerMode.SINGLE,
            minimumDate = params.minimumDate?.let { dateConverter.dateFromJavaScriptTimestamp(it) },
            maximumDate = params.maximumDate?.let { dateConverter.dateFromJavaScriptTimestamp(it) },
            initialValue = params.initialValue,
            onResult = { result ->
                params.onDone(result)
            }
        )

        if (activity is androidx.fragment.app.FragmentActivity) {
            fragment.show(activity.supportFragmentManager, "LunarDatePickerSingle")
        } else {
            throw LunarDatePickerException.PresentationFailed("Activity must extend FragmentActivity")
        }
    }

    /**
     * Configures initial range value for range picker
     * @param data Controller data to configure
     * @param params Presentation parameters
     */
    private fun configureInitialRangeValue(
        data: PickerControllerData,
        params: PresentParams
    ) {
        params.initialValue?.let { initialValue ->
            val toTimestamp = initialValue.to
            if (toTimestamp != null) {
                val fromDate = dateConverter.dateFromJavaScriptTimestamp(initialValue.from)
                val toDate = dateConverter.dateFromJavaScriptTimestamp(toTimestamp)
                data.initialDateRange = PickerRange(fromDate, toDate)
            }
        }
    }

    /**
     * Configures initial date value for single picker
     * @param data Controller data to configure
     * @param params Presentation parameters
     */
    private fun configureInitialDateValue(
        data: PickerControllerData,
        params: PresentParams
    ) {
        params.initialValue?.let { initialValue ->
            val fromDate = dateConverter.dateFromJavaScriptTimestamp(initialValue.from)
            data.initialDate = fromDate
        }
    }
}

/**
 * Data class to hold picker controller configuration
 */
data class PickerControllerData(
    val config: PickerConfig,
    val mode: PickerMode,
    val minimumDate: Date? = null,
    val maximumDate: Date? = null,
    val initialRange: Range? = null,
    var initialDate: Date? = null,
    var initialDateRange: PickerRange? = null
)

/**
 * Data class to represent a date range
 */
data class PickerRange(
    val fromDate: Date,
    val toDate: Date
)
