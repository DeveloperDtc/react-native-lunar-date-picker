package com.lunardatepicker.prepared

import android.content.Context
import com.lunardatepicker.R
import com.lunardatepicker.base.BaseCalendarRangeShortcut
import java.util.*

class LastWeekRangeShortcut(context: Context): BaseCalendarRangeShortcut() {

    init {
        cal1 = Calendar.getInstance()
        cal1?.firstDayOfWeek = Calendar.MONDAY
        cal1?.add(Calendar.WEEK_OF_YEAR, -1)
        cal1?.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
        cal2 = Calendar.getInstance()
        cal2?.firstDayOfWeek = Calendar.MONDAY
        cal2?.add(Calendar.WEEK_OF_YEAR, -1)
        cal2?.set(Calendar.DAY_OF_WEEK, Calendar.SUNDAY)
        text = context.resources.getString(R.string.txt_template_last_week)
    }

}