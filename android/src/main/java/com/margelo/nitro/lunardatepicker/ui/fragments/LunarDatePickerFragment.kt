package com.margelo.nitro.lunardatepicker.ui.fragments

import android.app.Dialog
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.FrameLayout
import android.widget.LinearLayout
import androidx.core.view.doOnLayout
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.margelo.nitro.lunardatepicker.LDP_NativeAssetSource
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.kizitonwose.calendar.core.CalendarDay
import com.kizitonwose.calendar.core.CalendarMonth
import com.kizitonwose.calendar.view.CalendarView
import com.kizitonwose.calendar.view.MarginValues
import com.kizitonwose.calendar.view.MonthDayBinder
import com.kizitonwose.calendar.view.MonthHeaderFooterBinder
import com.margelo.nitro.lunardatepicker.LDP_Range
import com.margelo.nitro.lunardatepicker.R
import com.margelo.nitro.lunardatepicker.constants.DataConstants
import com.margelo.nitro.lunardatepicker.constants.LayoutConstants
import com.margelo.nitro.lunardatepicker.models.DateSelection
import com.margelo.nitro.lunardatepicker.models.PickerConfig
import com.margelo.nitro.lunardatepicker.models.SerializableRange
import com.margelo.nitro.lunardatepicker.ui.builders.UIBuilder
import com.margelo.nitro.lunardatepicker.ui.builders.UIBuilder.SelectionHeader
import com.margelo.nitro.lunardatepicker.ui.viewholders.DayViewHolder
import com.margelo.nitro.lunardatepicker.ui.viewholders.MonthViewHolder
import com.margelo.nitro.lunardatepicker.utils.DateConverter
import com.margelo.nitro.lunardatepicker.utils.DateSelectionEngine
import com.margelo.nitro.lunardatepicker.utils.asZoneId
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId

class LunarDatePickerFragment : BottomSheetDialogFragment() {

    companion object {
        private const val TAG = DataConstants.LogTags.FRAGMENT
        private const val ARG_CONFIG = DataConstants.BundleKeys.ARG_CONFIG
        private const val ARG_MIN_DATE = DataConstants.BundleKeys.ARG_MIN_DATE
        private const val ARG_MAX_DATE = DataConstants.BundleKeys.ARG_MAX_DATE
        private const val ARG_INITIAL_VALUE = DataConstants.BundleKeys.ARG_INITIAL_VALUE

        fun newInstance(
            config: PickerConfig,
            minimumDate: LocalDate? = null,
            maximumDate: LocalDate? = null,
            initialValue: LDP_Range? = null,
            onResult: (LDP_Range) -> Unit
        ): LunarDatePickerFragment {
            val fragment = LunarDatePickerFragment()
            fragment.setupCallbacks(onResult)
            fragment.arguments = createArguments(config, minimumDate, maximumDate, initialValue)
            return fragment
        }

        private fun createArguments(
            config: PickerConfig,
            minimumDate: LocalDate?,
            maximumDate: LocalDate?,
            initialValue: LDP_Range?
        ): Bundle {
            return Bundle().apply {
                putSerializable(ARG_CONFIG, config)
                minimumDate?.let { putString(ARG_MIN_DATE, it.toString()) }
                maximumDate?.let { putString(ARG_MAX_DATE, it.toString()) }
                initialValue?.let { putSerializable(ARG_INITIAL_VALUE, SerializableRange.fromRange(it)) }
            }
        }
    }

    // Dependencies
    private lateinit var config: PickerConfig
    private lateinit var dateConverter: DateConverter
    private lateinit var uiBuilder: UIBuilder
    private lateinit var calendarView: CalendarView
    private lateinit var confirmButton: Button

    // State
    private var minimumDate: LocalDate? = null
    private var maximumDate: LocalDate? = null
    private var initialValue: LDP_Range? = null
    private var selection = DateSelection()
    private var resultDelivered = false
    private var dismissAfterRestore = false
    var presentationTimeZone: ZoneId? = null
    private val timeZone: ZoneId by lazy { presentationTimeZone ?: config.calendar.timeZone.asZoneId() }

    // Callbacks
    private var onResultCallback: ((LDP_Range) -> Unit)? = null
    var imageLoader: ((com.margelo.nitro.lunardatepicker.LDP_NativeAssetSource?, (android.graphics.Bitmap?) -> Unit) -> Unit)? = null

    // UI state owned by the fragment; UIBuilder owns the views themselves.
    private var selectionHeader: SelectionHeader? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        dismissAfterRestore = savedInstanceState != null && onResultCallback == null
        initializeFromArguments()
        initializeDependencies()
        setupInitialSelection()
        prewarmLunarCache()
    }

    override fun onStart() {
        super.onStart()
        if (dismissAfterRestore) {
            Log.w(TAG, "Dismissing restored picker because its JavaScript callback is no longer available")
            dismissAllowingStateLoss()
        }
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val bottomSheetDialog = BottomSheetDialog(requireContext())
        val view = createBottomSheetView()
        bottomSheetDialog.setContentView(view)
        setupBottomSheetBehavior(bottomSheetDialog)
        return bottomSheetDialog
    }

    override fun onDestroyView() {
        super.onDestroyView()
        // Clear binders to prevent potential memory leaks
        calendarView.dayBinder = null
        calendarView.monthHeaderBinder = null
    }

    override fun onDestroy() {
        super.onDestroy()
        cleanup()
    }

    private fun initializeFromArguments() {
        arguments?.let { args ->
            config = args.getSerializable(ARG_CONFIG) as PickerConfig
            minimumDate = args.getString(ARG_MIN_DATE)?.let { LocalDate.parse(it) }
            maximumDate = args.getString(ARG_MAX_DATE)?.let { LocalDate.parse(it) }
            val serializableRange = args.getSerializable(ARG_INITIAL_VALUE) as? SerializableRange
            initialValue = serializableRange?.toRange()
        }
    }

    private fun initializeDependencies() {
        dateConverter = DateConverter()
        uiBuilder = UIBuilder(requireContext(), config)
    }

    private fun setupCallbacks(
        onResult: (LDP_Range) -> Unit
    ) {
        onResultCallback = onResult
    }

    private fun createBottomSheetView(): View {
        val rootView = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(config.controller.backgroundColor)
        }

        rootView.addView(uiBuilder.createHeaderBar(imageLoader) { dismiss() })
        
        // Only add gradient background and date selection labels if showHeader is true
        if (config.controller.showHeader) {
            selectionHeader = uiBuilder.createSelectionHeader(imageLoader)
            rootView.addView(selectionHeader!!.view)
        }
        
        rootView.addView(uiBuilder.createWeekView())
        rootView.addView(createCalendarContainer())
        if (config.controller.showSubmitButton) {
            val actionBar = uiBuilder.createActionBar(::handleSubmit)
            confirmButton = actionBar.confirmButton
            rootView.addView(actionBar.view)
        }

        return rootView
    }

    private fun createCalendarContainer(): FrameLayout {
        val calendarContainer = FrameLayout(requireContext()).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f
            )
        }

        calendarView = CalendarView(requireContext()).apply {
            dayViewResource = R.layout.kiz_day_cell
            monthMargins = MarginValues(LayoutConstants.Padding.MONTH_VIEW_HORIZONTAL, 0)
            monthHeaderResource = R.layout.kiz_month_header
            orientation = RecyclerView.VERTICAL
            clipToPadding = false
        }

        setupCalendarView()
        calendarContainer.addView(
            calendarView,
            FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
        )

        return calendarContainer
    }

    private fun setupCalendarView() {
        setupCalendarBinders()
        setupCalendarRange()
        // No additional listeners required currently
    }

    private fun setupCalendarBinders() {
        calendarView.dayBinder = object : MonthDayBinder<DayViewHolder> {
            override fun create(view: View): DayViewHolder {
                return DayViewHolder(
                    view = view,
                    config = config,
                    dateConverter = dateConverter,
                    timeZone = timeZone,
                    isDateEnabled = ::isDateEnabled,
                    onDateClick = ::handleDateSelection
                )
            }

            override fun bind(container: DayViewHolder, data: CalendarDay) {
                container.apply {
                    selectedFromDate = selection.startDate
                    selectedToDate = selection.endDate
                    bind(data)
                }
            }
        }

        calendarView.monthHeaderBinder = object : MonthHeaderFooterBinder<MonthViewHolder> {
            override fun create(view: View) = MonthViewHolder(view, config)
            override fun bind(container: MonthViewHolder, data: CalendarMonth) = container.bind(data)
        }
    }

    private fun setupCalendarRange() {
        val currentDate = LocalDate.now(timeZone)
        val startMonth = minimumDate?.let { YearMonth.from(it) }
            ?: YearMonth.from(currentDate.minusYears(config.yearRangeOffset.toLong()))
        val endMonth = maximumDate?.let { YearMonth.from(it) }
            ?: YearMonth.from(currentDate.plusYears(config.yearRangeOffset.toLong()))

        calendarView.setup(startMonth, endMonth, DayOfWeek.MONDAY)
        calendarView.scrollToMonth(YearMonth.from(currentDate))
    }

    // Removed unused scroll listeners

    private fun setupBottomSheetBehavior(bottomSheetDialog: BottomSheetDialog) {
        bottomSheetDialog.setOnShowListener { dialog ->
            val d = dialog as BottomSheetDialog
            val bottomSheet = d.findViewById<View>(com.google.android.material.R.id.design_bottom_sheet)
            bottomSheet?.let {
                val behavior = BottomSheetBehavior.from(it)
                behavior.state = BottomSheetBehavior.STATE_EXPANDED
                behavior.skipCollapsed = true
                behavior.isDraggable = true
            }
            scrollToCurrentDateIfNeeded()
            if (config.controller.showSubmitButton) {
                setConfirmButtonEnabled(
                    if (config.controller.isSingleMode) selection.startDate != null else (selection.startDate != null && selection.endDate != null)
                )
            }
            updateTopHeader()
        }
    }

    private fun handleDateSelection(date: LocalDate) {
        val result = DateSelectionEngine.select(
            current = selection,
            tappedDate = date,
            isSingleMode = config.controller.isSingleMode,
            autoSubmit = !config.controller.showSubmitButton
        )
        selection = result.selection

        if (result.shouldSubmit) {
            submitSelection()
            return
        }

        if (config.controller.showSubmitButton) setConfirmButtonEnabled(result.isComplete)
        calendarView.notifyCalendarChanged()
        updateTopHeader()
    }

    private fun setupInitialSelection() {
        initialValue?.let { value ->
            val fromDate = dateConverter.dateFromString(value.from)
            fromDate?.let {
                selection = selection.copy(startDate = it)
            }

            value.to?.let { toValue ->
                val toDate = dateConverter.dateFromString(toValue)
                toDate?.let {
                    selection = selection.copy(endDate = it)
                }
            }
        }
        // Defer UI updates until views are created (handled in onShow)
    }

    private fun scrollToCurrentDateIfNeeded() {
        val targetDate = initialValue?.let { dateConverter.dateFromString(it.from) }
            ?: LocalDate.now(timeZone).let { current ->
                maximumDate?.let { max -> if (max.isBefore(current)) max else current } ?: current
            }

        calendarView.doOnLayout {
            calendarView.scrollToMonth(YearMonth.from(targetDate))
        }
    }

    private fun isDateEnabled(date: LocalDate): Boolean {
        minimumDate?.let { if (date.isBefore(it)) return false }
        maximumDate?.let { if (date.isAfter(it)) return false }

        return true
    }

    private fun cleanup() {
        onResultCallback = null
        imageLoader = null
    }

    private fun prewarmLunarCache() {
        val selectedStart = selection.startDate
        val targetDate = selectedStart ?: LocalDate.now(timeZone).let { today ->
            when {
                minimumDate != null && today.isBefore(minimumDate) -> minimumDate!!
                maximumDate != null && today.isAfter(maximumDate) -> maximumDate!!
                else -> today
            }
        }
        var startDate = YearMonth.from(targetDate).atDay(1)
        var endDate = YearMonth.from(startDate).plusMonths(2).atEndOfMonth()
        minimumDate?.let { startDate = maxOf(startDate, it) }
        maximumDate?.let { endDate = minOf(endDate, it) }
        if (endDate.isBefore(startDate)) return

        lifecycleScope.launch(Dispatchers.IO) {
            dateConverter.preloadLunarDateCache(startDate, endDate, timeZone)
        }
    }

    private fun handleSubmit() {
        submitSelection()
    }

    private fun submitSelection() {
        if (resultDelivered) return
        val from = selection.startDate ?: return
        val to = if (config.controller.isSingleMode) null else selection.endDate ?: return
        resultDelivered = true
        onResultCallback?.invoke(
            LDP_Range(
                from = dateConverter.stringFromDate(from),
                to = to?.let(dateConverter::stringFromDate)
            )
        )
        dismiss()
    }

    private fun setConfirmButtonEnabled(enabled: Boolean) {
        if (::confirmButton.isInitialized) {
            confirmButton.isEnabled = enabled
            confirmButton.alpha = if (enabled) 1.0f else 0.5f // Visual feedback
        }
    }

    private fun updateTopHeader() {
        // Only update header labels if showHeader is true and labels exist
        if (config.controller.showHeader) {
            val fromDateString = selection.startDate?.let { formatHeaderDate(it) } ?: (config.controller.notSelectedText ?: "Chưa chọn")
            selectionHeader?.departDateLabel?.text = fromDateString
            if (!config.controller.isSingleMode) {
                val toDateString = selection.endDate?.let { formatHeaderDate(it) } ?: (config.controller.notSelectedText ?: "Chưa chọn")
                selectionHeader?.returnDateLabel?.text = toDateString
            }
        }
    }

    private fun formatHeaderDate(date: LocalDate): String {
        val locale = config.calendar.locale
        val formatter = java.time.format.DateTimeFormatter.ofPattern("EEEE, dd MMMM yyyy", locale)
        return date.format(formatter)
    }
}
