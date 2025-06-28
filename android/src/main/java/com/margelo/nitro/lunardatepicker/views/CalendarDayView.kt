package com.margelo.nitro.lunardatepicker.views

import com.margelo.nitro.lunardatepicker.*
import com.margelo.nitro.lunardatepicker.models.*
import com.margelo.nitro.lunardatepicker.utils.*

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.drawable.GradientDrawable
import android.util.AttributeSet
import android.util.TypedValue
import android.view.Gravity
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.FrameLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.core.graphics.toColorInt
import java.util.*

/**
 * Custom view for calendar day cell that matches iOS DayCell design
 * Displays solar date, lunar date, and optional price information
 */
class CalendarDayView @JvmOverloads constructor(
  context: Context,
  attrs: AttributeSet? = null,
  defStyleAttr: Int = 0
) : LinearLayout(context, attrs, defStyleAttr) {

  // MARK: - UI Components

  private lateinit var dateContainerView: LinearLayout
  private lateinit var priceContainerView: LinearLayout
  private lateinit var dateLabel: TextView
  private lateinit var lunarDateLabel: TextView
  private lateinit var priceLabel: TextView
  private lateinit var selectionBackgroundView: LinearLayout
  private lateinit var leftRangeView: LinearLayout
  private lateinit var rightRangeView: LinearLayout
  private lateinit var cellContentContainer: FrameLayout

  // MARK: - Properties

  private var config: PickerConfig = PickerConfig.default
  private var dayData: CalendarDay.Day? = null
  private var isInitialized = false

  // MARK: - Constants (matching iOS Constants)

  private companion object {
    const val CELL_SIZE_WITH_PRICE = 60 // dp
    const val CELL_SIZE_WITHOUT_PRICE = 48 // dp
    const val DATE_LABEL_SIZE = 16f // sp
    const val LUNAR_DATE_LABEL_SIZE = 8f // sp
    const val PRICE_LABEL_SIZE = 10f // sp
    const val LUNAR_DATE_TOP_SPACING = 2 // dp
    const val PRICE_TOP_SPACING = 1 // dp
    const val PRICE_BOTTOM_SPACING = 3 // dp
    const val CELL_PADDING = 0 // dp
    const val RANGE_VIEW_CORNER_RADIUS = 6 // dp
    const val RANGE_VIEW_VERTICAL_PADDING = 4 // dp
  }

  // Pre-calculated pixel values to avoid repeated calculations
  private val cellSizeWithPricePx by lazy { dpToPx(CELL_SIZE_WITH_PRICE) }
  private val cellSizeWithoutPricePx by lazy { dpToPx(CELL_SIZE_WITHOUT_PRICE) }
  private val lunarTopSpacingPx by lazy { dpToPx(LUNAR_DATE_TOP_SPACING) }
  private val priceTopSpacingPx by lazy { dpToPx(PRICE_TOP_SPACING) }
  private val priceBottomSpacingPx by lazy { dpToPx(PRICE_BOTTOM_SPACING) }
  private val cellPaddingPx by lazy { dpToPx(CELL_PADDING) }
  private val rangeCornerRadiusPx by lazy { dpToPx(RANGE_VIEW_CORNER_RADIUS).toFloat() }
  private val rangeVerticalPaddingPx by lazy { dpToPx(RANGE_VIEW_VERTICAL_PADDING) }

  // MARK: - Supporting Types

  enum class RangeSideState {
    SQUARED,
    ROUNDED,
    HIDDEN
  }

  data class RangeViewConfig(
    var leftSideState: RangeSideState = RangeSideState.HIDDEN,
    var rightSideState: RangeSideState = RangeSideState.HIDDEN
  ) {
    val isHidden: Boolean
      get() = leftSideState == RangeSideState.HIDDEN && rightSideState == RangeSideState.HIDDEN
  }

  init {
    setupViewHierarchy()
    setupConstraints()
    setupStyling()
    isInitialized = true
  }

  // MARK: - Setup Methods

  private fun setupViewHierarchy() {
    orientation = VERTICAL
    gravity = Gravity.CENTER

    // Cell content container (FrameLayout to overlay range views with date content)
    cellContentContainer = FrameLayout(context)

    // Range views (background for range selection) - added first (behind other content)
    leftRangeView = LinearLayout(context).apply {
      orientation = VERTICAL
      visibility = GONE
      // Background will be set when needed in configureRangeView
    }

    rightRangeView = LinearLayout(context).apply {
      orientation = VERTICAL
      visibility = GONE
      // Background will be set when needed in configureRangeView
    }

    // Date container (holds date and lunar date)
    dateContainerView = LinearLayout(context).apply {
      orientation = VERTICAL
      gravity = Gravity.CENTER
//      background = android.graphics.drawable.ColorDrawable(android.graphics.Color.RED)
    }

    // Selection background (circular background for selected dates)
    selectionBackgroundView = LinearLayout(context).apply {
      orientation = VERTICAL
      gravity = Gravity.CENTER
      visibility = VISIBLE
      background = null // Initially no background
    }

    // Date label (main solar calendar number)
    dateLabel = TextView(context).apply {
      gravity = Gravity.CENTER
      setTextSize(TypedValue.COMPLEX_UNIT_SP, DATE_LABEL_SIZE)
      includeFontPadding = false
    }

    // Lunar date label (smaller lunar calendar text)
    lunarDateLabel = TextView(context).apply {
      gravity = Gravity.CENTER
      setTextSize(TypedValue.COMPLEX_UNIT_SP, LUNAR_DATE_LABEL_SIZE)
      includeFontPadding = false
    }

    // Price container (holds price label)
    priceContainerView = LinearLayout(context).apply {
      orientation = VERTICAL
      gravity = Gravity.CENTER
      visibility = GONE // Hide by default since it's now always in hierarchy
    }

    // Price label
    priceLabel = TextView(context).apply {
      gravity = Gravity.CENTER
      setTextSize(TypedValue.COMPLEX_UNIT_SP, PRICE_LABEL_SIZE)
      includeFontPadding = false
    }

    // Build hierarchy
    // Add range views to cell content container first (behind other content)
    cellContentContainer.addView(leftRangeView)
    cellContentContainer.addView(rightRangeView)
    cellContentContainer.addView(dateContainerView)

    // Build date container hierarchy
    selectionBackgroundView.addView(dateLabel)
    selectionBackgroundView.addView(lunarDateLabel)
    dateContainerView.addView(selectionBackgroundView)

    priceContainerView.addView(priceLabel)

    // Add main containers to this view
    addView(cellContentContainer)
    addView(priceContainerView) // Add price container from the beginning
  }

  /**
   * Sets up layout constraints using pre-calculated values for performance
   */
  private fun setupConstraints() {
    setPadding(cellPaddingPx, cellPaddingPx, cellPaddingPx, cellPaddingPx)

    // Cell content container layout params
    cellContentContainer.layoutParams = LayoutParams(
      LayoutParams.MATCH_PARENT,
      LayoutParams.WRAP_CONTENT
    )

    setupRangeViewsLayout()

    // Date container layout params
    dateContainerView.layoutParams = FrameLayout.LayoutParams(
      FrameLayout.LayoutParams.MATCH_PARENT,
      FrameLayout.LayoutParams.WRAP_CONTENT
    ).apply {
      gravity = Gravity.CENTER
    }

    // Selection background layout params
    val selectionSize = dpToPx(CELL_SIZE_WITHOUT_PRICE - 8)
    selectionBackgroundView.layoutParams = LayoutParams(
      selectionSize,
      selectionSize
    ).apply {
      gravity = Gravity.CENTER
    }

    // Lunar date spacing
    val lunarParams = lunarDateLabel.layoutParams as LayoutParams
    lunarParams.topMargin = lunarTopSpacingPx
    lunarDateLabel.layoutParams = lunarParams

    // Pre-configure price container params
    priceContainerView.layoutParams = LayoutParams(
      LayoutParams.MATCH_PARENT,
      LayoutParams.WRAP_CONTENT
    ).apply {
      topMargin = priceTopSpacingPx
      bottomMargin = priceBottomSpacingPx
    }
  }

  /**
   * Sets up range views layout with optimized calculations
   */
  private fun setupRangeViewsLayout() {
    val halfCellWidth = dpToPx(24) // Half of typical cell width

    // Left range view: covers left half of cell
    leftRangeView.layoutParams = FrameLayout.LayoutParams(
      FrameLayout.LayoutParams.MATCH_PARENT,
      FrameLayout.LayoutParams.MATCH_PARENT
    ).apply {
      gravity = Gravity.START
      rightMargin = halfCellWidth
      topMargin = rangeVerticalPaddingPx
      bottomMargin = rangeVerticalPaddingPx
    }

    // Right range view: covers right half of cell
    rightRangeView.layoutParams = FrameLayout.LayoutParams(
      FrameLayout.LayoutParams.MATCH_PARENT,
      FrameLayout.LayoutParams.MATCH_PARENT
    ).apply {
      gravity = Gravity.END
      leftMargin = halfCellWidth
      topMargin = rangeVerticalPaddingPx
      bottomMargin = rangeVerticalPaddingPx
    }
  }

  private fun setupStyling() {
    // Create circular background for selection
    val selectionDrawable = GradientDrawable().apply {
      shape = GradientDrawable.OVAL
      setColor(config.dayCell.selectedBackgroundColor)
    }
    selectionBackgroundView.background = selectionDrawable
  }

  // MARK: - Public Methods

  fun applyConfig(config: PickerConfig) {
    this.config = config
    updateStyling()
  }

  fun configure(
    calendarDay: CalendarDay.Day,
    selectedFromDate: Date?,
    selectedToDate: Date?,
    mode: PickerMode,
    shouldShowPrices: Boolean = false,
    priceData: PriceData? = null
  ) {
    this.dayData = calendarDay

    // Configure content
    configureContent(calendarDay, priceData, shouldShowPrices)

    // Configure appearance based on state
    configureAppearance(calendarDay, selectedFromDate, selectedToDate, mode)

    // Configure range views based on selection state
    configureRangeViews(calendarDay, selectedFromDate, selectedToDate, mode)

    // Configure interaction
    configureInteraction(calendarDay)

    // Update cell size based on whether price is shown
    updateCellSize(shouldShowPrices)
  }

  fun configureEmpty() {
    // Make empty cell invisible but still occupy space
    dateLabel.text = ""
    lunarDateLabel.text = ""

    // Hide price container
    priceContainerView.visibility = GONE

    // Hide range views
    hideRangeViews()

    visibility = INVISIBLE // Takes up space but not visible
    isClickable = false
    isFocusable = false
    setOnClickListener(null)

    background = null
    setSelectionVisible(false)
  }

  fun setOnDateClickListener(listener: ((Date) -> Unit)?) {
    dayData?.let { day ->
      if (day.isEnabled) {
        setOnClickListener { listener?.invoke(day.date) }
      } else {
        setOnClickListener(null)
      }
    }
  }

  // MARK: - Private Methods

  /**
   * Efficiently configures cell content with minimal object allocations
   */
  private fun configureContent(
    day: CalendarDay.Day,
    priceData: PriceData?,
    shouldShowPrices: Boolean
  ) {
    // Set date text
    dateLabel.text = day.dayNumber.toString()

    // Set lunar date text and color in one operation
    lunarDateLabel.text = day.lunarDate
    lunarDateLabel.setTextColor(getLunarDateColor(day.lunarDate))

    // Configure price display efficiently
    configurePriceDisplay(priceData, shouldShowPrices)
  }

  /**
   * Efficiently handles price display configuration
   */
  private fun configurePriceDisplay(priceData: PriceData?, shouldShowPrices: Boolean) {
    if (shouldShowPrices) {
      priceContainerView.visibility = VISIBLE
      priceLabel.visibility = VISIBLE
      
      if (priceData != null) {
        priceLabel.text = formatPrice(priceData.price)
        priceLabel.setTextColor(
          if (priceData.isCheapest == true) {
            config.dayCell.cheapestPriceLabelColor
          } else {
            config.dayCell.priceLabelColor
          }
        )
      } else {
        priceLabel.text = ""
        priceLabel.setTextColor(config.dayCell.priceLabelColor)
      }
    } else {
      priceContainerView.visibility = GONE
    }
  }

  private fun configureAppearance(
    day: CalendarDay.Day,
    selectedFromDate: Date?,
    selectedToDate: Date?,
    mode: PickerMode
  ) {

    val isSelected = isDateSelected(day.date, selectedFromDate, selectedToDate)
    val isInRange = isDateInRange(day.date, selectedFromDate, selectedToDate, mode)
    val isWeekend = isWeekend(day.date)

    when {
      !day.isEnabled -> {
        configureLabelColors(
          dateColor = ColorUtils.colorWithAlpha(config.dayCell.dateLabelColor, 0.3f),
          lunarColor = ColorUtils.colorWithAlpha(config.dayCell.lunarDateLabelColor, 0.3f)
        )
        setSelectionVisible(false)
        background = null
      }

      isSelected -> {
        configureLabelColors(
          dateColor = config.dayCell.selectedTextColor,
          lunarColor = config.dayCell.selectedTextColor
        )
        setSelectionVisible(true)
        background = null
      }

      isInRange -> {
        configureLabelColors(
          dateColor = config.dayCell.dateLabelColor,
          lunarColor = config.dayCell.lunarDateLabelColor
        )
        setSelectionVisible(false)
        background = null // Range background handled by leftRangeView/rightRangeView
      }

      isWeekend -> {
        configureLabelColors(
          dateColor = config.dayCell.weekendLabelColor,
          lunarColor = getLunarDateColor(day.lunarDate) // Preserve special lunar color
        )
        setSelectionVisible(false)
        background = null
      }

      else -> {
        configureLabelColors(
          dateColor = config.dayCell.dateLabelColor,
          lunarColor = getLunarDateColor(day.lunarDate) // Preserve special lunar color
        )
        setSelectionVisible(false)
        background = null
      }
    }
  }

  private fun configureLabelColors(dateColor: Int, lunarColor: Int) {
    dateLabel.setTextColor(dateColor)
    lunarDateLabel.setTextColor(lunarColor)
  }

  private fun setSelectionVisible(visible: Boolean) {
    if (visible) {
      val selectionDrawable = GradientDrawable().apply {
        shape = GradientDrawable.OVAL
        setColor(config.dayCell.selectedBackgroundColor)
      }
      selectionBackgroundView.background = selectionDrawable
    } else {
      selectionBackgroundView.background = null
    }
  }

  private fun configureInteraction(day: CalendarDay.Day) {
    isClickable = day.isEnabled
    isFocusable = day.isEnabled

    // Set background selector for clickable items
    if (day.isEnabled) {
      // Resolve the selectableItemBackground attribute to get the actual drawable resource
      val typedValue = TypedValue()
      val resolved =
        context.theme.resolveAttribute(android.R.attr.selectableItemBackground, typedValue, true)
      if (resolved) {
        val rippleDrawable = ContextCompat.getDrawable(context, typedValue.resourceId)
        foreground = rippleDrawable
      } else {
        foreground = null
      }
    } else {
      foreground = null
    }
  }

  /**
   * Updates cell size efficiently, reusing layout params when possible
   */
  fun updateCellSize(shouldShowPrices: Boolean) {
    val cellSizePx = if (shouldShowPrices) cellSizeWithPricePx else cellSizeWithoutPricePx

    layoutParams?.let { params ->
      if (params.height != cellSizePx) {
        params.height = cellSizePx
        layoutParams = params
      }
    } ?: run {
      layoutParams = LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, cellSizePx)
    }
  }

  private fun updateStyling() {
    if (!isInitialized) return

    val selectionDrawable = GradientDrawable().apply {
      shape = GradientDrawable.OVAL
      setColor(config.dayCell.selectedBackgroundColor)
    }
    selectionBackgroundView.background = selectionDrawable
  }

  // MARK: - Helper Methods

  private fun getLunarDateColor(lunarDateText: String): Int {
    return if (lunarDateText.contains("/")) {
      // Special color for first day of lunar month (contains "/")
      config.dayCell.specialDateLabelColor
    } else {
      config.dayCell.lunarDateLabelColor
    }
  }

  private fun isDateSelected(date: Date, selectedFromDate: Date?, selectedToDate: Date?): Boolean {
    return (selectedFromDate?.let { isSameDay(date, it) } ?: false) ||
      (selectedToDate?.let { isSameDay(date, it) } ?: false)
  }

  private fun isDateInRange(
    date: Date,
    selectedFromDate: Date?,
    selectedToDate: Date?,
    mode: PickerMode
  ): Boolean {
    if (mode != PickerMode.RANGE) return false

    val fromDate = selectedFromDate ?: return false
    val toDate = selectedToDate ?: return false

    return date.after(fromDate) && date.before(toDate)
  }

  private fun isWeekend(date: Date): Boolean {
    val calendar = Calendar.getInstance(config.calendar.timeZone).apply { time = date }
    val dayOfWeek = calendar.get(Calendar.DAY_OF_WEEK)
    return dayOfWeek == Calendar.SUNDAY || dayOfWeek == Calendar.SATURDAY
  }

  private fun isSameDay(date1: Date, date2: Date): Boolean {
    val cal1 = Calendar.getInstance(config.calendar.timeZone).apply { time = date1 }
    val cal2 = Calendar.getInstance(config.calendar.timeZone).apply { time = date2 }

    return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
      cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR)
  }

  // Note: Range background is now handled by leftRangeView/rightRangeView
  // This method kept for potential fallback but not used in normal flow

  @SuppressLint("DefaultLocale")
  private fun formatPrice(price: Double): String {
    val millions = price / 1_000_000
    if (millions >= 1) {
      return String.format("%.2ftr", millions)
    }

    val thousands = price / 1_000
    return String.format("%.0fk", thousands)
  }

  private fun configureRangeViews(
    day: CalendarDay.Day,
    selectedFromDate: Date?,
    selectedToDate: Date?,
    mode: PickerMode
  ) {
    if (mode != PickerMode.RANGE || selectedFromDate == null || selectedToDate == null) {
      hideRangeViews()
      return
    }

    val rangeConfig = calculateRangeConfig(day.date, selectedFromDate, selectedToDate)
    applyRangeConfig(rangeConfig)
  }

  private fun calculateRangeConfig(
    date: Date,
    selectedFromDate: Date,
    selectedToDate: Date
  ): RangeViewConfig {
    val rangeConfig = RangeViewConfig()

    val isStartDate = isSameDay(date, selectedFromDate)
    val isEndDate = isSameDay(date, selectedToDate)
    val isInRange = date.after(selectedFromDate) && date.before(selectedToDate)

    if (!isStartDate && !isEndDate && !isInRange) {
      return rangeConfig // Both sides hidden
    }

    val calendar = Calendar.getInstance(config.calendar.timeZone).apply { time = date }
    val dayOfWeek = calendar.get(Calendar.DAY_OF_WEEK)
    val isFirstDayOfWeek = dayOfWeek == Calendar.MONDAY
    val isLastDayOfWeek = dayOfWeek == Calendar.SUNDAY

    when {
      isStartDate && isEndDate -> {
        // Same day selection - no range views needed
        rangeConfig.leftSideState = RangeSideState.HIDDEN
        rangeConfig.rightSideState = RangeSideState.HIDDEN
      }

      isStartDate -> {
        // Start of range
        rangeConfig.leftSideState = RangeSideState.HIDDEN
        rangeConfig.rightSideState =
          if (isLastDayOfWeek) RangeSideState.ROUNDED else RangeSideState.SQUARED
      }

      isEndDate -> {
        // End of range
        rangeConfig.leftSideState =
          if (isFirstDayOfWeek) RangeSideState.ROUNDED else RangeSideState.SQUARED
        rangeConfig.rightSideState = RangeSideState.HIDDEN
      }

      isInRange -> {
        // Middle of range
        rangeConfig.leftSideState =
          if (isFirstDayOfWeek) RangeSideState.ROUNDED else RangeSideState.SQUARED
        rangeConfig.rightSideState =
          if (isLastDayOfWeek) RangeSideState.ROUNDED else RangeSideState.SQUARED
      }
    }

    return rangeConfig
  }

  private fun applyRangeConfig(config: RangeViewConfig) {
    configureRangeView(leftRangeView, config.leftSideState, isLeftSide = true)
    configureRangeView(rightRangeView, config.rightSideState, isLeftSide = false)
  }

  /**
   * Configures range view efficiently with pre-calculated values
   */
  private fun configureRangeView(view: LinearLayout, state: RangeSideState, isLeftSide: Boolean) {
    when (state) {
      RangeSideState.HIDDEN -> {
        view.visibility = GONE
      }

      RangeSideState.SQUARED -> {
        view.visibility = VISIBLE
        view.background = createRangeBackground(cornerRadius = 0f)
      }

      RangeSideState.ROUNDED -> {
        view.visibility = VISIBLE
        view.background = createRangeBackground(
          cornerRadius = rangeCornerRadiusPx,
          isLeftSide = isLeftSide
        )
      }
    }
  }

  private fun hideRangeViews() {
    leftRangeView.visibility = GONE
    rightRangeView.visibility = GONE
  }

  /**
   * Creates optimized range background drawable with minimal allocations
   */
  private fun createRangeBackground(
    cornerRadius: Float = 0f,
    isLeftSide: Boolean = true
  ): GradientDrawable {
    return GradientDrawable().apply {
      shape = GradientDrawable.RECTANGLE
      setColor(config.dayCell.rangeBackgroundColor)

      if (cornerRadius > 0f) {
        cornerRadii = if (isLeftSide) {
          // Left side: round left corners only
          floatArrayOf(
            cornerRadius, cornerRadius, // top-left
            0f, 0f,                     // top-right
            0f, 0f,                     // bottom-right
            cornerRadius, cornerRadius  // bottom-left
          )
        } else {
          // Right side: round right corners only
          floatArrayOf(
            0f, 0f,                     // top-left
            cornerRadius, cornerRadius, // top-right
            cornerRadius, cornerRadius, // bottom-right
            0f, 0f                      // bottom-left
          )
        }
      }
    }
  }

  private fun dpToPx(dp: Int): Int {
    return TypedValue.applyDimension(
      TypedValue.COMPLEX_UNIT_DIP,
      dp.toFloat(),
      context.resources.displayMetrics
    ).toInt()
  }
}
