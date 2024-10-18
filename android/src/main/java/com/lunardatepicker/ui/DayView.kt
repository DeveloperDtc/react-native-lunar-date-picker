package com.lunardatepicker.ui

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.util.AttributeSet
import android.view.View
import androidx.core.content.ContextCompat
import com.lunardatepicker.R
import com.lunardatepicker.adapter.MonthAdapter
import com.lunardatepicker.utils.LunarDate
import com.lunardatepicker.utils.getVietnameseDate
import java.util.*

class DayView : View {

    var dark = true
    private var paintText = Paint()
    private var paintTextSelected = Paint()
    private var paintSelection = Paint()
    private var paintSelectionTrack = Paint()
    private var paintLunarText = Paint()
    private var paintLunarTextSelected = Paint()


    private var lunarDate: LunarDate? = null
    private var dayOfMonth = 0
    private var month = 0
    private var year = 0

    private var dayOfMonthSelected: Int? = null
    private var monthSelected: Int? = null
    private var yearSelected: Int? = null

    private var dayOfMonthSelectedEnd: Int? = null
    private var monthSelectedEnd: Int? = null
    private var yearSelectedEnd: Int? = null

    var isInUse = false

    var monthAdapter: MonthAdapter? = null

    constructor(context: Context, attrs: AttributeSet, defStyle: Int) : super(context, attrs, defStyle) {
        init()
    }

    constructor(context: Context, attrs: AttributeSet) : this(context, attrs, 0) {
        init()
    }

    private fun init() {
        paintText.color = ContextCompat.getColor(context, R.color.colorBaseCalendarDay)
        paintText.textAlign = Paint.Align.CENTER
        paintText.flags = Paint.ANTI_ALIAS_FLAG

        paintTextSelected.color = ContextCompat.getColor(context, R.color.colorBaseCalendarDaySelected)
        paintTextSelected.textAlign = Paint.Align.CENTER
        paintTextSelected.flags = Paint.ANTI_ALIAS_FLAG

        paintSelection.color = ContextCompat.getColor(context, R.color.colorBaseCalendarDaySelectedCircle)
        paintSelection.style = Paint.Style.FILL
        paintSelection.flags = Paint.ANTI_ALIAS_FLAG

        paintSelectionTrack.style = Paint.Style.FILL
        paintSelectionTrack.flags = Paint.ANTI_ALIAS_FLAG
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (canvas != null) {
            if (getTag(R.id.tag_base_calendar_day) != null) {
                dayOfMonth = getTag(R.id.tag_base_calendar_day) as Int
                month = getTag(R.id.tag_base_calendar_month) as Int
                year = getTag(R.id.tag_base_calendar_year) as Int

                lunarDate = getVietnameseDate(dayOfMonth, month + 1, year)

                if (monthAdapter != null && monthAdapter?.calSelection != null) {
                    dayOfMonthSelected = monthAdapter?.calSelection?.get(Calendar.DAY_OF_MONTH)
                    monthSelected = monthAdapter?.calSelection?.get(Calendar.MONTH)
                    yearSelected = monthAdapter?.calSelection?.get(Calendar.YEAR)
                } else {
                    dayOfMonthSelected = null
                    monthSelected = null
                    yearSelected = null
                }
                if (monthAdapter != null && monthAdapter?.calSelectionEnd != null) {
                    dayOfMonthSelectedEnd = monthAdapter?.calSelectionEnd?.get(Calendar.DAY_OF_MONTH)
                    monthSelectedEnd = monthAdapter?.calSelectionEnd?.get(Calendar.MONTH)
                    yearSelectedEnd = monthAdapter?.calSelectionEnd?.get(Calendar.YEAR)
                } else {
                    dayOfMonthSelectedEnd = null
                    monthSelectedEnd = null
                    yearSelectedEnd = null
                }
            }

            paintSelectionTrack.color = ContextCompat.getColor(context, if (dark) {
                R.color.colorBaseCalendarDaySelectedSquareDark
            } else {
                R.color.colorBaseCalendarDaySelectedSquareLight
            })

            if (isInUse) {
                drawDay(canvas)
            } else {
                drawAlt(canvas)
            }
        }
    }

    private fun drawDay(canvas: Canvas) {
        val centerX = (width / 2).toFloat()
        val centerY = (height / 2).toFloat()
        val textSize = (canvas.height / 2.5f)

        val cal = Calendar.getInstance()
        cal.set(Calendar.YEAR, year)
        cal.set(Calendar.MONTH, month)
        cal.set(Calendar.DAY_OF_MONTH, dayOfMonth)
        val dayOfWeek = cal.get(Calendar.DAY_OF_WEEK)

        if (dayOfWeek == Calendar.SATURDAY || dayOfWeek == Calendar.SUNDAY) {
            paintText.color = ContextCompat.getColor(context, R.color.colorBaseCalendarWeekendDay)
            paintTextSelected.color = ContextCompat.getColor(context, R.color.colorBaseCalendarDaySelected)
        } else {
            paintText.color = if (dark) Color.WHITE else Color.BLACK
            paintTextSelected.color = ContextCompat.getColor(context, R.color.colorBaseCalendarDaySelected)
        }

        paintText.textSize = textSize
        paintText.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        paintTextSelected.textSize = textSize
        var selected = false
        if (dayOfMonth == dayOfMonthSelected && month == monthSelected && year == yearSelected) {
            if (dayOfMonthSelectedEnd != null) {
                canvas.drawRect(centerX, centerY - (canvas.height / 2.1f), width.toFloat(), centerY + (canvas.height / 2.1f), paintSelectionTrack)
            }
            canvas.drawCircle(centerX, centerY, (canvas.height / 2.1f), paintSelection)
            selected = true
        }
        if (dayOfMonth == dayOfMonthSelectedEnd && month == monthSelectedEnd && year == yearSelectedEnd) {
            canvas.drawRect(0F, centerY - (canvas.height / 2.1f), centerX, centerY + (canvas.height / 2.1f), paintSelectionTrack)
            canvas.drawCircle(centerX, centerY, (canvas.height / 2.1f), paintSelection)
            selected = true
        }
        if (!selected && yearSelectedEnd != null) {
            val cal = Calendar.getInstance()
            val cal1 = Calendar.getInstance()
            val cal2 = Calendar.getInstance()
            cal.set(year, month, dayOfMonth)
            cal1.set(yearSelected!!, monthSelected!!, dayOfMonthSelected!!)
            cal2.set(yearSelectedEnd!!, monthSelectedEnd!!, dayOfMonthSelectedEnd!!)
            removeTime(cal, cal1, cal2)
            if (cal.timeInMillis > cal1.timeInMillis && cal.timeInMillis < cal2.timeInMillis) {
                canvas.drawRect(0F, centerY - (canvas.height / 2.1f), width.toFloat(), centerY + (canvas.height / 2.1f), paintSelectionTrack)
            }
        }

        // Tạo một Bitmap và một Canvas mới cho lunar day
        val lunarDayBitmap = Bitmap.createBitmap(canvas.width, canvas.height, Bitmap.Config.ARGB_8888)
        val lunarDayCanvas = Canvas(lunarDayBitmap)

        if (lunarDate != null) {
            val lunarTextSize = textSize / 1.7f

            paintLunarText.textSize = lunarTextSize
            paintLunarText.color = if (dark) Color.parseColor("#7B7B7B") else Color.parseColor("#B0B0B0")
            paintLunarTextSelected.textSize = lunarTextSize
            paintLunarTextSelected.color = Color.WHITE


            var lunarDayText: String
            if (lunarDate?.day === 1) {
                lunarDayText = lunarDate?.day.toString() + '/' + lunarDate?.month.toString()
                paintLunarText.color = if (dark) Color.parseColor("#BE4742") else Color.parseColor("#7E0E1E")
                paintLunarTextSelected.color = Color.WHITE
            } else {
                lunarDayText = lunarDate?.day.toString()
            }


            // Vẽ lunar day vào Canvas của lunar day
            lunarDayCanvas.drawText(
                    lunarDayText,
                    centerX - (textSize * 0.3f),
                    centerY + (textSize * 0.9f),
                    if (selected) paintLunarTextSelected else paintLunarText
            )
        }

            canvas.drawText(dayOfMonth.toString(), centerX, centerY + (textSize * 0.2f), if (selected) paintTextSelected else paintText)
            canvas.drawBitmap(lunarDayBitmap, 0f, 0f, null)

    }

    private fun drawAlt(canvas: Canvas) {
        if (yearSelectedEnd != null) {
            val centerY = (height / 2).toFloat()
            val cal = Calendar.getInstance()
            val cal1 = Calendar.getInstance()
            val cal2 = Calendar.getInstance()
            cal1.set(yearSelected!!, monthSelected!!, dayOfMonthSelected!!)
            cal2.set(yearSelectedEnd!!, monthSelectedEnd!!, dayOfMonthSelectedEnd!!)
            cal.set(Calendar.YEAR, year)
            cal.set(Calendar.MONTH, month)
            if (dayOfMonth == 0) {
                cal.set(Calendar.DAY_OF_MONTH, 1)
            } else {
                cal.set(Calendar.DAY_OF_MONTH, cal.getActualMaximum(Calendar.DAY_OF_MONTH))
            }
            val dayOfYear = cal.get(Calendar.DAY_OF_YEAR)
            val dayOfYear1 = cal1.get(Calendar.DAY_OF_YEAR)
            val dayOfYear2 = cal2.get(Calendar.DAY_OF_YEAR)
            val dayOfMonth = cal.get(Calendar.DAY_OF_MONTH)
            removeTime(cal, cal1, cal2)
            if (cal.timeInMillis >= cal1.timeInMillis && cal.timeInMillis <= cal2.timeInMillis) {
//                if (dayOfMonth == 1 && dayOfYear == dayOfYear1) {
//                    return
//                } else if (dayOfMonth != 1 && dayOfYear == dayOfYear2) {
//                    return
//                } else {
                    canvas.drawRect(0F, centerY - (canvas.height / 2.1f), width.toFloat(),
                            centerY + (canvas.height / 2.1f), paintSelectionTrack)
//                }
            }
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
}