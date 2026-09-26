package com.margelo.nitro.lunardatepicker.services

import java.time.ZoneId
import java.time.ZoneOffset
import kotlin.math.roundToInt

/** Resolves the zone once at the boundary of a picker presentation. */
class PickerTimeZoneResolver(
  private val deviceTimeZoneProvider: () -> ZoneId = ZoneId::systemDefault
) {
  fun resolve(offsetHours: Double?): ZoneId {
    if (offsetHours == null) return deviceTimeZoneProvider()
    return ZoneOffset.ofTotalSeconds((offsetHours * SECONDS_PER_HOUR).roundToInt())
  }

  private companion object {
    const val SECONDS_PER_HOUR = 3600.0
  }
}
