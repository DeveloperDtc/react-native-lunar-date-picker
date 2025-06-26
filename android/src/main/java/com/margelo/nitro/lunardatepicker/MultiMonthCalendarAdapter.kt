package com.margelo.nitro.lunardatepicker

import android.annotation.SuppressLint
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.util.*

/**
 * Adapter for displaying multiple months vertically with RecyclerView
 * Each item in the RecyclerView represents one month
 */
class MultiMonthCalendarAdapter(
    private val config: PickerConfig,
    private val mode: PickerMode,
    private val minimumDate: Date?,
    private val maximumDate: Date?,
    private val onDateSelected: (Date) -> Unit
) : RecyclerView.Adapter<MultiMonthCalendarAdapter.MonthViewHolder>() {

    private var months: List<MonthData> = emptyList()
    private var selectedFromDate: Date? = null
    private var selectedToDate: Date? = null

    /**
     * Data class representing a month with its calendar and metadata
     */
    data class MonthData(
        val calendar: Calendar,
        val monthName: String,
        val year: Int,
        val calendarDays: List<CalendarDay>
    )

    /**
     * Updates the calendar with multiple months
     */
    @SuppressLint("NotifyDataSetChanged")
    fun updateMonths(startCalendar: Calendar, monthCount: Int, fromDate: Date?, toDate: Date?) {
        selectedFromDate = fromDate
        selectedToDate = toDate

        months = generateMonths(startCalendar, monthCount)
        notifyDataSetChanged()
    }

    /**
     * Updates the selection without changing the months
     */
    @SuppressLint("NotifyDataSetChanged")
    fun updateSelection(fromDate: Date?, toDate: Date?) {
        selectedFromDate = fromDate
        selectedToDate = toDate
        notifyDataSetChanged()
    }

    /**
     * Finds the position of the month containing the given date
     * @return position index or -1 if not found
     */
    fun findMonthPosition(targetDate: Date): Int {
        val targetCalendar = Calendar.getInstance().apply { time = targetDate }
        val targetYear = targetCalendar.get(Calendar.YEAR)
        val targetMonth = targetCalendar.get(Calendar.MONTH)

        return months.indexOfFirst { monthData ->
            val monthYear = monthData.calendar.get(Calendar.YEAR)
            val monthMonth = monthData.calendar.get(Calendar.MONTH)
            monthYear == targetYear && monthMonth == targetMonth
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MonthViewHolder {
        val monthView = createMonthView(parent)
        return MonthViewHolder(monthView)
    }

    override fun onBindViewHolder(holder: MonthViewHolder, position: Int) {
        val monthData = months[position]
        holder.bind(monthData)
    }

    override fun getItemCount(): Int = months.size

    /**
     * Creates a month view containing month header and calendar grid
     */
    private fun createMonthView(parent: ViewGroup): LinearLayout {
        return LinearLayout(parent.context).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            setPadding(0, 16, 0, 24)
        }
    }

    /**
     * Generates months data starting from the given calendar
     */
    private fun generateMonths(startCalendar: Calendar, monthCount: Int): List<MonthData> {
        val monthsList = mutableListOf<MonthData>()
        val cal = startCalendar.clone() as Calendar

        repeat(monthCount) {
            val monthName = config.monthHeader.monthNames[cal.get(Calendar.MONTH)]
            val year = cal.get(Calendar.YEAR)
            val calendarDays = generateCalendarDays(cal)

            monthsList.add(
                MonthData(
                    calendar = cal.clone() as Calendar,
                    monthName = monthName,
                    year = year,
                    calendarDays = calendarDays
                )
            )

            cal.add(Calendar.MONTH, 1)
        }

        return monthsList
    }

    /**
     * Generates calendar days for the given month
     */
    private fun generateCalendarDays(calendar: Calendar): List<CalendarDay> {
        val days = mutableListOf<CalendarDay>()
        val cal = calendar.clone() as Calendar

        // Set to first day of month
        cal.set(Calendar.DAY_OF_MONTH, 1)
        val firstDayOfWeek = cal.get(Calendar.DAY_OF_WEEK) - 1 // 0-based (Sunday = 0)

        // Add empty cells for days before the first day of month
        repeat(firstDayOfWeek) {
            days.add(CalendarDay.Empty)
        }

        // Get number of days in month
        val maxDay = cal.getActualMaximum(Calendar.DAY_OF_MONTH)

        // Add actual days
        for (day in 1..maxDay) {
            cal.set(Calendar.DAY_OF_MONTH, day)
            val date = cal.time

            days.add(
                CalendarDay.Day(
                    date = date,
                    dayNumber = day,
                    isCurrentMonth = true,
                    isEnabled = isDateEnabled(date),
                    lunarDate = generateLunarDate(date)
                )
            )
        }

        return days
    }

    /**
     * Checks if a date is enabled (within min/max bounds)
     */
    private fun isDateEnabled(date: Date): Boolean {
        val minOk = minimumDate?.let { date >= it } ?: true
        val maxOk = maximumDate?.let { date <= it } ?: true
        return minOk && maxOk
    }

    /**
     * Generates lunar date string (placeholder implementation)
     */
    private fun generateLunarDate(date: Date): String {
        val calendar = Calendar.getInstance().apply { time = date }
        val day = calendar.get(Calendar.DAY_OF_MONTH)
        return when (day % 15) {
            1 -> "初一"
            15 -> "十五"
            else -> "${day % 30}"
        }
    }

    /**
     * ViewHolder for month view
     */
    inner class MonthViewHolder(private val itemView: LinearLayout) : RecyclerView.ViewHolder(itemView) {

        private val monthHeaderTextView: TextView
        private val calendarGridLayout: LinearLayout

        init {
            val context = itemView.context

            // Month header
            monthHeaderTextView = TextView(context).apply {
                textSize = 18f
                setTextColor(config.monthHeader.labelColor)
                gravity = Gravity.START
                setPadding(24, 0, 24, 16)
            }
            itemView.addView(monthHeaderTextView)

            // Calendar grid container
            calendarGridLayout = LinearLayout(context).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(16, 0, 16, 0)
            }
            itemView.addView(calendarGridLayout)
        }

        fun bind(monthData: MonthData) {
            // Set month header
            monthHeaderTextView.text = "${monthData.monthName} ${monthData.year}"

            // Clear previous calendar grid
            calendarGridLayout.removeAllViews()

            // Create calendar grid
            createCalendarGrid(monthData.calendarDays)
        }

        private fun createCalendarGrid(calendarDays: List<CalendarDay>) {
            val context = itemView.context
            val rows = (calendarDays.size + 6) / 7 // Calculate number of rows needed

            for (row in 0 until rows) {
                val rowLayout = LinearLayout(context).apply {
                    orientation = LinearLayout.HORIZONTAL
                    layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    )
                }

                for (col in 0 until 7) {
                    val dayIndex = row * 7 + col
                    val calendarDay = calendarDays.getOrNull(dayIndex) ?: CalendarDay.Empty

                    val dayView = createDayView(calendarDay)
                    rowLayout.addView(dayView)
                }

                calendarGridLayout.addView(rowLayout)
            }
        }

        private fun createDayView(calendarDay: CalendarDay): LinearLayout {
            val context = itemView.context
            val dayView = LinearLayout(context).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                layoutParams = LinearLayout.LayoutParams(0, 120, 1f) // Equal weight distribution
                setPadding(4, 4, 4, 4)
            }

            val dayNumberTextView = TextView(context).apply {
                textSize = 16f
                gravity = Gravity.CENTER
            }
            dayView.addView(dayNumberTextView)

            val lunarDateTextView = TextView(context).apply {
                textSize = 10f
                gravity = Gravity.CENTER
            }
            dayView.addView(lunarDateTextView)

            // Bind the day data
            bindDayView(dayView, dayNumberTextView, lunarDateTextView, calendarDay)

            return dayView
        }

        private fun bindDayView(
            dayView: LinearLayout,
            dayNumberTextView: TextView,
            lunarDateTextView: TextView,
            calendarDay: CalendarDay
        ) {
            when (calendarDay) {
                is CalendarDay.Empty -> {
                    dayNumberTextView.text = ""
                    lunarDateTextView.text = ""
                    dayView.background = null
                    dayView.setOnClickListener(null)
                }
                is CalendarDay.Day -> {
                    dayNumberTextView.text = calendarDay.dayNumber.toString()
                    lunarDateTextView.text = calendarDay.lunarDate

                    setupDayAppearance(dayView, dayNumberTextView, lunarDateTextView, calendarDay)
                    setupClickListener(dayView, calendarDay)
                }
            }
        }

        private fun setupDayAppearance(
            dayView: LinearLayout,
            dayNumberTextView: TextView,
            lunarDateTextView: TextView,
            day: CalendarDay.Day
        ) {
            // Determine selection state
            val isSelected = isDateSelected(day.date)
            val isInRange = isDateInRange(day.date)

            // Apply colors based on state
            when {
                !day.isEnabled -> {
                    dayNumberTextView.setTextColor(ColorUtils.colorWithAlpha(config.dayCell.dateLabelColor, 0.3f))
                    lunarDateTextView.setTextColor(ColorUtils.colorWithAlpha(config.dayCell.lunarDateLabelColor, 0.3f))
                    dayView.background = null
                }
                isSelected -> {
                    dayNumberTextView.setTextColor(config.dayCell.selectedTextColor)
                    lunarDateTextView.setTextColor(config.dayCell.selectedTextColor)
                    dayView.background = createSelectedBackground()
                }
                isInRange -> {
                    dayNumberTextView.setTextColor(config.dayCell.dateLabelColor)
                    lunarDateTextView.setTextColor(config.dayCell.lunarDateLabelColor)
                    dayView.background = createRangeBackground()
                }
                isWeekend(day.date) -> {
                    dayNumberTextView.setTextColor(config.dayCell.weekendLabelColor)
                    lunarDateTextView.setTextColor(config.dayCell.lunarDateLabelColor)
                    dayView.background = null
                }
                else -> {
                    dayNumberTextView.setTextColor(config.dayCell.dateLabelColor)
                    lunarDateTextView.setTextColor(config.dayCell.lunarDateLabelColor)
                    dayView.background = null
                }
            }
        }

        private fun setupClickListener(dayView: LinearLayout, day: CalendarDay.Day) {
            if (day.isEnabled) {
                dayView.setOnClickListener {
                    onDateSelected(day.date)
                }
            } else {
                dayView.setOnClickListener(null)
            }
        }

        private fun isDateSelected(date: Date): Boolean {
            return (selectedFromDate?.let { isSameDay(date, it) } ?: false) ||
                   (selectedToDate?.let { isSameDay(date, it) } ?: false)
        }

        private fun isDateInRange(date: Date): Boolean {
            if (mode != PickerMode.RANGE) return false

            val fromDate = selectedFromDate ?: return false
            val toDate = selectedToDate ?: return false

            return date.after(fromDate) && date.before(toDate)
        }

        private fun isWeekend(date: Date): Boolean {
            val calendar = Calendar.getInstance().apply { time = date }
            val dayOfWeek = calendar.get(Calendar.DAY_OF_WEEK)
            return dayOfWeek == Calendar.SUNDAY || dayOfWeek == Calendar.SATURDAY
        }

        private fun isSameDay(date1: Date, date2: Date): Boolean {
            val cal1 = Calendar.getInstance().apply { time = date1 }
            val cal2 = Calendar.getInstance().apply { time = date2 }

            return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
                   cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR)
        }

        private fun createSelectedBackground(): GradientDrawable {
            return GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(config.dayCell.selectedBackgroundColor)
            }
        }

        private fun createRangeBackground(): GradientDrawable {
            return GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                setColor(config.dayCell.rangeBackgroundColor)
            }
        }
    }
} 