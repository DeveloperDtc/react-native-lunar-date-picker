package com.margelo.nitro.lunardatepicker

// Module imports
import android.util.Log
import com.facebook.proguard.annotations.DoNotStrip
import com.margelo.nitro.lunardatepicker.constants.DataConstants
import com.margelo.nitro.lunardatepicker.coordinators.LunarDatePickerCoordinator
import com.margelo.nitro.lunardatepicker.exceptions.LunarDatePickerException
import com.margelo.nitro.lunardatepicker.utils.DateConverter
import com.margelo.nitro.lunardatepicker.utils.MemoryOptimizer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import com.margelo.nitro.NitroModules

@DoNotStrip
class LunarDatePicker : HybridLunarDatePickerSpec() {

  companion object {
    private const val TAG = DataConstants.LogTags.MAIN
  }

  // MARK: - Properties
  private val coordinator: LunarDatePickerCoordinator by lazy {
    LunarDatePickerCoordinator()
  }
  private val dateConverter: DateConverter by lazy {
    DateConverter()
  }
  // MARK: - HybridLunarDatePickerSpec Implementation

  /**
   * Configures the global settings for the date picker
   * @param config Configuration parameters including themes, languages, etc.
   */
  override fun configure(config: LDP_ConfigParams) {
    try {
      

      // Apply configuration to coordinator
      coordinator.configure(config)

      // Initialize performance optimizations
      initializePerformanceOptimizations()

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
  override fun present(params: LDP_PresentParams) {
    try {
      // Capture the complete config and timezone once for this presentation.
      val presentationContext = coordinator.createPresentationContext(params)
      validatePresentationParams(params)

      // Ensure we're presenting on main thread
      CoroutineScope(Dispatchers.Main).launch {
        coordinator.present(params, presentationContext, ::loadImage)
      }

      Log.d(TAG, "Date picker presented successfully")
    } catch (e: Exception) {
      Log.e(TAG, "Failed to present: ${e.message}", e)
      throw LunarDatePickerException.PresentationFailed(e.message ?: "Presentation failed")
    }
  }

  

  // MARK: - Private Methods

  /**
   * Initializes performance optimizations including object pooling and caching
   */
  private fun initializePerformanceOptimizations() {
    try {
      // Preload object pools for better memory management
      MemoryOptimizer.preloadObjectPools()

      val configuredTimeZone = coordinator.resolveConfiguredTimeZone()

      // Preload lunar date cache for faster calculations
      MemoryOptimizer.preloadLunarDateCache(dateConverter, configuredTimeZone)

      

      Log.d(TAG, "Performance optimizations initialized")
    } catch (e: Exception) {
      Log.w(TAG, "Failed to initialize performance optimizations", e)
      // Continue without optimizations - don't fail configuration
    }
  }

  

  /**
   * Validates the presentation parameters
   * @param params Presentation parameters to validate
   * @throws LunarDatePickerException.InvalidConfiguration if validation fails
   */
  private fun validatePresentationParams(params: LDP_PresentParams) {
    
    // DD/MM/YYYY values are calendar dates, so validation compares LocalDate values directly.
    // Validate date ranges if provided
    val minimumDateString = params.minimumDate
    val maximumDateString = params.maximumDate

    if (minimumDateString != null && maximumDateString != null) {
      val minimumDate = dateConverter.dateFromString(minimumDateString)
      val maximumDate = dateConverter.dateFromString(maximumDateString)

      if (minimumDate == null) {
        throw LunarDatePickerException.InvalidConfiguration("Invalid minimum date format. Expected DD/MM/YYYY")
      }
      if (maximumDate == null) {
        throw LunarDatePickerException.InvalidConfiguration("Invalid maximum date format. Expected DD/MM/YYYY")
      }

      if (minimumDate > maximumDate) {
        throw LunarDatePickerException.InvalidConfiguration("Minimum date must not be after maximum date")
      }
    }

    // Validate initial value if provided
    params.initialValue?.let { initialValue ->
      val fromDate = dateConverter.dateFromString(initialValue.from)
      if (fromDate == null) {
        throw LunarDatePickerException.InvalidConfiguration("Invalid initial value 'from' date format. Expected DD/MM/YYYY")
      }

      initialValue.to?.let { toDateString ->
        val toDate = dateConverter.dateFromString(toDateString)
        if (toDate == null) {
          throw LunarDatePickerException.InvalidConfiguration("Invalid initial value 'to' date format. Expected DD/MM/YYYY")
        }
        if (fromDate > toDate) {
          throw LunarDatePickerException.InvalidConfiguration("Initial value 'from' date must be less than or equal to 'to' date")
        }
      }
    }
  }

  /**
   * Loads an image from various sources (URL, local file, or resource)
   * @param source The asset source information
   * @param callback Callback called with the loaded bitmap
   */
  fun loadImage(source: LDP_NativeAssetSource?, callback: (android.graphics.Bitmap?) -> Unit) {
    if (source == null) {
      callback(null)
      return
    }

    val uri = source.uri
    CoroutineScope(Dispatchers.IO).launch {
      try {
        val bitmap = when {
          uri.startsWith("http://") || uri.startsWith("https://") -> {
            val url = java.net.URL(uri)
            val connection = url.openConnection() as java.net.HttpURLConnection
            connection.doInput = true
            connection.connect()
            val input = connection.inputStream
            android.graphics.BitmapFactory.decodeStream(input)
          }
          uri.startsWith("file://") -> {
            val path = uri.substring(7)
            android.graphics.BitmapFactory.decodeFile(path)
          }
          else -> {
            // Try to load as resource
            val context = NitroModules.applicationContext
            val resourceId = context?.let { ctx ->
              val resId = ctx.resources.getIdentifier(uri, "drawable", ctx.packageName)
              if (resId == 0) ctx.resources.getIdentifier(uri, "mipmap", ctx.packageName) else resId
            } ?: 0
            
            if (resourceId != 0 && context != null) {
              android.graphics.BitmapFactory.decodeResource(context.resources, resourceId)
            } else {
              // Try as direct file path if not a resource
              android.graphics.BitmapFactory.decodeFile(uri)
            }
          }
        }
        CoroutineScope(Dispatchers.Main).launch {
          callback(bitmap)
        }
      } catch (e: Exception) {
        Log.e(TAG, "Failed to load image: ${e.message}", e)
        CoroutineScope(Dispatchers.Main).launch {
          callback(null)
        }
      }
    }
  }
}
