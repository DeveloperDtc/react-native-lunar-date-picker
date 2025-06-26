package com.margelo.nitro.lunardatepicker

import java.util.*

/**
 * Service for converting between JavaScript timestamps and Java Date objects
 */
class DateConverter {
    
    /**
     * Converts a JavaScript timestamp (milliseconds since epoch) to a Java Date
     * @param timestamp JavaScript timestamp in milliseconds
     * @return Java Date object
     */
    fun dateFromJavaScriptTimestamp(timestamp: Double): Date {
        return Date(timestamp.toLong())
    }
    
    /**
     * Converts a Java Date to a JavaScript timestamp (milliseconds since epoch)
     * @param date Java Date object
     * @return JavaScript timestamp in milliseconds
     */
    fun javaScriptTimestampFromDate(date: Date): Double {
        return date.time.toDouble()
    }
    
    /**
     * Creates a Range from a single Date (for single date selection)
     * @param date The selected date
     * @return Range with from timestamp and null to timestamp
     */
    fun rangeFromDate(date: Date): Range {
        return Range(
            from = javaScriptTimestampFromDate(date),
            to = null
        )
    }
    
    /**
     * Creates a Range from two dates (for range selection)
     * @param fromDate The start date of the range
     * @param toDate The end date of the range
     * @return Range with both from and to timestamps
     */
    fun rangeFromDates(fromDate: Date, toDate: Date): Range {
        return Range(
            from = javaScriptTimestampFromDate(fromDate),
            to = javaScriptTimestampFromDate(toDate)
        )
    }
    
    /**
     * Creates a Calendar instance with the specified timezone
     * @param timeZoneOffsetHours Timezone offset in hours
     * @return Calendar instance with the specified timezone
     */
    fun createCalendar(timeZoneOffsetHours: Double): Calendar {
        val timeZone = TimeZone.getTimeZone("GMT${if (timeZoneOffsetHours >= 0) "+" else ""}${timeZoneOffsetHours.toInt()}")
        return Calendar.getInstance(timeZone)
    }
    
    /**
     * Gets the start of day for a given date
     * @param date Input date
     * @param timeZoneOffsetHours Timezone offset in hours
     * @return Date representing the start of the day
     */
    fun startOfDay(date: Date, timeZoneOffsetHours: Double = 0.0): Date {
        val calendar = createCalendar(timeZoneOffsetHours)
        calendar.time = date
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        return calendar.time
    }
    
    /**
     * Gets the end of day for a given date
     * @param date Input date
     * @param timeZoneOffsetHours Timezone offset in hours
     * @return Date representing the end of the day
     */
    fun endOfDay(date: Date, timeZoneOffsetHours: Double = 0.0): Date {
        val calendar = createCalendar(timeZoneOffsetHours)
        calendar.time = date
        calendar.set(Calendar.HOUR_OF_DAY, 23)
        calendar.set(Calendar.MINUTE, 59)
        calendar.set(Calendar.SECOND, 59)
        calendar.set(Calendar.MILLISECOND, 999)
        return calendar.time
    }
    
    /**
     * Adds days to a date
     * @param date Base date
     * @param days Number of days to add (can be negative)
     * @param timeZoneOffsetHours Timezone offset in hours
     * @return New date with days added
     */
    fun addDays(date: Date, days: Int, timeZoneOffsetHours: Double = 0.0): Date {
        val calendar = createCalendar(timeZoneOffsetHours)
        calendar.time = date
        calendar.add(Calendar.DAY_OF_MONTH, days)
        return calendar.time
    }
    
    /**
     * Adds months to a date
     * @param date Base date
     * @param months Number of months to add (can be negative)
     * @param timeZoneOffsetHours Timezone offset in hours
     * @return New date with months added
     */
    fun addMonths(date: Date, months: Int, timeZoneOffsetHours: Double = 0.0): Date {
        val calendar = createCalendar(timeZoneOffsetHours)
        calendar.time = date
        calendar.add(Calendar.MONTH, months)
        return calendar.time
    }
} 