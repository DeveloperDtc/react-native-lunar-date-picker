package com.lunardatepicker.base

import android.os.Bundle
import androidx.fragment.app.FragmentActivity
import androidx.fragment.app.FragmentManager
import com.lunardatepicker.enums.CalendarMode
import com.lunardatepicker.fragments.CalendarFragment
import com.lunardatepicker.interfaces.RangeSelectionListener
import com.lunardatepicker.interfaces.SingleSelectionListener
import java.util.Calendar

class BaseCalendar {

    companion object {

        fun singleSelect(
            activity: FragmentActivity,
            singleSelectionListener: SingleSelectionListener
        ): SingleBaseCalendar {
            return SingleBaseCalendar(activity.supportFragmentManager, singleSelectionListener)
        }

        fun rangeSelect(
            activity: FragmentActivity,
            rangeSelectionListener: RangeSelectionListener
        ): RangeBaseCalendar {
            return RangeBaseCalendar(activity.supportFragmentManager, rangeSelectionListener)
        }

    }

    class SingleBaseCalendar(
        private val fragmentManager: FragmentManager,
        singleSelectionListener: SingleSelectionListener
    ) {

        private var singleSelectionListener: SingleSelectionListener? = null

        init {
            this.singleSelectionListener = singleSelectionListener
        }

        private var cal: Calendar? = null
        private var textCancel: String = "Cancel"
        private var textSelect: String = "Done"
        private var title: String = "Select date"
        private var dark: Boolean = true
        private var language: String = "vi"
        private var hideWhenDone: Boolean = false
        private var maximumDate: Double? = null
        private var minimumDate: Double? = null

        fun preselect(cal: Calendar): SingleBaseCalendar {
            this.cal = cal
            return this
        }

        fun setTextCancel(txt: String): SingleBaseCalendar {
            this.textCancel = txt
            return this
        }

        fun setTextSelect(txt: String): SingleBaseCalendar {
            this.textSelect = txt
            return this
        }

        fun setTitle(txt: String): SingleBaseCalendar {
            this.title = txt
            return this
        }

        fun setDark(d: Boolean): SingleBaseCalendar {
            this.dark = d
            return this
        }

        fun setLanguage(txt: String): SingleBaseCalendar {
            this.language = txt
            return this
        }

        fun setHideWhenDone(boo: Boolean): SingleBaseCalendar {
            this.hideWhenDone = boo
            return this
        }

        fun setMaximumDate(d: Double): SingleBaseCalendar {
            this.maximumDate = d
            return this
        }

        fun setMinimumDate(d: Double): SingleBaseCalendar {
            this.minimumDate = d
            return this
        }


        fun show() {
            val calendarFragment = CalendarFragment()
            calendarFragment.singleSelectionListener = singleSelectionListener
            calendarFragment.rangeSelectionListener = null
            val bundle = Bundle()
            bundle.putString("calendarType", CalendarMode.SINGLE.toString())
            bundle.putString("textCancel", textCancel)
            bundle.putString("textSelect", textSelect)
            bundle.putString("title", title)
            bundle.putBoolean("dark", dark)
            bundle.putString("language", language)
            bundle.putBoolean("hideWhenDone", hideWhenDone)
            minimumDate?.let { bundle.putDouble("minimumDate", it) }
            maximumDate?.let { bundle.putDouble("maximumDate", it) }

            if (cal != null) {
                bundle.putSerializable("cal", cal)
            }
            calendarFragment.arguments = bundle
            calendarFragment.show(fragmentManager, "BaseCalendar")
        }

    }

    class RangeBaseCalendar(
        private val fragmentManager: FragmentManager,
        rangeSelectionListener: RangeSelectionListener
    ) {

        private var rangeSelectionListener: RangeSelectionListener? = null

        init {
            this.rangeSelectionListener = rangeSelectionListener
        }

        private var cal: Calendar? = null
        private var calEnd: Calendar? = null
        private var allowDateRangeChanges: Boolean = false
        private var textCancel: String = "Cancel"
        private var textSelect: String = "Done"
        private var title: String = "Select date"
        private var dark: Boolean = true
        private var language: String = "vi"
        private var hideWhenDone: Boolean = false
        private var maximumDate: Double? = null
        private var minimumDate: Double? = null

        fun preselect(cal: Calendar, calEnd: Calendar?): RangeBaseCalendar {
            this.cal = cal
            this.calEnd = calEnd
            return this
        }

        fun setAllowDateRangeChanges(value: Boolean): RangeBaseCalendar {
            this.allowDateRangeChanges = value
            return this
        }

        fun setTextCancel(txt: String): RangeBaseCalendar {
            this.textCancel = txt
            return this
        }

        fun setTextSelect(txt: String): RangeBaseCalendar {
            this.textSelect = txt
            return this
        }

        fun setTitle(txt: String): RangeBaseCalendar {
            this.title = txt
            return this
        }

        fun setDark(d: Boolean): RangeBaseCalendar {
            this.dark = d
            return this
        }

        fun setLanguage(txt: String): RangeBaseCalendar {
            this.language = txt
            return this
        }

        fun setHideWhenDone(boo: Boolean): RangeBaseCalendar {
            this.hideWhenDone = boo
            return this
        }

        fun setMaximumDate(d: Double): RangeBaseCalendar {
            this.maximumDate = d
            return this
        }

        fun setMinimumDate(d: Double): RangeBaseCalendar {
            this.minimumDate = d
            return this
        }

        fun show() {
            val calendarFragment = CalendarFragment()
            calendarFragment.singleSelectionListener = null
            calendarFragment.rangeSelectionListener = rangeSelectionListener
            val bundle = Bundle()
            bundle.putString("calendarType", CalendarMode.RANGE.toString())
            bundle.putBoolean("allowDateRangeChanges", allowDateRangeChanges)
            bundle.putString("textCancel", textCancel)
            bundle.putString("textSelect", textSelect)
            bundle.putString("title", title)
            bundle.putBoolean("dark", dark)
            bundle.putString("language", language)
            bundle.putBoolean("hideWhenDone", hideWhenDone)
            minimumDate?.let { bundle.putDouble("minimumDate", it) }
            maximumDate?.let { bundle.putDouble("maximumDate", it) }

            if (cal != null) {
                bundle.putSerializable("cal", cal?.clone() as Calendar)
            }
            if (calEnd != null) {
                bundle.putSerializable("calEnd", calEnd?.clone() as Calendar)
            }
            calendarFragment.arguments = bundle
            calendarFragment.show(fragmentManager, "BaseCalendar")
        }

    }

}