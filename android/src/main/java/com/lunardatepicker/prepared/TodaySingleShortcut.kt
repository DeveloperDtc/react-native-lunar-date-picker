package com.lunardatepicker.prepared

import android.content.Context
import com.lunardatepicker.R
import com.lunardatepicker.base.BaseCalendarSingleShortcut
import java.util.*

class TodaySingleShortcut(context: Context): BaseCalendarSingleShortcut() {

    init {
        cal = Calendar.getInstance()
        text = context.resources.getString(R.string.txt_template_today)
    }

}