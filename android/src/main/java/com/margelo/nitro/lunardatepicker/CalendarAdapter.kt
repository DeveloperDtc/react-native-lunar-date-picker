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
 * Adapter for displaying calendar grid with date cells
 */
class CalendarAdapter(
    private val config: PickerConfig,
    private val mode: PickerMode,
    private val minimumDate: Date?,
    private val maximumDate: Date?,
    private val onDateSelected: (Date) -> Unit
) : RecyclerView.Adapter<CalendarAdapter.DayViewHolder>() {

    private var calendarDays: List<CalendarDay> = emptyList()
    private var selectedFromDate: Date? = null
    private var selectedToDate: Date? = null

    /**
     * Updates the calendar for a specific month
     */
    @SuppressLint("NotifyDataSetChanged")
    fun updateMonth(calendar: Calendar, fromDate: Date?, toDate: Date?) {
        selectedFromDate = fromDate
        selectedToDate = toDate

        calendarDays = generateCalendarDays(calendar)
        notifyDataSetChanged()
    }

    /**
     * Updates the selection without changing the month
     */
    @SuppressLint("NotifyDataSetChanged")
    fun updateSelection(fromDate: Date?, toDate: Date?) {
        selectedFromDate = fromDate
        selectedToDate = toDate
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DayViewHolder {
        val cellSize = parent.width / 7
        val dayView = createDayView(parent, cellSize)
        return DayViewHolder(dayView)
    }

    override fun onBindViewHolder(holder: DayViewHolder, position: Int) {
        val calendarDay = calendarDays[position]
        holder.bind(calendarDay)
    }

    override fun getItemCount(): Int = calendarDays.size

    /**
     * Creates a day view cell
     */
    private fun createDayView(parent: ViewGroup, cellSize: Int): LinearLayout {
        return LinearLayout(parent.context).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            layoutParams = ViewGroup.LayoutParams(cellSize, cellSize)
            setPadding(4, 4, 4, 4)
        }
    }

    /**
     * Generates calendar days for the given month
     */
    private fun generateCalendarDays(calendar: Calendar): List<CalendarDay> {
        val days = mutableListOf<CalendarDay>()

        // Clone calendar to avoid modifying the original
        val cal = calendar.clone() as Calendar

        // Set to first day of month
        cal.set(Calendar.DAY_OF_MONTH, 1)
        val firstDayOfWeek = cal.get(Calendar.DAY_OF_WEEK) - 1 // 0-based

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
                    lunarDate = generateLunarDate(date) // Placeholder for lunar date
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
     * In a real implementation, this would use a lunar calendar conversion library
     */
    private fun generateLunarDate(date: Date): String {
        // This is a placeholder. In a real implementation, you would:
        // 1. Use a lunar calendar library to convert Gregorian to lunar date
        // 2. Format the lunar date according to the locale
        val calendar = Calendar.getInstance().apply { time = date }
        val day = calendar.get(Calendar.DAY_OF_MONTH)
        return when (day % 15) {
            1 -> "初一"
            15 -> "十五"
            else -> "${day % 30}"
        }
    }

    /**
     * ViewHolder for day cells
     */
    inner class DayViewHolder(private val itemView: LinearLayout) : RecyclerView.ViewHolder(itemView) {

        private val dayNumberTextView: TextView
        private val lunarDateTextView: TextView

        init {
            dayNumberTextView = TextView(itemView.context).apply {
                textSize = 16f
                gravity = Gravity.CENTER
            }
            itemView.addView(dayNumberTextView)

            lunarDateTextView = TextView(itemView.context).apply {
                textSize = 10f
                gravity = Gravity.CENTER
            }
            itemView.addView(lunarDateTextView)
        }

        fun bind(calendarDay: CalendarDay) {
            when (calendarDay) {
                is CalendarDay.Empty -> {
                    dayNumberTextView.text = ""
                    lunarDateTextView.text = ""
                    itemView.background = null
                    itemView.setOnClickListener(null)
                }
                is CalendarDay.Day -> {
                    dayNumberTextView.text = calendarDay.dayNumber.toString()
                    lunarDateTextView.text = calendarDay.lunarDate

                    setupDayAppearance(calendarDay)
                    setupClickListener(calendarDay)
                }
            }
        }

        private fun setupDayAppearance(day: CalendarDay.Day) {
            // Determine selection state
            val isSelected = isDateSelected(day.date)
            val isInRange = isDateInRange(day.date)
//            val isRangeStart = selectedFromDate?.let { isSameDay(day.date, it) } == true
//            val isRangeEnd = selectedToDate?.let { isSameDay(day.date, it) } == true

            // Apply colors based on state
            when {
                !day.isEnabled -> {
                    dayNumberTextView.setTextColor(ColorUtils.colorWithAlpha(config.dayCell.dateLabelColor, 0.3f))
                    lunarDateTextView.setTextColor(ColorUtils.colorWithAlpha(config.dayCell.lunarDateLabelColor, 0.3f))
                    itemView.background = null
                }
                isSelected -> {
                    dayNumberTextView.setTextColor(config.dayCell.selectedTextColor)
                    lunarDateTextView.setTextColor(config.dayCell.selectedTextColor)
                    itemView.background = createSelectedBackground()
                }
                isInRange -> {
                    dayNumberTextView.setTextColor(config.dayCell.dateLabelColor)
                    lunarDateTextView.setTextColor(config.dayCell.lunarDateLabelColor)
                    itemView.background = createRangeBackground()
                }
                isWeekend(day.date) -> {
                    dayNumberTextView.setTextColor(config.dayCell.weekendLabelColor)
                    lunarDateTextView.setTextColor(config.dayCell.lunarDateLabelColor)
                    itemView.background = null
                }
                else -> {
                    dayNumberTextView.setTextColor(config.dayCell.dateLabelColor)
                    lunarDateTextView.setTextColor(config.dayCell.lunarDateLabelColor)
                    itemView.background = null
                }
            }
        }

        private fun setupClickListener(day: CalendarDay.Day) {
            if (day.isEnabled) {
                itemView.setOnClickListener {
                    onDateSelected(day.date)
                }
            } else {
                itemView.setOnClickListener(null)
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

/**
 * Sealed class representing different types of calendar cells
 */
sealed class CalendarDay {
    object Empty : CalendarDay()

    data class Day(
        val date: Date,
        val dayNumber: Int,
        val isCurrentMonth: Boolean,
        val isEnabled: Boolean,
        val lunarDate: String
    ) : CalendarDay()
}
