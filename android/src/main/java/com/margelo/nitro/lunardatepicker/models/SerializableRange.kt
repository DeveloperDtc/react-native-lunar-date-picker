package com.margelo.nitro.lunardatepicker.models

import java.io.Serializable
import com.margelo.nitro.lunardatepicker.Range

/**
 * Serializable wrapper for Range class
 */
data class SerializableRange(
    val from: String, // YYYY-MM-DD format
    val to: String?   // YYYY-MM-DD format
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