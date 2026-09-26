package com.margelo.nitro.lunardatepicker.services

import java.time.Instant
import java.time.ZoneId
import java.time.ZoneOffset
import org.junit.Assert.assertEquals
import org.junit.Test

class PickerTimeZoneResolverTest {
  @Test
  fun resolvesDeviceZoneAfterFixedOffsetAndKeepsFractionalAndZeroOffsets() {
    var deviceZone = ZoneId.of("America/Los_Angeles")
    val resolver = PickerTimeZoneResolver { deviceZone }

    assertEquals(ZoneOffset.ofHours(7), resolver.resolve(7.0))
    assertEquals(ZoneOffset.UTC, resolver.resolve(0.0))
    assertEquals(ZoneOffset.ofHours(-4), resolver.resolve(-4.0))
    assertEquals(ZoneOffset.ofHoursMinutes(5, 30), resolver.resolve(5.5))
    assertEquals(ZoneOffset.ofHoursMinutes(5, 45), resolver.resolve(5.75))

    assertEquals("America/Los_Angeles", resolver.resolve(null).id)
    deviceZone = ZoneId.of("Asia/Ho_Chi_Minh")
    assertEquals("Asia/Ho_Chi_Minh", resolver.resolve(null).id)
  }

  @Test
  fun keepsDeviceZoneRulesAcrossDstInsteadOfFreezingItsCurrentOffset() {
    val zone = PickerTimeZoneResolver { ZoneId.of("America/New_York") }.resolve(null)
    val beforeTransition = Instant.parse("2026-03-08T06:30:00Z").atZone(zone)
    val afterTransition = Instant.parse("2026-03-08T07:30:00Z").atZone(zone)

    assertEquals(1, beforeTransition.hour)
    assertEquals(-5 * 3600, beforeTransition.offset.totalSeconds)
    assertEquals(3, afterTransition.hour)
    assertEquals(-4 * 3600, afterTransition.offset.totalSeconds)
  }
}
