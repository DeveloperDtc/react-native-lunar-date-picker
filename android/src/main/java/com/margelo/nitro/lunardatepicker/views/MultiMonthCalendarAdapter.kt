package com.margelo.nitro.lunardatepicker.views

import com.margelo.nitro.lunardatepicker.*
import com.margelo.nitro.lunardatepicker.models.*
import com.margelo.nitro.lunardatepicker.utils.*

import android.annotation.SuppressLint
import android.os.Handler
import android.os.Looper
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
  private val onDateSelected: (Date) -> Unit,
  private val onMonthVisible: ((String) -> Unit)? = null
) : RecyclerView.Adapter<MultiMonthCalendarAdapter.MonthViewHolder>() {

  private var months: List<MonthData> = emptyList()
  private var selectedFromDate: Date? = null
  private var selectedToDate: Date? = null
  private var shouldShowPrices: Boolean = false
  private var pricesByDate: Map<String, PriceData> = emptyMap()
  private val dateConverter = DateConverter()
  private var lastPricesHash: Int = 0
  
  // Track visible months to avoid duplicate callbacks
  private val visibleMonths = mutableSetOf<String>()
  
  // Reusable instances to minimize allocations
  private val reusableCalendar: Calendar = Calendar.getInstance().apply {
    timeZone = config.calendar.timeZone
  }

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
   * Updates prices for the calendar with efficient change detection
   */
  fun updatePrices(newPrices: List<PriceData>, showPrices: Boolean = true) {
    // Quick hash-based change detection to avoid unnecessary UI updates
    val newPricesHash = calculatePricesHash(newPrices)
    if (newPricesHash == lastPricesHash && shouldShowPrices == showPrices) {
      return
    }
    
    // Ensure UI updates happen on main thread
    runOnMainThread {
      updatePricesInternal(newPrices, showPrices, newPricesHash)
    }
  }
  
  /**
   * Internal method to update prices data and notify adapter
   */
  private fun updatePricesInternal(newPrices: List<PriceData>, showPrices: Boolean, newHash: Int) {
    lastPricesHash = newHash
    shouldShowPrices = showPrices
    
    // Use more efficient map creation
    pricesByDate = newPrices.associateByTo(
      LinkedHashMap(newPrices.size * 4 / 3) // Pre-size map to avoid resizing
    ) { it.date }
    
    notifyDataSetChanged()
  }
  
  /**
   * Efficient hash calculation for price change detection
   */
  private fun calculatePricesHash(prices: List<PriceData>): Int {
    var hash = prices.size
    // Sample first few items for lightweight comparison
    prices.take(minOf(prices.size, 5)).forEach { priceData ->
      hash = 31 * hash + priceData.date.hashCode()
      hash = 31 * hash + priceData.price.hashCode()
    }
    return hash
  }
  
  /**
   * Execute block on main thread if not already on it
   */
  private inline fun runOnMainThread(crossinline block: () -> Unit) {
    if (Looper.myLooper() == Looper.getMainLooper()) {
      block()
    } else {
      Handler(Looper.getMainLooper()).post { block() }
    }
  }

  /**
   * Updates prices for a specific month (partial update)
   */
  fun updatePricesPartial(monthData: MonthPriceData) {
    // Create new prices map by merging existing data with new month data
    val currentPricesMap = pricesByDate.toMutableMap()
    
    // Remove old prices for this month
    val monthPrefix = monthData.month // "2024-01"
    currentPricesMap.entries.removeIf { it.key.startsWith(monthPrefix) }
    
    // Add new prices for this month
    monthData.prices.toList().forEach { priceData ->
      currentPricesMap[priceData.date] = priceData
    }
    
    // Update with new data
    pricesByDate = currentPricesMap
    shouldShowPrices = true
    
    // Find and notify only the affected month
    runOnMainThread {
      notifyMonthChanged(monthData.month)
    }
  }
  
  /**
   * Notifies only the specific month that changed
   */
  private fun notifyMonthChanged(monthKey: String) {
    val position = months.indexOfFirst { monthData ->
      formatMonthKey(monthData.calendar) == monthKey
    }
    if (position >= 0) {
      notifyItemChanged(position)
    }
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
    
    // Detect month visibility for lazy loading
    val monthKey = formatMonthKey(monthData.calendar)
    if (!visibleMonths.contains(monthKey)) {
      visibleMonths.add(monthKey)
      onMonthVisible?.invoke(monthKey)
    }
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
      setPadding(0, 12, 0, 24)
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

    // Calculate first day of week with Monday as first day (0=Monday, 6=Sunday)
    val dayOfWeek = cal.get(Calendar.DAY_OF_WEEK)
    val firstDayOfWeek = when (dayOfWeek) {
      Calendar.MONDAY -> 0
      Calendar.TUESDAY -> 1
      Calendar.WEDNESDAY -> 2
      Calendar.THURSDAY -> 3
      Calendar.FRIDAY -> 4
      Calendar.SATURDAY -> 5
      Calendar.SUNDAY -> 6
      else -> 0
    }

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

    // Don't add empty cells at the end - let the last week be partial if needed
    // This prevents unnecessary empty rows that create large spacing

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
   * Generates lunar date string using proper lunar conversion
   */
  private fun generateLunarDate(date: Date): String {
    return try {
      val lunarDate = dateConverter.getVietnameseLunarDate(date, config.calendar.timeZone)
      if (lunarDate.day == 1) {
        "${lunarDate.day}/${lunarDate.month}"
      } else {
        "${lunarDate.day}"
      }
    } catch (_: Exception) {
      // Fallback to simple calculation if lunar converter fails
      val calendar = Calendar.getInstance().apply { time = date }
      val day = calendar.get(Calendar.DAY_OF_MONTH)
      "${day % 30}"
    }
  }

  /**
   * Efficiently formats date to string key for price lookup
   * Reuses calendar instance to minimize allocations
   */
  @SuppressLint("DefaultLocale")
  private fun formatDateKey(date: Date): String {
    // Reuse calendar instance for better performance
    reusableCalendar.time = date
    return String.format(
      "%04d-%02d-%02d",
      reusableCalendar.get(Calendar.YEAR),
      reusableCalendar.get(Calendar.MONTH) + 1,
      reusableCalendar.get(Calendar.DAY_OF_MONTH)
    )
  }
  
  /**
   * Formats calendar to month key for month visibility detection
   */
  @SuppressLint("DefaultLocale")
  private fun formatMonthKey(calendar: Calendar): String {
    return String.format(
      "%04d-%02d",
      calendar.get(Calendar.YEAR),
      calendar.get(Calendar.MONTH) + 1
    )
  }
  


  /**
   * ViewHolder for month view
   */
  inner class MonthViewHolder(private val itemView: LinearLayout) :
    RecyclerView.ViewHolder(itemView) {

    private val monthHeaderTextView: TextView
    private val calendarGridLayout: LinearLayout

    init {
      val context = itemView.context

      // Month header
      monthHeaderTextView = TextView(context).apply {
        textSize = 18f
        setTextColor(config.monthHeader.labelColor)
        gravity = Gravity.START
        setPadding(24, 12, 24, 16)
      }
      itemView.addView(monthHeaderTextView)

      // Calendar grid container
      calendarGridLayout = LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(24, 0, 24, 0) // Changed from 16 to 24 to match month header
      }
      itemView.addView(calendarGridLayout)
    }

    @SuppressLint("SetTextI18n")
    fun bind(monthData: MonthData) {
      // Set month header
      monthHeaderTextView.text = "${monthData.monthName} ${monthData.year}"

      // Clear previous calendar grid
      calendarGridLayout.removeAllViews()

      // Create calendar grid
      createCalendarGrid(monthData.calendarDays)
    }

    /**
     * Creates calendar grid with optimized row creation
     */
    private fun createCalendarGrid(calendarDays: List<CalendarDay>) {
      val context = itemView.context
      val totalDays = calendarDays.size
      val rows = (totalDays + 6) / 7
      
      // Pre-calculate row layout params to reuse
      val rowLayoutParams = LinearLayout.LayoutParams(
        LinearLayout.LayoutParams.MATCH_PARENT,
        LinearLayout.LayoutParams.WRAP_CONTENT
      )

      for (row in 0 until rows) {
        val rowStartIndex = row * 7
        
        // Quick check if row has actual days (optimized range check)
        val hasActualDays = rowStartIndex < totalDays && 
          (rowStartIndex until minOf(rowStartIndex + 7, totalDays)).any { index ->
            calendarDays[index] is CalendarDay.Day
          }

        if (!hasActualDays) continue

        val rowLayout = LinearLayout(context).apply {
          orientation = LinearLayout.HORIZONTAL
          layoutParams = rowLayoutParams
        }

        // Create exactly 7 day views per row
        repeat(7) { col ->
          val dayIndex = rowStartIndex + col
          val calendarDay = calendarDays.getOrNull(dayIndex) ?: CalendarDay.Empty
          rowLayout.addView(createDayView(calendarDay))
        }

        calendarGridLayout.addView(rowLayout)
      }
    }

    private fun createDayView(calendarDay: CalendarDay): CalendarDayView {
      val context = itemView.context
      val dayView = CalendarDayView(context).apply {
        layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        applyConfig(config)
      }

      // Bind the day data
      bindDayView(dayView, calendarDay)

      return dayView
    }

    /**
     * Efficiently bind calendar day data to view with minimal allocations
     */
    private fun bindDayView(dayView: CalendarDayView, calendarDay: CalendarDay) {
      when (calendarDay) {
        is CalendarDay.Empty -> {
          dayView.configureEmpty()
          dayView.updateCellSize(shouldShowPrices)
        }

        is CalendarDay.Day -> {
          dayView.visibility = android.view.View.VISIBLE

          // Efficient price lookup with minimal object creation
          val priceData = if (shouldShowPrices) {
            pricesByDate[formatDateKey(calendarDay.date)]
          } else null

          // Configure day view with all required data
          dayView.configure(
            calendarDay = calendarDay,
            selectedFromDate = selectedFromDate,
            selectedToDate = selectedToDate,
            mode = mode,
            shouldShowPrices = shouldShowPrices,
            priceData = priceData
          )

          // Set click listener (reuse same lambda to avoid allocation)
          dayView.setOnDateClickListener(onDateSelected)
        }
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
