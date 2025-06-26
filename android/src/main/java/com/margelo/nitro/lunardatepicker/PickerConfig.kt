package com.margelo.nitro.lunardatepicker

import android.graphics.Color
import java.io.Serializable
import java.util.*

/**
 * Configuration data class for the lunar date picker
 */
data class PickerConfig(
    val controller: ControllerConfig = ControllerConfig(),
    val dayCell: DayCellConfig = DayCellConfig(),
    val monthHeader: MonthHeaderConfig = MonthHeaderConfig(),
    val weekView: WeekViewConfig = WeekViewConfig(),
    val calendar: CalendarConfig = CalendarConfig(),
    val yearRangeOffset: Int = 100
) : Serializable {
    companion object {
        val default = PickerConfig()
    }
}

/**
 * Configuration for the main controller/dialog
 */
data class ControllerConfig(
    var title: String = "Select Date",
    var cancelButtonTitle: String = "Cancel",
    var backgroundColor: Int = Color.WHITE,
    var titleColor: Int = Color.BLACK,
    var cancelColor: Int = Color.BLUE
) : Serializable

/**
 * Configuration for day cells in the calendar
 */
data class DayCellConfig(
    var dateLabelColor: Int = Color.BLACK,
    var weekendLabelColor: Int = Color.RED,
    var lunarDateLabelColor: Int = Color.GRAY,
    var specialDateLabelColor: Int = Color.GREEN,
    var rangeBackgroundColor: Int = Color.LTGRAY,
    var selectedBackgroundColor: Int = Color.BLUE,
    var selectedTextColor: Int = Color.WHITE
) : Serializable

/**
 * Configuration for month headers
 */
data class MonthHeaderConfig(
    var labelColor: Int = Color.BLACK,
    var monthNames: Array<String> = arrayOf(
        "January", "February", "March", "April", "May", "June",
        "July", "August", "September", "October", "November", "December"
    )
) : Serializable {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as MonthHeaderConfig

        if (labelColor != other.labelColor) return false
        if (!monthNames.contentEquals(other.monthNames)) return false

        return true
    }

    override fun hashCode(): Int {
        var result = labelColor
        result = 31 * result + monthNames.contentHashCode()
        return result
    }
}

/**
 * Configuration for week view (weekday labels)
 */
data class WeekViewConfig(
    var backgroundColor: Int = Color.LTGRAY,
    var weekendLabelColor: Int = Color.RED,
    var weekLabelColor: Int = Color.BLACK,
    var weekdayNames: Array<String> = arrayOf(
        "Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"
    )
) : Serializable {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as WeekViewConfig

        if (backgroundColor != other.backgroundColor) return false
        if (weekendLabelColor != other.weekendLabelColor) return false
        if (weekLabelColor != other.weekLabelColor) return false
        if (!weekdayNames.contentEquals(other.weekdayNames)) return false

        return true
    }

    override fun hashCode(): Int {
        var result = backgroundColor
        result = 31 * result + weekendLabelColor
        result = 31 * result + weekLabelColor
        result = 31 * result + weekdayNames.contentHashCode()
        return result
    }
}

/**
 * Configuration for calendar behavior
 */
data class CalendarConfig(
    var timeZone: TimeZone = TimeZone.getDefault(),
    var locale: Locale = Locale.getDefault()
) : Serializable 