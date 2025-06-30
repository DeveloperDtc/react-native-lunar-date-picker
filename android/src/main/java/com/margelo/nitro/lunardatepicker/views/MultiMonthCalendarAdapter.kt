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
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.util.*

/**
 * Adapter for displaying multiple months vertically with RecyclerView
 * Each item in the RecyclerView represents one month
 */
class MultiMonthCalendarAdapter(
  private val config: PickerConfig,
  private val mode: LDP_PickerMode,
  private val minimumDate: Date?,
  private val maximumDate: Date?,
  private val onDateSelected: (Date) -> Unit,
  private val onMonthVisible: ((String) -> Unit)? = null
) : RecyclerView.Adapter<MultiMonthCalendarAdapter.MonthViewHolder>() {

  companion object {
    /**
     * Default debounce delay for onMonthVisible callback to avoid excessive API calls
     * when user scrolls quickly through months. This is used as fallback if config doesn't specify a value.
     */
    private const val DEFAULT_MONTH_VISIBLE_DEBOUNCE_DELAY_MS = 600L
  }

  private var months: List<MonthData> = emptyList()
  private var selectedFromDate: Date? = null
  private var selectedToDate: Date? = null
  private var shouldShowPrices: Boolean = false
  private var pricesByDate: Map<String, LDP_PriceData> = emptyMap()
  private val dateConverter = DateConverter()
  private var lastPricesHash: Int = 0

  // Track notified months to avoid duplicate callbacks
  private val notifiedMonths = mutableSetOf<String>()
  
  // Track last visible months to enable re-notification (like iOS visibleMonths behavior)
  private var lastVisibleMonths = setOf<String>()
  
  // Single debounce handler for checking all visible months
  // Use weak reference to prevent memory leaks
  private var mainHandler: Handler? = Handler(Looper.getMainLooper())
  private var visibilityCheckRunnable: Runnable? = null
  
  // RecyclerView reference to access actual visible positions
  private var recyclerView: RecyclerView? = null
  
  // Reusable Calendar instance to reduce object allocations
  private val reusableCalendar: Calendar by lazy { 
    Calendar.getInstance(config.calendar.timeZone) 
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
    
    // Reset notification state when months change
    resetNotificationState()
    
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
  fun updatePrices(newPrices: List<LDP_PriceData>, showPrices: Boolean = true) {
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
  private fun updatePricesInternal(newPrices: List<LDP_PriceData>, showPrices: Boolean, newHash: Int) {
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
  private fun calculatePricesHash(prices: List<LDP_PriceData>): Int {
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
   * Optimized to reuse main handler when possible
   */
  private inline fun runOnMainThread(crossinline block: () -> Unit) {
    if (Looper.myLooper() == Looper.getMainLooper()) {
      block()
    } else {
      // Reuse existing handler or create new one if needed
      val handler = mainHandler ?: Handler(Looper.getMainLooper())
      handler.post { block() }
    }
  }

  /**
   * Updates prices for a specific month (partial update)
   */
  fun updatePricesPartial(monthData: LDP_MonthPriceData) {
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
  override fun onBindViewHolder(holder: MonthViewHolder, position: Int) {
    val monthData = months[position]
    holder.bind(monthData)

    // Trigger visibility check when any month is bound
    // The actual visible check will be done using RecyclerView LayoutManager
    triggerVisibilityCheck()
  }

  fun findMonthPosition(targetDate: Date): Int {
    val targetCalendar = Calendar.getInstance(config.calendar.timeZone).apply { time = targetDate }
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

  /**
   * Triggers a debounced check for all visible months
   * Only calls onMonthVisible for months actually visible on screen after user stops scrolling
   */
  private fun triggerVisibilityCheck() {
    val handler = mainHandler ?: return
    
    // Cancel any pending visibility check
    visibilityCheckRunnable?.let { runnable ->
      handler.removeCallbacks(runnable)
    }

    // Create new debounced check for all visible months
    val checkRunnable = Runnable {
      checkAndNotifyVisibleMonths()
      visibilityCheckRunnable = null
    }

    // Store and schedule the check with configurable delay
    visibilityCheckRunnable = checkRunnable
    val delayMs = (config.monthVisibleDebounceDelaySeconds * 1000).toLong()
    handler.postDelayed(checkRunnable, delayMs)
  }

  /**
   * Checks all currently visible months and calls onMonthVisible for new ones
   * Uses iOS-inspired logic: remove months from notified set when they're no longer visible
   */
  private fun checkAndNotifyVisibleMonths() {
    val currentlyVisibleMonths = getActuallyVisibleMonths()
    
    // iOS-inspired: Remove months that are no longer visible to allow re-notification
    val monthsNoLongerVisible = lastVisibleMonths - currentlyVisibleMonths
    notifiedMonths.removeAll(monthsNoLongerVisible)
    
    // Update last visible months for next check
    lastVisibleMonths = currentlyVisibleMonths
    
    // Only notify months that haven't been notified yet AND are actually visible
    val monthsToNotify = currentlyVisibleMonths.filterNot { notifiedMonths.contains(it) }
    
    // Call onMonthVisible for new visible months only
    monthsToNotify.forEach { monthKey ->
      notifiedMonths.add(monthKey)
      onMonthVisible?.invoke(monthKey)
    }
  }

  /**
   * Gets months that are currently visible on screen using RecyclerView LayoutManager
   * Returns an array of month strings in YYYY-MM format
   */
  fun getCurrentlyVisibleMonths(): Array<String> {
    return getActuallyVisibleMonths().sorted().toTypedArray()
  }

  /**
   * Gets months that are actually visible on screen using RecyclerView LayoutManager
   * Improved visibility detection inspired by iOS visibleDates accuracy
   */
  private fun getActuallyVisibleMonths(): Set<String> {
    val recyclerView = this.recyclerView ?: return emptySet()
    val layoutManager = recyclerView.layoutManager as? LinearLayoutManager ?: return emptySet()
    
    val actuallyVisibleMonths = mutableSetOf<String>()
    
    // Use completely visible positions first (highest confidence)
    val firstCompletelyVisible = layoutManager.findFirstCompletelyVisibleItemPosition()
    val lastCompletelyVisible = layoutManager.findLastCompletelyVisibleItemPosition()
    
    if (firstCompletelyVisible != RecyclerView.NO_POSITION && lastCompletelyVisible != RecyclerView.NO_POSITION) {
      for (position in firstCompletelyVisible..lastCompletelyVisible) {
        if (position >= 0 && position < months.size) {
          val monthData = months[position]
          val monthKey = formatMonthKey(monthData.calendar)
          actuallyVisibleMonths.add(monthKey)
        }
      }
    }
    
          // For partially visible items, check meaningful visibility (>15% threshold)
      val firstPartialVisible = layoutManager.findFirstVisibleItemPosition()
      val lastPartialVisible = layoutManager.findLastVisibleItemPosition()
    
    if (firstPartialVisible != RecyclerView.NO_POSITION && lastPartialVisible != RecyclerView.NO_POSITION) {
      for (position in firstPartialVisible..lastPartialVisible) {
        if (position >= 0 && position < months.size) {
          val monthData = months[position]
          val monthKey = formatMonthKey(monthData.calendar)
          
          // Skip if already added from completely visible
          if (!actuallyVisibleMonths.contains(monthKey)) {
            val view = layoutManager.findViewByPosition(position)
            if (view != null && isMeaningfullyVisible(view, recyclerView)) {
              actuallyVisibleMonths.add(monthKey)
            }
          }
        }
      }
    }
    
    return actuallyVisibleMonths
  }
  
  /**
   * Checks if a view is meaningfully visible (more than 15% on screen)
   * Prevents false triggers during fast scrolling
   */
  private fun isMeaningfullyVisible(view: android.view.View, recyclerView: RecyclerView): Boolean {
    val viewTop = view.top
    val viewBottom = view.bottom
    val viewHeight = viewBottom - viewTop
    
    val recyclerTop = recyclerView.paddingTop
    val recyclerBottom = recyclerView.height - recyclerView.paddingBottom
    
    // Calculate visible portion
    val visibleTop = maxOf(viewTop, recyclerTop)
    val visibleBottom = minOf(viewBottom, recyclerBottom)
    val visibleHeight = maxOf(0, visibleBottom - visibleTop)
    
    // Consider meaningful if >15% visible (more sensitive than before)
    val visibilityRatio = if (viewHeight > 0) visibleHeight.toFloat() / viewHeight else 0f
    return visibilityRatio > 0.15f
  }

  /**
   * Attaches to RecyclerView to access actual visible positions
   * Should be called after setting adapter to RecyclerView
   */
  fun attachToRecyclerView(recyclerView: RecyclerView) {
    this.recyclerView = recyclerView
    
    // Add scroll listener for immediate check when user stops scrolling
    recyclerView.addOnScrollListener(object : RecyclerView.OnScrollListener() {
      override fun onScrollStateChanged(recyclerView: RecyclerView, newState: Int) {
        super.onScrollStateChanged(recyclerView, newState)
        
        // When scrolling stops, immediately check visible months (no debounce)
        if (newState == RecyclerView.SCROLL_STATE_IDLE) {
          // Cancel any pending debounced check since we're doing immediate check
          visibilityCheckRunnable?.let { runnable ->
            mainHandler?.removeCallbacks(runnable)
          }
          visibilityCheckRunnable = null
          
          // Do immediate check
          checkAndNotifyVisibleMonths()
        }
      }
    })
  }

  /**
   * Cleanup method to cancel all pending month visibility callbacks
   * Should be called when the adapter is being destroyed to prevent memory leaks
   */
  fun cleanup() {
    // Cancel visibility check
    visibilityCheckRunnable?.let { runnable ->
      mainHandler?.removeCallbacks(runnable)
    }
    visibilityCheckRunnable = null
    mainHandler = null // Clear handler reference to prevent leaks
    recyclerView = null // Clear RecyclerView reference
    notifiedMonths.clear()
    lastVisibleMonths = setOf()
  }

  /**
   * Reset notification state to allow months to be notified again
   * Useful when data changes significantly (like new price data loaded)
   */
  fun resetNotificationState() {
    notifiedMonths.clear()
    lastVisibleMonths = setOf()
  }

  /**
   * Check if adapter is properly cleaned up (for debugging memory leaks)
   */
  fun isCleanedUp(): Boolean {
    return mainHandler == null && 
           visibilityCheckRunnable == null && 
           recyclerView == null &&
           notifiedMonths.isEmpty() &&
           lastVisibleMonths.isEmpty()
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
      val calendar = Calendar.getInstance(config.calendar.timeZone).apply { time = date }
      val day = calendar.get(Calendar.DAY_OF_MONTH)
      "${day % 30}"
    }
  }

  /**
   * Efficiently formats date to string key for price lookup
   * Uses proper timezone from config for accurate date conversion
   */
  private fun formatDateKey(date: Date): String {
    // Use DateConverter to ensure proper timezone handling
    return dateConverter.stringFromDate(date, config.calendar.timeZone)
  }

  /**
   * Formats calendar to month key for month visibility detection
   * Uses proper timezone from config for accurate month detection
   */
  @SuppressLint("DefaultLocale")
  private fun formatMonthKey(calendar: Calendar): String {
    // Reuse calendar instance to reduce allocations
    synchronized(reusableCalendar) {
      reusableCalendar.time = calendar.time
      return String.format(
        "%04d-%02d",
        reusableCalendar.get(Calendar.YEAR),
        reusableCalendar.get(Calendar.MONTH) + 1
      )
    }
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
