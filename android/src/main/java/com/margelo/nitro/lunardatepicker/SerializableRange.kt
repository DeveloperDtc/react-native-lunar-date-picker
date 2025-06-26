package com.margelo.nitro.lunardatepicker

import java.io.Serializable

/**
 * Serializable wrapper for Range class
 */
data class SerializableRange(
    val from: Double,
    val to: Double?
) : Serializable {
    
    /**
     * Converts to Range
     */
    fun toRange(): Range = Range(from, to)
    
    companion object {
        /**
         * Creates SerializableRange from Range
         */
        fun fromRange(range: Range): SerializableRange {
            return SerializableRange(range.from, range.to)
        }
    }
} 