package com.margelo.nitro.lunardatepicker.utils

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.ResolverStyle

/** Operations on calendar dates; date strings are not instants and carry no zone. */
object CalendarDateCodec {
  private val formatter = DateTimeFormatter.ofPattern("dd/MM/uuuu")
    .withResolverStyle(ResolverStyle.STRICT)

  fun dateFromString(value: String): LocalDate? = runCatching {
    LocalDate.parse(value, formatter)
  }.getOrNull()

  fun stringFromDate(value: LocalDate): String = formatter.format(value)

  fun localDateAtInstant(instant: Instant, timeZone: ZoneId): LocalDate =
    instant.atZone(timeZone).toLocalDate()
}
