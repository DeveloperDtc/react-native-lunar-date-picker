//
//  DateConverter.swift
//  LunarDatePicker
//
//  Utility for converting between JavaScript timestamps and Swift Date objects
//

import Foundation

/// Protocol for date conversion operations
protocol DateConverting {
    func dateFromJavaScriptTimestamp(_ timestamp: Double) -> Date
    func javaScriptTimestampFromDate(_ date: Date) -> Double
    func rangeFromDates(from: Date, to: Date) -> Range
    func rangeFromDate(_ date: Date) -> Range
}

/// Default implementation of DateConverting protocol
struct DateConverter: DateConverting {
    
    // MARK: - Constants
    
    private let millisecondsPerSecond: Double = 1000.0
    
    // MARK: - DateConverting
    
    /// Converts JavaScript timestamp (milliseconds since epoch) to Swift Date
    /// - Parameter timestamp: JavaScript timestamp in milliseconds
    /// - Returns: Corresponding Swift Date object
    func dateFromJavaScriptTimestamp(_ timestamp: Double) -> Date {
        return Date(timeIntervalSince1970: timestamp / millisecondsPerSecond)
    }
    
    /// Converts Swift Date to JavaScript timestamp (milliseconds since epoch)
    /// - Parameter date: Swift Date object
    /// - Returns: JavaScript timestamp in milliseconds
    func javaScriptTimestampFromDate(_ date: Date) -> Double {
        return date.timeIntervalSince1970 * millisecondsPerSecond
    }
    
    /// Creates a Range object from two dates
    /// - Parameters:
    ///   - from: Start date
    ///   - to: End date
    /// - Returns: Range object with converted timestamps
    func rangeFromDates(from: Date, to: Date) -> Range {
        return Range(
            from: javaScriptTimestampFromDate(from),
            to: javaScriptTimestampFromDate(to)
        )
    }
    
    /// Creates a Range object from a single date (for single date selection)
    /// - Parameter date: Selected date
    /// - Returns: Range object with only 'from' date set
    func rangeFromDate(_ date: Date) -> Range {
        return Range(
            javaScriptTimestampFromDate(date),
            nil
        )
    }
} 