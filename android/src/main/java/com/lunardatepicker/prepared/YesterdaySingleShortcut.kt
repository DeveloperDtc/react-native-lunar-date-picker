package com.lunardatepicker.prepared

import android.content.Context
import com.lunardatepicker.R
import com.lunardatepicker.base.BaseCalendarSingleShortcut
import java.util.*

class YesterdaySingleShortcut(context: Context): BaseCalendarSingleShortcut() {

    init {
        cal = Calendar.getInstance()
        cal?.add(Calendar.DAY_OF_MONTH, -1)
        text = context.resources.getString(R.string.txt_template_yesterday)
    }

}