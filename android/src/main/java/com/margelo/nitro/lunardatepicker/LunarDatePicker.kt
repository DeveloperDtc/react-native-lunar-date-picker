package com.margelo.nitro.lunardatepicker

import com.facebook.proguard.annotations.DoNotStrip
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@DoNotStrip
class LunarDatePicker : HybridLunarDatePickerSpec() {
    
    companion object {
        private const val TAG = "LunarDatePicker"
    }
    
    // MARK: - Properties
    private val coordinator: LunarDatePickerCoordinator by lazy {
        LunarDatePickerCoordinator()
    }
    
    // MARK: - HybridLunarDatePickerSpec Implementation
    
    /**
     * Configures the global settings for the date picker
     * @param config Configuration parameters including themes, languages, etc.
     */
    override fun configure(config: ConfigParams) {
        try {
            // Validate configuration before applying
            validateConfiguration(config)
            
            // Apply configuration to coordinator
            coordinator.configure(config)
            
            Log.d(TAG, "Configuration applied successfully")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to configure: ${e.message}", e)
            throw LunarDatePickerException.InvalidConfiguration(e.message ?: "Invalid configuration")
        }
    }
    
    /**
     * Presents the date picker with the specified parameters
     * @param params Presentation parameters including mode, theme, language, etc.
     */
    override fun present(params: PresentParams) {
        try {
            // Validate presentation parameters
            validatePresentationParams(params)
            
            // Ensure we're presenting on main thread
            CoroutineScope(Dispatchers.Main).launch {
                coordinator.present(params)
            }
            
            Log.d(TAG, "Date picker presented successfully")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to present: ${e.message}", e)
            throw LunarDatePickerException.PresentationFailed(e.message ?: "Presentation failed")
        }
    }
    
    // MARK: - Private Methods
    
    /**
     * Validates the configuration parameters
     * @param config Configuration to validate
     * @throws LunarDatePickerException.InvalidConfiguration if validation fails
     */
    private fun validateConfiguration(config: ConfigParams) {
        // Validate themes
        config.themes.forEach { (_, theme) ->
            validateHexColor(theme.backgroundColor, "backgroundColor")
            validateHexColor(theme.titleColor, "titleColor")
            validateHexColor(theme.cancelColor, "cancelColor")
            validateHexColor(theme.dateLabelColor, "dateLabelColor")
            validateHexColor(theme.lunarDateLabelColor, "lunarDateLabelColor")
            validateHexColor(theme.selectedTextColor, "selectedTextColor")
            validateHexColor(theme.weekendLabelColor, "weekendLabelColor")
            validateHexColor(theme.specialDayLabelColor, "specialDayLabelColor")
            validateHexColor(theme.monthLabelColor, "monthLabelColor")
            validateHexColor(theme.weekViewBackgroundColor, "weekViewBackgroundColor")
            validateHexColor(theme.selectedBackgroundColor, "selectedBackgroundColor")
            validateHexColor(theme.rangeBackgroundColor, "rangeBackgroundColor")
        }
        
        // Validate languages
        config.languages.forEach { (_, language) ->
            if (language.weekdayNames.size != 7) {
                throw LunarDatePickerException.InvalidConfiguration("Weekday names must contain exactly 7 items")
            }
            if (language.monthNames.size != 12) {
                throw LunarDatePickerException.InvalidConfiguration("Month names must contain exactly 12 items")
            }
        }
    }
    
    /**
     * Validates the presentation parameters
     * @param params Presentation parameters to validate
     * @throws LunarDatePickerException.InvalidConfiguration if validation fails
     */
    private fun validatePresentationParams(params: PresentParams) {
        // Validate date ranges if provided
        val minimumDate = params.minimumDate
        val maximumDate = params.maximumDate
        
        if (minimumDate != null && maximumDate != null) {
            if (minimumDate >= maximumDate) {
                throw LunarDatePickerException.InvalidConfiguration("Minimum date must be less than maximum date")
            }
        }
        
        // Validate initial value if provided
        params.initialValue?.let { initialValue ->
            val toDate = initialValue.to
            if (toDate != null && initialValue.from > toDate) {
                throw LunarDatePickerException.InvalidConfiguration("Initial value 'from' date must be less than or equal to 'to' date")
            }
        }
    }
    
    /**
     * Validates if a string is a valid hex color
     * @param hex Hex color string to validate
     * @param fieldName Name of the field for error messaging
     * @throws LunarDatePickerException.InvalidConfiguration if not a valid hex color
     */
    private fun validateHexColor(hex: String, fieldName: String) {
        val hexRegex = "^#([A-Fa-f0-9]{6}|[A-Fa-f0-9]{8})$".toRegex()
        if (!hexRegex.matches(hex)) {
            throw LunarDatePickerException.InvalidConfiguration("Invalid hex color for $fieldName: $hex")
        }
    }
}
