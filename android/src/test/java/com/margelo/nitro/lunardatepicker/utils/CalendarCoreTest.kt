package com.margelo.nitro.lunardatepicker.utils

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZoneOffset
import kotlin.math.roundToInt
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class CalendarCoreTest {
  private val fixture by lazy {
    javaClass.getResourceAsStream("/date-cases.json")!!.bufferedReader().use { it.readText() }
  }

  @Test
  fun mapsInstantsToFixtureCalendarDaysAcrossOffsetsAndDst() {
    val cases = Regex("""\{[^{}]*"instant"\s*:\s*"([^"]+)"[^{}]*"expectedDate"\s*:\s*"([^"]+)"[^{}]*\}""")
    val expectedCaseCount = 6
    val matches = cases.findAll(fixture).toList()
    assertEquals(expectedCaseCount, matches.size)

    matches.forEach { match ->
      val block = match.value
      val instant = Instant.parse(match.groupValues[1])
      val expectedDate = match.groupValues[2]
      val timeZoneId = Regex(""""timeZoneId"\s*:\s*"([^"]+)"""").find(block)?.groupValues?.get(1)
      val offset = Regex(""""offsetHours"\s*:\s*(-?[0-9.]+)""").find(block)?.groupValues?.get(1)?.toDouble()
      val timeZone = timeZoneId?.let(ZoneId::of)
        ?: ZoneOffset.ofTotalSeconds(((offset ?: error("Missing fixture timezone")) * 3600).roundToInt())

      assertEquals(expectedDate, CalendarDateCodec.localDateAtInstant(instant, timeZone).toString())

      val expectedHour = Regex(""""expectedHour"\s*:\s*(\d+)""").find(block)?.groupValues?.get(1)?.toInt()
      val expectedMinute = Regex(""""expectedMinute"\s*:\s*(\d+)""").find(block)?.groupValues?.get(1)?.toInt()
      if (expectedHour != null) {
        val localTime = instant.atZone(timeZone)
        assertEquals(expectedHour, localTime.hour)
        assertEquals(expectedMinute, localTime.minute)
      }
    }
  }

  @Test
  fun strictDateCodecRoundTripsCalendarStringsWithoutTimezoneConversion() {
    val date = CalendarDateCodec.dateFromString("29/02/2024")
    assertNotNull(date)
    assertEquals(LocalDate.of(2024, 2, 29), date)
    assertEquals("29/02/2024", CalendarDateCodec.stringFromDate(date!!))
    assertEquals(null, CalendarDateCodec.dateFromString("29/02/2023"))
  }

  @Test
  fun lunarCalculatorMatchesBoundaryLeapMonthAndFractionalOffsetFixtures() {
    val cases = Regex(
      """\{\s*"date"\s*:\s*"([^"]+)"\s*,\s*"offsetHours"\s*:\s*(-?[0-9.]+)\s*,\s*"expected"\s*:\s*\{\s*"day"\s*:\s*(\d+)\s*,\s*"month"\s*:\s*(\d+)\s*,\s*"year"\s*:\s*(\d+)\s*\}\s*,\s*(?:"note"\s*:\s*"[^"]+"\s*,?\s*)?(?:"source"\s*:\s*"[^"]+"\s*)?\}"""
    )
    val matches = cases.findAll(fixture).toList()
    assertEquals(11, matches.size)

    matches.forEach { match ->
      val date = CalendarDateCodec.dateFromString(match.groupValues[1])!!
      val actual = LunarCalculator.calculate(
        day = date.dayOfMonth,
        month = date.monthValue,
        year = date.year,
        timeZoneOffsetHours = match.groupValues[2].toDouble()
      )
      assertEquals(LunarDate(match.groupValues[3].toInt(), match.groupValues[4].toInt(), match.groupValues[5].toInt()), actual)
    }
  }
}
