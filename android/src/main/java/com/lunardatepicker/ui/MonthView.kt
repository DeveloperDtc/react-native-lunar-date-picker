package com.lunardatepicker.ui

import android.annotation.SuppressLint
import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import com.lunardatepicker.R
import com.lunardatepicker.elements.MonthElement

class MonthView : LinearLayout {

    private lateinit var view: LinearLayout
    constructor(context: Context, attrs: AttributeSet, defStyle: Int) : super(context, attrs, defStyle) {
        init()
    }

    constructor(context: Context, attrs: AttributeSet) : this(context, attrs, 0) {
        init()
    }

    private fun init() {
        view = LayoutInflater.from(context).inflate(R.layout.view_month, this, true) as LinearLayout
        view.layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
    }

    @SuppressLint("SetTextI18n")
    fun setMonthElement(monthElement: MonthElement, language :String) {
        view.findViewById<TextView>(R.id.text_month).text = resources.getStringArray(
            if(language=="vi") R.array.months_vi else R.array.months_en)[monthElement.month] + " " + monthElement.year
    }

}