package com.lunardatepicker

import androidx.fragment.app.FragmentActivity
import com.lunardatepicker.base.BaseCalendar
import com.lunardatepicker.enums.CalendarType
import com.lunardatepicker.interfaces.RangeSelectionListener
import com.lunardatepicker.interfaces.SingleSelectionListener
import com.facebook.react.bridge.*
import java.util.*

class LunarDatePickerModule(reactContext: ReactApplicationContext) : ReactContextBaseJavaModule(reactContext) {

    companion object {
        private const val TAG = "LunarDatePicker"
    }

    override fun getName(): String {
        return TAG
    }

    @ReactMethod
    fun present(config: ReadableMap, handleDone: Callback) {
        val mode = config.getString("mode") ?: ""
        val dark = config.getBoolean("dark")
        val language = config.getString("language") ?: ""

        val fromValue = GregorianCalendar()
        var toValueL: Long = 0

        var minimumDate: Double = 0.0
        var maximumDate: Double = 0.0

        var title = ""
        var textCancel = ""
        var textDone = ""

        if (config.hasKey("initialValue")) {
            val initValueType = config.getType("initialValue")
            when (initValueType) {
                ReadableType.Number -> {
                    fromValue.timeInMillis = config.getDouble("initialValue").toLong()
                }
                ReadableType.Map -> {
                    val range = config.getMap("initialValue")
                    if (range != null && range.hasKey("from") && range.hasKey("to")) {
                        fromValue.timeInMillis = range.getDouble("from").toLong()
                        toValueL = range.getDouble("to").toLong()
                    }
                }
                else -> {}
            }
        }

        if (config.hasKey("minimumDate")) {
            minimumDate = config.getDouble("minimumDate")
        }

        if (config.hasKey("maximumDate")) {
            maximumDate = config.getDouble("maximumDate")
        }

        if (config.hasKey("textCancel")) {
            textCancel = config.getString("textCancel") ?: ""
        }

        if (config.hasKey("textDone")) {
            textDone = config.getString("textDone") ?: ""
        }

        if (config.hasKey("title")) {
            title = config.getString("title") ?: ""
        }

        if (mode == CalendarType.RANGE.value) {
            val rangeAMCalendar = BaseCalendar.rangeSelect(
                currentActivity as FragmentActivity,
                object : RangeSelectionListener {
                    override fun onRangeSelect(cal: Calendar?, calEnd: Calendar?) {
                        if (cal != null && calEnd != null) {
                            val result = WritableNativeMap()
                            result.putDouble("from", cal.timeInMillis.toDouble())
                            result.putDouble("to", calEnd.timeInMillis.toDouble())
                            handleDone.invoke(result)
                        }
                    }
                }
            )

            if (config.hasKey("initialValue")) {
                if (toValueL == 0L) {
                    rangeAMCalendar.preselect(fromValue, null)
                } else {
                    val toValue = GregorianCalendar().apply {
                        timeInMillis = toValueL
                    }
                    rangeAMCalendar.preselect(fromValue, toValue)
                }
            }

            if (config.hasKey("allowDateRangeChanges")) {
                rangeAMCalendar.setAllowDateRangeChanges(config.getBoolean("allowDateRangeChanges"))
            }

            if (config.hasKey("textCancel")) {
                rangeAMCalendar.setTextCancel(textCancel)
            }

            if (config.hasKey("textDone")) {
                rangeAMCalendar.setTextSelect(textDone)
            } else {
                rangeAMCalendar.setHideWhenDone(true)
            }

            if (config.hasKey("title")) {
                rangeAMCalendar.setTitle(title)
            }

            if (config.hasKey("minimumDate")) {
                rangeAMCalendar.setMinimumDate(minimumDate)
            }

            if (config.hasKey("maximumDate")) {
                rangeAMCalendar.setMaximumDate(maximumDate)
            }

            rangeAMCalendar.setDark(dark)
            rangeAMCalendar.setLanguage(language)
            rangeAMCalendar.show()

        } else {
            val singleAMCalendar = BaseCalendar.singleSelect(
                currentActivity as FragmentActivity,
                object : SingleSelectionListener {
                    override fun onSingleSelect(cal: Calendar?) {
                        if (cal != null) {
                            val timeInMillisDouble = cal.timeInMillis.toDouble()
                            handleDone.invoke(timeInMillisDouble)
                        }
                    }
                }
            )

            if (config.hasKey("initialValue")) {
                singleAMCalendar.preselect(fromValue)
            }

            if (config.hasKey("textCancel")) {
                singleAMCalendar.setTextCancel(textCancel)
            }

            if (config.hasKey("textDone")) {
                singleAMCalendar.setTextSelect(textDone)
            } else {
                singleAMCalendar.setHideWhenDone(true)
            }

            if (config.hasKey("title")) {
                singleAMCalendar.setTitle(title)
            }

            if (config.hasKey("minimumDate")) {
                singleAMCalendar.setMinimumDate(minimumDate)
            }

            if (config.hasKey("maximumDate")) {
                singleAMCalendar.setMaximumDate(maximumDate)
            }

            singleAMCalendar.setDark(dark)
            singleAMCalendar.setLanguage(language)
            singleAMCalendar.show()
        }
    }
}
