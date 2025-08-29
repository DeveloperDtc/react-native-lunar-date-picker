package com.margelo.nitro.lunardatepicker.constants

import com.margelo.nitro.lunardatepicker.utils.DimensionUtils.dpToPx

/**
 * Layout-related constants including paddings, margins, and dimensions
 */
object LayoutConstants {

    // Text sizes
    object TextSize {
        const val TITLE = 16f
        const val MONTH_HEADER = 18f
        const val DAY_TEXT = 16f
        const val WEEK_DAY = 14f
        const val LUNAR_TEXT = 9f
        const val TOP_HEADER_TITLE = 11f
        const val TOP_HEADER_DATE = 12f
    }

    // Padding values
    object Padding {
        const val TITLE_HORIZONTAL = 24
        const val TITLE_VERTICAL = 16
        const val MONTH_HEADER_HORIZONTAL = 0
        val MONTH_HEADER_TOP = dpToPx(16)
        const val MONTH_HEADER_BOTTOM = 8
        const val WEEK_VIEW_ALL = 12
        val MONTH_VIEW_HORIZONTAL = dpToPx(12)
        val WEEK_VIEW_HORIZONTAL = dpToPx(12)
        const val CELL_VERTICAL = 3
        val TOP_HEADER_HORIZONTAL = dpToPx(0)
        val TOP_HEADER_VERTICAL = dpToPx(0)
        val BOTTOM_BAR_HORIZONTAL = dpToPx(12)
        val BOTTOM_BAR_VERTICAL = dpToPx(4)
    }

    // Margin values
    object Margin {
        const val MONTH_HEADER_VERTICAL = 0
        const val WEEK_VIEW_VERTICAL = 0
    }

    // Dimensions
    object Dimensions {
        const val MATCH_PARENT = android.view.ViewGroup.LayoutParams.MATCH_PARENT
        const val WRAP_CONTENT = android.view.ViewGroup.LayoutParams.WRAP_CONTENT
        const val WEIGHT_EQUAL = 1f
        const val WEIGHT_FULL = 1.0f
        val TOP_HEADER_DIVIDER_WIDTH = dpToPx(1)
        val TOP_HEADER_DIVIDER_HEIGHT = dpToPx(40)
        val BORDER_THICKNESS = dpToPx(1)
        val BUTTON_HEIGHT = dpToPx(48)
        val BUTTON_TOP_MARGIN = dpToPx(12)
        val BUTTON_CORNER_RADIUS = dpToPx(12)
    }
}
