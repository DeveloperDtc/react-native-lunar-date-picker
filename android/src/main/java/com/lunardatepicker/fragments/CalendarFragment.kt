package com.lunardatepicker.fragments

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.lunardatepicker.R
import com.lunardatepicker.adapter.MonthAdapter
import com.lunardatepicker.elements.MonthElement
import com.lunardatepicker.enums.CalendarMode
import com.lunardatepicker.interfaces.RangeSelectionListener
import com.lunardatepicker.interfaces.SingleSelectionListener
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import java.util.*
import android.graphics.Color
import android.util.Log
import androidx.appcompat.widget.AppCompatTextView
import java.util.Calendar

class CalendarFragment : BottomSheetDialogFragment() {

    private lateinit var calendarMode: CalendarMode
    private var monthElements: ArrayList<MonthElement> = arrayListOf()

    private var maximumDate: Calendar = Calendar.getInstance().apply {
        add(Calendar.YEAR, 10)
    }
    private var minimumDate: Calendar = Calendar.getInstance().apply {
        add(Calendar.YEAR, -10)
    }

    var singleSelectionListener: SingleSelectionListener? = null
    var rangeSelectionListener: RangeSelectionListener? = null

    @SuppressLint("InflateParams", "NotifyDataSetChanged")
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val view = inflater.inflate(R.layout.calendar_fragment, container, false)

        dialog!!.setOnShowListener {
            val bottomSheet: FrameLayout =
                dialog!!.findViewById(com.google.android.material.R.id.design_bottom_sheet)
            bottomSheet.setBackgroundColor(Color.TRANSPARENT)
            val behavior: BottomSheetBehavior<*> = BottomSheetBehavior.from(bottomSheet)
            behavior.skipCollapsed = true
            behavior.state = BottomSheetBehavior.STATE_EXPANDED
        }

        view.findViewById<AppCompatTextView>(R.id.text_cancel).setOnClickListener {
            dialog?.dismiss()
        }
        view.findViewById<AppCompatTextView>(R.id.text_select).setOnClickListener {
            done(view)
        }

        val currentArguments = arguments
        if (currentArguments != null) {
            val calendarTypeString = currentArguments.getString("calendarType")
            calendarMode = if (calendarTypeString != null) {
                CalendarMode.valueOf(calendarTypeString)
            } else {
                CalendarMode.SINGLE
            }

            if (currentArguments.containsKey("minimumDate")) {
                minimumDate.timeInMillis = currentArguments.getDouble("minimumDate").toLong()
            }

            if (currentArguments.containsKey("maximumDate")) {
                maximumDate.timeInMillis = currentArguments.getDouble("maximumDate").toLong()
            }
        }

        handleRecycler(view)
        handleConfig(view, currentArguments)

        return view
    }

    private fun done(view: View) {
        Log.e("HEHE", "onDone")

        dialog?.dismiss()
        val adapter = view.findViewById<RecyclerView>(R.id.recycler).adapter as MonthAdapter
        if (calendarMode == CalendarMode.SINGLE) {
            singleSelectionListener?.onSingleSelect(adapter.calSelection)
        } else if (calendarMode == CalendarMode.RANGE) {
            rangeSelectionListener?.onRangeSelect(
                adapter.calSelection,
                adapter.calSelectionEnd ?: adapter.calSelection
            )
        }
    }

    private fun handleConfig(view: View, currentArguments: Bundle?) {
        if (currentArguments != null) {
            val recycler = view.findViewById<RecyclerView>(R.id.recycler).adapter as MonthAdapter

            if (currentArguments.containsKey("cal")) {
                handlePreselect(view, currentArguments)
            }

            if (currentArguments.containsKey("allowDateRangeChanges")) {
                recycler.allowDateRangeChanges =
                    currentArguments.getBoolean("allowDateRangeChanges")
            }

            if (currentArguments.containsKey("textCancel")) {
                val textCancel = view.findViewById<AppCompatTextView>(R.id.text_cancel)
                textCancel.text = currentArguments.getString("textCancel")
                textCancel.setTextColor(
                    ContextCompat.getColor(
                        requireContext(),
                        R.color.textColorCancel
                    )
                )
            }

            val textSelect = view.findViewById<AppCompatTextView>(R.id.text_select)

            if (currentArguments.containsKey("textSelect")) {
                textSelect.text = currentArguments.getString("textSelect")
                textSelect.setTextColor(
                    ContextCompat.getColor(
                        requireContext(),
                        R.color.textColorSelect
                    )
                )
            }

            if (currentArguments.containsKey("hideWhenDone")) {
                if (currentArguments.getBoolean("hideWhenDone")) {
                    textSelect.visibility = View.GONE
                    recycler.hideWhenDone = true
                }
            }

            if (currentArguments.containsKey("title")) {
                view.findViewById<AppCompatTextView>(R.id.text_title).text =
                    currentArguments.getString("title")
            }

            handleTheme(view, recycler, currentArguments.getBoolean("dark"))

            recycler.language = currentArguments.getString("language")!!

            val dayNames = resources.getStringArray(
                if (currentArguments.getString("language") == "vi") R.array.days_vi else R.array.days_en
            )

            for (i in 0 until view.findViewById<ViewGroup>(R.id.layout_2).childCount) {
                val childView = view.findViewById<ViewGroup>(R.id.layout_2).getChildAt(i)
                if (childView is AppCompatTextView) {
                    childView.text = dayNames[i]
                }
            }
        }
    }

    private fun handleRecycler(view: View) {
        val currentContext = context
        if (currentContext != null) {
            generateData()
            val adapter = MonthAdapter(monthElements, minimumDate)
            adapter.calendarMode = calendarMode
            if (calendarMode == CalendarMode.SINGLE) {
                adapter.singleSelectionListener = object : SingleSelectionListener {
                    override fun onSingleSelect(cal: Calendar?) {
                        Log.e("HEHE", "onSingleSelect")
                        if (cal != null) {
                            Log.e("HEHE", "val != null")
                            if (adapter.hideWhenDone) {
                                done(view)
                            } else {
                                Log.e("HEHE", "hideWhenDone false")
                                enableSelect(view)
                            }
                        }
                    }
                }
            } else if (calendarMode == CalendarMode.RANGE) {
                adapter.rangeSelectionListener = object : RangeSelectionListener {
                    override fun onRangeSelect(cal1: Calendar?, cal2: Calendar?) {
                        if (cal2 != null && adapter.hideWhenDone) {
                            done(view)
                        } else if (cal1 != null) {
                            enableSelect(view)
                        }
                    }
                }
            }
            val recyclerComponent = view.findViewById<RecyclerView>(R.id.recycler)

            recyclerComponent.layoutManager =
                LinearLayoutManager(context, RecyclerView.VERTICAL, false)
            recyclerComponent.adapter = adapter

            val calNow = Calendar.getInstance()
            val pos =
                adapter.getPositionOfElement(calNow.get(Calendar.MONTH), calNow.get(Calendar.YEAR))
            (view.findViewById<RecyclerView>(R.id.recycler).layoutManager as LinearLayoutManager).scrollToPosition(
                pos
            )
        }
    }

    @SuppressLint("NotifyDataSetChanged")
    private fun handlePreselect(view: View, currentArguments: Bundle) {
        val currentCal = currentArguments.getSerializable("cal") as Calendar?
        if (currentCal != null) {
            removeTime(currentCal)
            val adapter = view.findViewById<RecyclerView>(R.id.recycler).adapter as MonthAdapter
            adapter.calSelection = currentCal.clone() as Calendar
            if (currentArguments.containsKey("calEnd")) {
                val currentCalEnd = currentArguments.getSerializable("calEnd") as Calendar?
                if (currentCalEnd != null) {
                    removeTime(currentCalEnd)
                    adapter.calSelectionEnd = currentCalEnd.clone() as Calendar
                }
                adapter.rangeSelectionListener?.onRangeSelect(
                    adapter.calSelection,
                    adapter.calSelectionEnd
                )
            } else {
                adapter.singleSelectionListener?.onSingleSelect(adapter.calSelection)
            }

            adapter.notifyDataSetChanged()
            val pos = adapter.getPositionOfElement(
                adapter.calSelection?.get(Calendar.MONTH)!!,
                adapter.calSelection?.get(Calendar.YEAR)!!
            )
            (view.findViewById<RecyclerView>(R.id.recycler).layoutManager as LinearLayoutManager).scrollToPosition(
                pos
            )
        }
    }

    private fun enableSelect(view: View) {
        val currentContext = context
        if (currentContext != null) {
            val textSelect = view.findViewById<AppCompatTextView>(R.id.text_select)

            textSelect.setTextColor(
                ContextCompat.getColor(
                    currentContext,
                    R.color.textColorSelect
                )
            )
            textSelect.isClickable = true
            textSelect.isFocusable = true
            textSelect.isEnabled = true
        }
    }

    private fun generateData() {
        monthElements.clear()

        for (i in minimumDate.get(Calendar.MONTH) until 12 step 1) {
            val monthElement = MonthElement()
            monthElement.year = minimumDate.get(Calendar.YEAR)
            monthElement.month = i
            monthElements.add(monthElement)
        }

        for (j in (minimumDate.get(Calendar.YEAR) + 1) until maximumDate.get(Calendar.YEAR) step 1) {
            for (i in 0 until 12 step 1) {
                val monthElement = MonthElement()
                monthElement.year = j
                monthElement.month = i
                monthElements.add(monthElement)
            }
        }

        for (i in 0..maximumDate.get(Calendar.MONTH) step 1) {
            val monthElement = MonthElement()
            monthElement.year = maximumDate.get(Calendar.YEAR)
            monthElement.month = i
            monthElements.add(monthElement)
        }
    }

    private fun removeTime(vararg cals: Calendar) {
        for (cal in cals) {
            cal.set(Calendar.MILLISECOND, 0)
            cal.set(Calendar.SECOND, 0)
            cal.set(Calendar.MINUTE, 0)
            cal.set(Calendar.HOUR_OF_DAY, 0)
        }
    }

    private fun handleTheme(view: View, recycler: MonthAdapter, isDark: Boolean) {
        if (isDark) {
            recycler.dark = true
            view.findViewById<AppCompatTextView>(R.id.text_title).setTextColor(Color.WHITE)
            view.findViewById<View>(R.id.root).setBackgroundColor(Color.BLACK)
            view.findViewById<View>(R.id.layout_main_1).setBackgroundColor(Color.BLACK)
            view.findViewById<View>(R.id.layout_2).setBackgroundColor(Color.rgb(35, 48, 72))
            view.findViewById<RecyclerView>(R.id.recycler).setBackgroundColor(Color.BLACK)

            for (i in 0 until 5) {
                val childView = view.findViewById<ViewGroup>(R.id.layout_2).getChildAt(i)
                if (childView is AppCompatTextView) {
                    childView.setTextColor(Color.WHITE)
                }
            }
        } else {
            recycler.dark = false
            view.findViewById<AppCompatTextView>(R.id.text_title).setTextColor(Color.BLACK)
            view.findViewById<View>(R.id.root).setBackgroundColor(Color.WHITE)
            view.findViewById<View>(R.id.layout_main_1).setBackgroundColor(Color.WHITE)
            view.findViewById<View>(R.id.layout_2).setBackgroundColor(Color.rgb(242, 242, 242))
            view.findViewById<RecyclerView>(R.id.recycler).setBackgroundColor(Color.WHITE)

            for (i in 0 until 5) {
                val childView = view.findViewById<ViewGroup>(R.id.layout_2).getChildAt(i)
                if (childView is AppCompatTextView) {
                    childView.setTextColor(Color.BLACK)
                }
            }
        }
    }


}