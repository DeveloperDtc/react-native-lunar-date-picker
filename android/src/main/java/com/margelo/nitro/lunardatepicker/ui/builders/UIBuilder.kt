package com.margelo.nitro.lunardatepicker.ui.builders

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import com.margelo.nitro.lunardatepicker.LDP_NativeAssetSource
import com.margelo.nitro.lunardatepicker.constants.LayoutConstants
import com.margelo.nitro.lunardatepicker.constants.UIConstants
import com.margelo.nitro.lunardatepicker.models.PickerConfig
import com.margelo.nitro.lunardatepicker.R
import com.margelo.nitro.lunardatepicker.utils.DimensionUtils.dpToPx
import com.margelo.nitro.lunardatepicker.utils.ScaleUtils

/**
 * Builder class for creating UI components
 */
class UIBuilder(
    private val context: Context,
    private val config: PickerConfig
) {

    data class SelectionHeader(
        val view: View,
        val departDateLabel: TextView,
        val returnDateLabel: TextView
    )

    data class ActionBar(val view: View, val confirmButton: Button)
    
    /**
     * Creates the handle view for the bottom sheet
     */
    fun createHandleView(): View {
        val handleContainer = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(
                0,
                UIConstants.Handle.CONTAINER_TOP_PADDING,
                0,
                UIConstants.Handle.CONTAINER_BOTTOM_PADDING
            )
        }
        
        val handle = View(context).apply {
            layoutParams = LinearLayout.LayoutParams(
                UIConstants.Handle.WIDTH,
                UIConstants.Handle.HEIGHT
            )
            setBackgroundColor(UIConstants.Handle.COLOR.toInt())
        }
        
        handleContainer.addView(handle)
        return handleContainer
    }
    
    /**
     * Creates the title view
     */
    fun createTitleView(): TextView {
        return TextView(context).apply {
            text = config.controller.title
            textSize = LayoutConstants.TextSize.TITLE
            setTextColor(config.controller.titleColor)
            gravity = Gravity.CENTER
            setPadding(
                LayoutConstants.Padding.TITLE_HORIZONTAL,
                LayoutConstants.Padding.TITLE_VERTICAL,
                LayoutConstants.Padding.TITLE_HORIZONTAL,
                LayoutConstants.Padding.TITLE_VERTICAL
            )
        }
    }
    
    /**
     * Creates the week view showing day names
     */
    fun createWeekView(): LinearLayout {
        val weekLayout = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            background = createRoundedBackground(
                config.weekView.backgroundColor,
                UIConstants.CornerRadius.DEFAULT
            )
            setPadding(
                0,
                LayoutConstants.Padding.WEEK_VIEW_ALL,
                0,
                LayoutConstants.Padding.WEEK_VIEW_ALL
            )
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                setMargins(
                    LayoutConstants.Padding.WEEK_VIEW_HORIZONTAL,
                    0,
                    LayoutConstants.Padding.WEEK_VIEW_HORIZONTAL,
                    0
                )
            }
        }
        
        config.weekView.weekdayNames.forEachIndexed { index, dayName ->
            val textView = TextView(context).apply {
                text = dayName
                gravity = Gravity.CENTER
                textSize = LayoutConstants.TextSize.WEEK_DAY
                setTextColor(
                    if (index == 5 || index == 6) config.weekView.weekendLabelColor
                    else config.weekView.weekLabelColor
                )
                layoutParams = LinearLayout.LayoutParams(
                    0,
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    LayoutConstants.Dimensions.WEIGHT_EQUAL
                )
            }
            weekLayout.addView(textView)
        }
        
        return weekLayout
    }

    /** Creates the selection summary header and returns labels for state updates. */
    fun createSelectionHeader(
        imageLoader: ((LDP_NativeAssetSource?, (Bitmap?) -> Unit) -> Unit)?
    ): SelectionHeader {
        val header = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            val headerColors = config.controller.headerGradientColors
            if (headerColors != null && headerColors.size >= 2) {
                background = GradientDrawable(
                    GradientDrawable.Orientation.LEFT_RIGHT,
                    headerColors.copyOf()
                )
            } else {
                setBackgroundResource(R.drawable.gradient_background)
            }
            setPadding(
                LayoutConstants.Padding.TOP_HEADER_HORIZONTAL,
                LayoutConstants.Padding.TOP_HEADER_VERTICAL,
                LayoutConstants.Padding.TOP_HEADER_HORIZONTAL,
                LayoutConstants.Padding.TOP_HEADER_VERTICAL
            )
        }
        val titleContainer = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_HORIZONTAL
        }
        val departTitle = TextView(context).apply {
            text = config.controller.fromText ?: "Ngày đi"
            setTextColor(android.graphics.Color.WHITE)
            textSize = LayoutConstants.TextSize.TOP_HEADER_TITLE
            gravity = Gravity.CENTER_HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }
        val departDate = createSelectionDateLabel()
        val returnTitle = TextView(context).apply {
            text = config.controller.toText ?: "Ngày về"
            setTextColor(android.graphics.Color.WHITE)
            textSize = LayoutConstants.TextSize.TOP_HEADER_TITLE
            gravity = Gravity.CENTER_HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }
        val returnDate = createSelectionDateLabel()
        val divider = View(context).apply {
            layoutParams = LinearLayout.LayoutParams(
                LayoutConstants.Dimensions.TOP_HEADER_DIVIDER_WIDTH,
                LayoutConstants.Dimensions.TOP_HEADER_DIVIDER_HEIGHT
            ).apply { gravity = Gravity.CENTER_VERTICAL }
            setBackgroundColor(config.controller.borderColor)
        }
        val leftSection = createSelectionSection().apply {
            addView(departTitle)
            addView(departDate)
        }
        val rightSection = createSelectionSection().apply {
            addView(returnTitle)
            addView(returnDate)
        }
        titleContainer.addView(leftSection)
        if (!config.controller.isSingleMode) {
            titleContainer.addView(divider)
            titleContainer.addView(rightSection)
        } else {
            divider.visibility = View.GONE
        }

        val overlayContainer = FrameLayout(context)
        overlayContainer.addView(
            titleContainer,
            FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        )
        addSelectionIcon(
            overlayContainer,
            "calendar_from",
            config.controller.fromImage.toNativeAssetSource(),
            Gravity.START,
            imageLoader
        )
        if (!config.controller.isSingleMode) {
            addSelectionIcon(
                overlayContainer,
                "calendar_to",
                config.controller.toImage.toNativeAssetSource(),
                Gravity.END,
                imageLoader
            )
        }
        header.addView(overlayContainer)

        return SelectionHeader(header, departDate, returnDate)
    }

    /** Creates the always-visible title and close bar. */
    fun createHeaderBar(
        imageLoader: ((LDP_NativeAssetSource?, (Bitmap?) -> Unit) -> Unit)?,
        onClose: () -> Unit
    ): View {
        val headerBar = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            setBackgroundColor(config.controller.backgroundColor)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            setPadding(
                dpToPx(ScaleUtils.scaleDp(16)),
                dpToPx(ScaleUtils.scaleDp(15)),
                dpToPx(ScaleUtils.scaleDp(16)),
                dpToPx(ScaleUtils.scaleDp(15))
            )
            gravity = Gravity.CENTER_VERTICAL
        }
        val closeIcon = ImageView(context).apply {
            val resId = resources.getIdentifier("location_cross", "mipmap", context.packageName)
            if (resId != 0) setImageResource(resId)
            setColorFilter(config.controller.cancelColor, android.graphics.PorterDuff.Mode.SRC_IN)
            setOnClickListener { onClose() }
            imageLoader?.invoke(config.controller.closeImage.toNativeAssetSource()) { bitmap ->
                bitmap?.let {
                    setImageBitmap(it)
                    setColorFilter(config.controller.cancelColor, android.graphics.PorterDuff.Mode.SRC_IN)
                }
            }
        }
        val title = TextView(context).apply {
            text = config.controller.title
            setTextColor(config.controller.titleColor)
            textSize = LayoutConstants.TextSize.TITLE
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        }
        val rightPlaceholder = ImageView(context).apply {
            alpha = 0f
            setImageResource(android.R.drawable.ic_menu_close_clear_cancel)
        }
        headerBar.addView(closeIcon, LinearLayout.LayoutParams(
            LayoutConstants.Dimensions.CLOSE_ICON_SIZE,
            LayoutConstants.Dimensions.CLOSE_ICON_SIZE
        ))
        headerBar.addView(title)
        headerBar.addView(rightPlaceholder, LinearLayout.LayoutParams(
            LayoutConstants.Dimensions.CLOSE_ICON_SIZE,
            LayoutConstants.Dimensions.CLOSE_ICON_SIZE
        ))
        return headerBar
    }

    /** Creates the footer button and its border; the fragment owns submit side effects. */
    fun createActionBar(onSubmit: () -> Unit): ActionBar {
        val container = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(config.controller.backgroundColor)
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(
                0,
                LayoutConstants.Padding.BOTTOM_BAR_VERTICAL,
                0,
                LayoutConstants.Padding.BOTTOM_BAR_VERTICAL
            )
        }
        val border = View(context).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LayoutConstants.Dimensions.BORDER_THICKNESS
            )
            setBackgroundColor(config.controller.borderColor)
        }
        val button = Button(context).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LayoutConstants.Dimensions.BUTTON_HEIGHT
            ).apply { topMargin = LayoutConstants.Dimensions.BUTTON_TOP_MARGIN }
            text = config.controller.submitText
            setTextColor(config.controller.selectedTextColor)
            background = GradientDrawable().apply {
                cornerRadius = LayoutConstants.Dimensions.BUTTON_CORNER_RADIUS.toFloat()
                colors = config.controller.confirmGradientColors
                orientation = GradientDrawable.Orientation.LEFT_RIGHT
            }
            isEnabled = false
            setOnClickListener { onSubmit() }
        }
        container.addView(border)
        val content = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(
                LayoutConstants.Padding.BOTTOM_BAR_HORIZONTAL,
                0,
                LayoutConstants.Padding.BOTTOM_BAR_HORIZONTAL,
                0
            )
            addView(button)
        }
        container.addView(content)
        return ActionBar(container, button)
    }

    private fun createSelectionDateLabel() = TextView(context).apply {
        text = config.controller.notSelectedText ?: "Chưa chọn"
        setTextColor(config.controller.secondaryTextColor)
        textSize = LayoutConstants.TextSize.TOP_HEADER_DATE
        setTypeface(null, Typeface.BOLD)
        gravity = Gravity.CENTER_HORIZONTAL
        layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply { topMargin = dpToPx(8) }
    }

    private fun createSelectionSection() = LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        gravity = Gravity.CENTER_HORIZONTAL
        layoutParams = LinearLayout.LayoutParams(
            0,
            ViewGroup.LayoutParams.WRAP_CONTENT,
            1f
        )
        setPadding(0, dpToPx(8), 0, dpToPx(8))
    }

    private fun addSelectionIcon(
        container: FrameLayout,
        resourceName: String,
        source: LDP_NativeAssetSource?,
        horizontalGravity: Int,
        imageLoader: ((LDP_NativeAssetSource?, (Bitmap?) -> Unit) -> Unit)?
    ) {
        val icon = ImageView(context).apply {
            val resId = resources.getIdentifier(resourceName, "mipmap", context.packageName)
            if (resId != 0) setImageResource(resId)
            scaleType = ImageView.ScaleType.CENTER_CROP
            imageLoader?.invoke(source) { bitmap -> bitmap?.let(::setImageBitmap) }
        }
        container.addView(icon, FrameLayout.LayoutParams(
            dpToPx(ScaleUtils.scaleDp(40)),
            dpToPx(ScaleUtils.scaleDp(40)),
            horizontalGravity or Gravity.TOP
        ))
    }
    
    /**
     * Creates a rounded background drawable
     */
    private fun createRoundedBackground(color: Int, cornerRadius: Float): GradientDrawable {
        return GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            setColor(color)
            this.cornerRadius = cornerRadius * context.resources.displayMetrics.density
        }
    }
}
