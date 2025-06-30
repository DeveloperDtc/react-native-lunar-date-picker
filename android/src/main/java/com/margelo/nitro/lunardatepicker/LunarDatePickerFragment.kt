package com.margelo.nitro.lunardatepicker

import android.annotation.SuppressLint
import android.app.Dialog
import android.os.Bundle
import android.view.*
import android.widget.*
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import java.util.*

// Module imports
import com.margelo.nitro.lunardatepicker.models.*
import com.margelo.nitro.lunardatepicker.utils.*
import com.margelo.nitro.lunardatepicker.views.*

/**
 * BottomSheetDialogFragment for displaying the lunar date picker as a form sheet
 */
class LunarDatePickerFragment : BottomSheetDialogFragment() {

  companion object {
    private const val TAG = "LunarDatePickerFragment"
    private const val ARG_CONFIG = "config"
    private const val ARG_MODE = "mode"
    private const val ARG_MIN_DATE = "min_date"
    private const val ARG_MAX_DATE = "max_date"
    private const val ARG_INITIAL_VALUE = "initial_value"

    fun newInstance(
      config: PickerConfig,
      mode: LDP_PickerMode,
      minimumDate: Date? = null,
      maximumDate: Date? = null,
      initialValue: LDP_Range? = null,
      onResult: (LDP_Range) -> Unit,
      onMonthVisible: ((String) -> Unit)? = null,
      onSelectFromDate: ((String, Array<String>) -> Unit)? = null
    ): LunarDatePickerFragment {
      val fragment = LunarDatePickerFragment()
      fragment.onResultCallback = onResult
      fragment.onMonthVisibleCallback = onMonthVisible
      fragment.onSelectFromDateCallback = onSelectFromDate

      val args = Bundle().apply {
        putSerializable(ARG_CONFIG, config)
        putSerializable(ARG_MODE, mode)
        minimumDate?.let { putSerializable(ARG_MIN_DATE, it) }
        maximumDate?.let { putSerializable(ARG_MAX_DATE, it) }
        initialValue?.let { putSerializable(ARG_INITIAL_VALUE, SerializableRange.fromRange(it)) }
      }
      fragment.arguments = args

      return fragment
    }
  }

  // MARK: - Properties
  private var onResultCallback: ((LDP_Range) -> Unit)? = null
  private var onMonthVisibleCallback: ((String) -> Unit)? = null
  private var onSelectFromDateCallback: ((String, Array<String>) -> Unit)? = null

  private lateinit var config: PickerConfig
  private lateinit var mode: LDP_PickerMode
  private var minimumDate: Date? = null
  private var maximumDate: Date? = null
  private var initialValue: LDP_Range? = null

  private var selectedFromDate: Date? = null
  private var selectedToDate: Date? = null

  private lateinit var calendarRecyclerView: RecyclerView
  private lateinit var multiMonthAdapter: MultiMonthCalendarAdapter

  private lateinit var currentCalendar: Calendar
  private val dateConverter = DateConverter()
  private var monthsToDisplay = 12 // Will be set from config.yearRangeOffset

  // Store prices to apply after adapter is initialized
  private var pendingPrices: List<LDP_PriceData>? = null
  private var pendingShowPrices: Boolean = true
  
  // Keep reference to ViewTreeObserver listener for cleanup
  private var globalLayoutListener: ViewTreeObserver.OnGlobalLayoutListener? = null

  // MARK: - Lifecycle

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)

    arguments?.let { args ->
      config = args.getSerializable(ARG_CONFIG) as PickerConfig
      mode = args.getSerializable(ARG_MODE) as LDP_PickerMode
      minimumDate = args.getSerializable(ARG_MIN_DATE) as? Date
      maximumDate = args.getSerializable(ARG_MAX_DATE) as? Date
      val serializableRange = args.getSerializable(ARG_INITIAL_VALUE) as? SerializableRange
      initialValue = serializableRange?.toRange()
    }

    setupInitialSelection()
    currentCalendar = Calendar.getInstance(config.calendar.timeZone)

    // Calculate monthsToDisplay based on actual date range (will be set in updateMultiMonthCalendar)
    monthsToDisplay = 0 // Will be calculated in updateMultiMonthCalendar
  }

  override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
    val bottomSheetDialog = BottomSheetDialog(requireContext())
    val view = createBottomSheetView()
    bottomSheetDialog.setContentView(view)

    // Force expand the bottom sheet
    bottomSheetDialog.setOnShowListener { dialog ->
      val d = dialog as BottomSheetDialog
      val bottomSheet = d.findViewById<View>(com.google.android.material.R.id.design_bottom_sheet)
      bottomSheet?.let {
        val behavior = BottomSheetBehavior.from(it)
        behavior.state = BottomSheetBehavior.STATE_EXPANDED
        behavior.skipCollapsed = true
        behavior.isDraggable = true
        behavior.peekHeight = 800
      }

      // Scroll to current date after dialog is shown
      scrollToCurrentDateIfNeeded()
    }

    return bottomSheetDialog
  }

  override fun onDestroy() {
    super.onDestroy()
    // Cleanup adapter to prevent memory leaks
    if (::multiMonthAdapter.isInitialized) {
      multiMonthAdapter.cleanup()
    }
    
    // Clear any pending callbacks
    if (::calendarRecyclerView.isInitialized) {
      calendarRecyclerView.removeCallbacks(null)
      
      // Remove ViewTreeObserver listener if still active
      globalLayoutListener?.let { listener ->
        calendarRecyclerView.viewTreeObserver.removeOnGlobalLayoutListener(listener)
        globalLayoutListener = null
      }
    }
    
    // Clear callback references
    onResultCallback = null
    onMonthVisibleCallback = null
    onSelectFromDateCallback = null
  }

  // MARK: - Private Methods

  private fun createRoundedBackground(color: Int, cornerRadius: Float): android.graphics.drawable.GradientDrawable {
    return android.graphics.drawable.GradientDrawable().apply {
      shape = android.graphics.drawable.GradientDrawable.RECTANGLE
      setColor(color)
      this.cornerRadius = cornerRadius * resources.displayMetrics.density // Convert dp to px
    }
  }

  private fun createBottomSheetView(): View {
    val context = requireContext()
    val rootView = LinearLayout(context).apply {
      orientation = LinearLayout.VERTICAL
      setBackgroundColor(config.controller.backgroundColor)
      setPadding(0, 0, 0, 0)
    }

    // Handle for drag gesture
    val handleView = createHandleView()
    rootView.addView(handleView)

    // Title
    val titleView = TextView(context).apply {
      text = config.controller.title
      textSize = 20f
      setTextColor(config.controller.titleColor)
      gravity = Gravity.CENTER
      setPadding(24, 16, 24, 16)
    }
    rootView.addView(titleView)

    // Week view (days of week) - fixed header
    val weekView = createWeekView()
    val weekViewLayoutParams = LinearLayout.LayoutParams(
      LinearLayout.LayoutParams.MATCH_PARENT,
      LinearLayout.LayoutParams.WRAP_CONTENT
    ).apply {
      leftMargin = 12
      rightMargin = 12
    }
    weekView.layoutParams = weekViewLayoutParams
    rootView.addView(weekView)

    // Calendar RecyclerView with vertical scroll for multiple months
    calendarRecyclerView = RecyclerView(context).apply {
      layoutManager = LinearLayoutManager(context, LinearLayoutManager.VERTICAL, false)
      setHasFixedSize(false)
      setPadding(0, 0, 0, 8)
    }

    multiMonthAdapter = MultiMonthCalendarAdapter(
      config = config,
      mode = mode,
      minimumDate = minimumDate,
      maximumDate = maximumDate,
      onDateSelected = ::onDateSelected,
      onMonthVisible = onMonthVisibleCallback
    )
    calendarRecyclerView.adapter = multiMonthAdapter
    
    // Attach adapter to RecyclerView to access actual visible positions
    multiMonthAdapter.attachToRecyclerView(calendarRecyclerView)

    rootView.addView(calendarRecyclerView)

    // Bottom buttons
    val buttonsLayout = createBottomButtons()
    rootView.addView(buttonsLayout)

    updateMultiMonthCalendar()

    // Apply pending prices if any
    pendingPrices?.let { prices ->
      multiMonthAdapter.updatePrices(prices, pendingShowPrices)
      pendingPrices = null // Clear after applying
      pendingShowPrices = true // Reset to default
    }

    return rootView
  }

  private fun createHandleView(): View {
    val context = requireContext()
    val handleContainer = LinearLayout(context).apply {
      orientation = LinearLayout.HORIZONTAL
      gravity = Gravity.CENTER
      setPadding(0, 12, 0, 8)
    }

    val handle = View(context).apply {
      layoutParams = LinearLayout.LayoutParams(120, 4)
      setBackgroundColor(0xFFCCCCCC.toInt())
    }

    handleContainer.addView(handle)
    return handleContainer
  }


  private fun createWeekView(): LinearLayout {
    val context = requireContext()
    val weekLayout = LinearLayout(context).apply {
      orientation = LinearLayout.HORIZONTAL
      // Create rounded background
      background = createRoundedBackground(config.weekView.backgroundColor, 8f)
      setPadding(12, 12, 12, 12) // Changed from 16dp to 12dp for sides
    }

    config.weekView.weekdayNames.forEachIndexed { index, dayName ->
      val textView = TextView(context).apply {
        text = dayName
        gravity = Gravity.CENTER
        textSize = 14f
        setTextColor(
          // With Monday-first order: T2(0), T3(1), T4(2), T5(3), T6(4), T7(5), CN(6)
          // Weekend is T7(5) and CN(6)
          if (index == 5 || index == 6) config.weekView.weekendLabelColor
          else config.weekView.weekLabelColor
        )
        layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
      }
      weekLayout.addView(textView)
    }

    return weekLayout
  }

  @SuppressLint("SetTextI18n")
  private fun createBottomButtons(): LinearLayout {
    val context = requireContext()
    val buttonsLayout = LinearLayout(context).apply {
      orientation = LinearLayout.HORIZONTAL
      gravity = Gravity.CENTER
      setPadding(24, 16, 24, 32)
      setBackgroundColor(config.controller.backgroundColor)
    }

    // Cancel button
    val cancelButton = Button(context).apply {
      text = config.controller.cancelButtonTitle
      setTextColor(config.controller.cancelColor)
      setBackgroundResource(android.R.color.transparent)
      layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
      setOnClickListener { dismiss() }
      textSize = 16f
    }

    // Spacer
    val spacer = View(context).apply {
      layoutParams = LinearLayout.LayoutParams(32, ViewGroup.LayoutParams.MATCH_PARENT)
    }

    // Done button
    val doneButton = Button(context).apply {
      text = "DONE"
      setTextColor(config.controller.titleColor)
      setBackgroundResource(android.R.color.transparent)
      layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
      setOnClickListener { handleDonePressed() }
      textSize = 16f
    }

    buttonsLayout.addView(cancelButton)
    buttonsLayout.addView(spacer)
    buttonsLayout.addView(doneButton)

    return buttonsLayout
  }

  private fun setupInitialSelection() {
    initialValue?.let { value ->
      selectedFromDate = dateConverter.dateFromString(value.from, config.calendar.timeZone)
      value.to?.let { toValue ->
        selectedToDate = dateConverter.dateFromString(toValue, config.calendar.timeZone)
      }
    }
  }

  /**
   * Updates prices for the calendar efficiently
   */
  fun updatePrices(prices: List<LDP_PriceData>, showPrices: Boolean = true) {
    if (::multiMonthAdapter.isInitialized) {
      multiMonthAdapter.updatePrices(prices, showPrices)
    } else {
      pendingPrices = prices
      pendingShowPrices = showPrices
    }
  }

  /**
   * Updates prices for a specific month (partial update)
   */
  fun updatePricesPartial(monthData: LDP_MonthPriceData) {
    if (::multiMonthAdapter.isInitialized) {
      multiMonthAdapter.updatePricesPartial(monthData)
    } else {
      // Store for later - merge with existing pending prices
      pendingPrices = monthData.prices.toList()
      pendingShowPrices = true
    }
  }

  private fun updateMultiMonthCalendar() {
    // Calculate date range
    val currentCalendar = Calendar.getInstance().apply {
      timeZone = config.calendar.timeZone
    }

    // Calculate start date based on minimumDate or yearRangeOffset
    val startCalendar = Calendar.getInstance().apply {
      timeZone = config.calendar.timeZone

      if (minimumDate != null) {
        // Use minimumDate's month as start
        time = minimumDate
        set(Calendar.DAY_OF_MONTH, 1)
      } else {
        // Use currentDate - yearRangeOffset (start from the current calendar)
        time = currentCalendar.time
        add(Calendar.YEAR, -config.yearRangeOffset)
        set(Calendar.DAY_OF_MONTH, 1)
      }
    }

    // Calculate end date based on maximumDate or yearRangeOffset
    val endCalendar = Calendar.getInstance().apply {
      timeZone = config.calendar.timeZone

      if (maximumDate != null) {
        // Use maximumDate's month as end
        time = maximumDate
        set(Calendar.DAY_OF_MONTH, getActualMaximum(Calendar.DAY_OF_MONTH))
      } else {
        // Use currentDate + yearRangeOffset (start from the current calendar)
        time = currentCalendar.time
        add(Calendar.YEAR, config.yearRangeOffset)
        set(Calendar.DAY_OF_MONTH, getActualMaximum(Calendar.DAY_OF_MONTH))
      }
    }

    // Calculate months to display
    val startYear = startCalendar.get(Calendar.YEAR)
    val startMonth = startCalendar.get(Calendar.MONTH)
    val endYear = endCalendar.get(Calendar.YEAR)
    val endMonth = endCalendar.get(Calendar.MONTH)

    monthsToDisplay = (endYear - startYear) * 12 + (endMonth - startMonth) + 1

    // Update the multi-month adapter
    multiMonthAdapter.updateMonths(startCalendar, monthsToDisplay, selectedFromDate, selectedToDate)
  }

  private fun onDateSelected(date: Date) {
    when (mode) {
      LDP_PickerMode.SINGLE -> {
        // iOS behavior: Select and close immediately
        selectedFromDate = date
        selectedToDate = null
        multiMonthAdapter.updateSelection(selectedFromDate, selectedToDate)

        // Auto-complete for single mode (like iOS)
        handleDonePressed()
        return
      }

      LDP_PickerMode.RANGE -> {
        var shouldComplete = false
        val currentFromDate = selectedFromDate // Store current from date before any changes

        when {
          // No selection yet - set first date (iOS behavior: same date for from and to)
          selectedFromDate == null -> {
            selectedFromDate = getStartOfDay(date)
            selectedToDate = getStartOfDay(date)
            // Don't complete - wait for second selection
          }

          // Special case: We have initialValue.from but no 'to' selected yet
          // This means user provided initialValue with 'from' but wants to select 'to'
          selectedFromDate != null && selectedToDate == null -> {
            if (date.before(selectedFromDate)) {
              // User selected earlier date, update from date and continue waiting for to date
              selectedFromDate = getStartOfDay(date)
              selectedToDate = null
              // Don't complete - wait for second selection
            } else {
              // User selected later date, set as to date and complete
              selectedToDate = getEndOfDay(date)
              shouldComplete = true
            }
          }

          // Already have selection - check if user wants to modify or extend
          selectedFromDate != null && selectedToDate != null -> {
            val fromDate = selectedFromDate!!
            val toDate = selectedToDate!!

            // Check if current selection is a range (different days) or single day
            val rangeSelected = !isSameDay(fromDate, toDate)

            when {
              // If we have a range and user clicks different day - start new range
              rangeSelected -> {
                selectedFromDate = getStartOfDay(date)
                selectedToDate = getStartOfDay(date)
                // Don't complete - wait for second selection
              }

              // Same day as current from date - keep it and complete
              isSameDay(date, fromDate) -> {
                selectedToDate = getEndOfDay(date)
                shouldComplete = true
              }

              // Before from date - check if we're in initial state or creating new range
              date.before(fromDate) -> {
                if (!rangeSelected && isSameDay(fromDate, toDate)) {
                  // We're in initial state (from == to), just update from date and wait
                  selectedFromDate = getStartOfDay(date)
                  selectedToDate = null
                  // Don't complete - wait for second selection
                } else {
                  // We have a real range, create new range
                  selectedFromDate = getStartOfDay(date)
                  selectedToDate = getEndOfDay(fromDate)
                  shouldComplete = true
                }
              }

              // After from date - extend range
              else -> {
                selectedFromDate = fromDate
                selectedToDate = getEndOfDay(date)
                shouldComplete = true
              }
            }
          }

          // Should not reach here, but handle just in case
          else -> {
            selectedFromDate = getStartOfDay(date)
            selectedToDate = getStartOfDay(date)
          }
        }

        // Check if this is a new from date selection
        // This happens when:
        // 1. No current from date (first selection)
        // 2. Current from date exists but we're starting a new range (different from date)
        val isNewFromDateSelection = !shouldComplete && (
          currentFromDate == null || 
          !isSameDay(selectedFromDate!!, currentFromDate)
        )

        // Call onSelectFromDate callback if this is a new from date selection
        if (isNewFromDateSelection) {
          onSelectFromDateCallback?.let { callback ->
            val fromDateString = dateConverter.stringFromDate(selectedFromDate!!, config.calendar.timeZone)
            val currentlyVisibleMonths = multiMonthAdapter.getCurrentlyVisibleMonths()
            callback(fromDateString, currentlyVisibleMonths)
          }
        }

        multiMonthAdapter.updateSelection(selectedFromDate, selectedToDate)

        // Auto-complete for range mode when range is complete (like iOS)
        if (shouldComplete) {
          handleDonePressed()
        }
      }
    }
  }

  private fun handleDonePressed() {
    val fromDate = selectedFromDate
    if (fromDate != null) {
      val timeZone = config.calendar.timeZone
      val result = when (mode) {
        LDP_PickerMode.SINGLE -> {
          dateConverter.rangeFromDate(fromDate, timeZone)
        }

        LDP_PickerMode.RANGE -> {
          val toDate = selectedToDate
          if (toDate != null) {
            dateConverter.rangeFromDates(fromDate, toDate, timeZone)
          } else {
            dateConverter.rangeFromDate(fromDate, timeZone)
          }
        }
      }
      onResultCallback?.invoke(result)
    }
    dismiss()
  }

  private fun scrollToCurrentDateIfNeeded() {
    val targetDate = when {
      // If we have initial value, scroll to the from date
      initialValue != null -> {
        dateConverter.dateFromString(initialValue!!.from, config.calendar.timeZone) ?: Date()
      }
      // If no initial value, scroll to current date or maximum date if it's in the past
      else -> {
        val currentDate = Date()
        maximumDate?.let { maxDate ->
          if (maxDate.before(currentDate)) maxDate else currentDate
        } ?: currentDate
      }
    }

    // Try multiple approaches to ensure scroll happens
    calendarRecyclerView.post {
      scrollToDate(targetDate)

      // Also try with ViewTreeObserver as backup
      if (calendarRecyclerView.layoutManager != null && multiMonthAdapter.itemCount > 0) {
        calendarRecyclerView.postDelayed({
          scrollToDate(targetDate)
        }, 200)
      } else {
        globalLayoutListener = object : ViewTreeObserver.OnGlobalLayoutListener {
          override fun onGlobalLayout() {
            if (multiMonthAdapter.itemCount > 0) {
              calendarRecyclerView.viewTreeObserver.removeOnGlobalLayoutListener(this)
              globalLayoutListener = null
              calendarRecyclerView.postDelayed({
                scrollToDate(targetDate)
              }, 100)
            }
          }
        }
        calendarRecyclerView.viewTreeObserver.addOnGlobalLayoutListener(globalLayoutListener)
      }
    }
  }

  private fun scrollToDate(date: Date) {
    val position = multiMonthAdapter.findMonthPosition(date)
    if (position >= 0) {
      // Use scrollToPositionWithOffset to position the month at the top of the screen
      val layoutManager = calendarRecyclerView.layoutManager as? LinearLayoutManager
      if (layoutManager != null) {
        // Scroll to position with offset 0 to place the month at the top
        layoutManager.scrollToPositionWithOffset(position, 0)
      } else {
        // Fallback to regular scroll
        calendarRecyclerView.scrollToPosition(position)
      }
    }
  }

  // MARK: - Date Helper Methods (similar to iOS logic)

  private fun getStartOfDay(date: Date): Date {
    val calendar = Calendar.getInstance().apply {
      timeZone = config.calendar.timeZone
      time = date
      set(Calendar.HOUR_OF_DAY, 0)
      set(Calendar.MINUTE, 0)
      set(Calendar.SECOND, 0)
      set(Calendar.MILLISECOND, 0)
    }
    return calendar.time
  }

  private fun getEndOfDay(date: Date): Date {
    val calendar = Calendar.getInstance().apply {
      timeZone = config.calendar.timeZone
      time = date
      set(Calendar.HOUR_OF_DAY, 23)
      set(Calendar.MINUTE, 59)
      set(Calendar.SECOND, 59)
      set(Calendar.MILLISECOND, 999)
    }
    return calendar.time
  }

  private fun isSameDay(date1: Date, date2: Date): Boolean {
    val cal1 = Calendar.getInstance().apply {
      timeZone = config.calendar.timeZone
      time = date1
    }
    val cal2 = Calendar.getInstance().apply {
      timeZone = config.calendar.timeZone
      time = date2
    }

    return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
      cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR)
  }
}
