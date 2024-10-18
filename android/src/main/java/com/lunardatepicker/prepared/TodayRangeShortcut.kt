package com.lunardatepicker.prepared

import android.content.Context
import com.lunardatepicker.R
import com.lunardatepicker.base.BaseCalendarRangeShortcut
import java.util.*

class TodayRangeShortcut(context: Context): BaseCalendarRangeShortcut() {

    init {
        cal1 = Calendar.getInstance()
        cal2 = null
        text = context.resources.getString(R.string.txt_template_today)
    }

}