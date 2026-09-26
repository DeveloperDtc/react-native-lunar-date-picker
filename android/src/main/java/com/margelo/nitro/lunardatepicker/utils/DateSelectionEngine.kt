package com.margelo.nitro.lunardatepicker.utils

import com.margelo.nitro.lunardatepicker.models.DateSelection
import java.time.LocalDate

data class DateSelectionResult(
  val selection: DateSelection,
  val isComplete: Boolean,
  val shouldSubmit: Boolean
)

/** Calendar selection rules without fragment, rendering, or callback side effects. */
object DateSelectionEngine {
  fun select(
    current: DateSelection,
    tappedDate: LocalDate,
    isSingleMode: Boolean,
    autoSubmit: Boolean
  ): DateSelectionResult {
    if (isSingleMode) {
      return DateSelectionResult(
        selection = DateSelection(startDate = tappedDate),
        isComplete = true,
        shouldSubmit = autoSubmit
      )
    }

    val start = current.startDate
    val end = current.endDate
    if (autoSubmit) {
      if (start == null || end != null || tappedDate.isBefore(start)) {
        return incomplete(tappedDate)
      }
      return complete(start, tappedDate, shouldSubmit = true)
    }

    if (start == null || end != null) return incomplete(tappedDate)
    val selected = if (tappedDate.isBefore(start)) {
      DateSelection(startDate = tappedDate, endDate = start)
    } else {
      DateSelection(startDate = start, endDate = tappedDate)
    }
    // Keep the existing Android behavior: tapping before a partial initial start
    // swaps the endpoints and completes the range.
    return DateSelectionResult(selected, isComplete = true, shouldSubmit = false)
  }

  private fun incomplete(date: LocalDate) = DateSelectionResult(
    selection = DateSelection(startDate = date),
    isComplete = false,
    shouldSubmit = false
  )

  private fun complete(start: LocalDate, end: LocalDate, shouldSubmit: Boolean) =
    DateSelectionResult(
      selection = DateSelection(startDate = start, endDate = end),
      isComplete = true,
      shouldSubmit = shouldSubmit
    )
}
