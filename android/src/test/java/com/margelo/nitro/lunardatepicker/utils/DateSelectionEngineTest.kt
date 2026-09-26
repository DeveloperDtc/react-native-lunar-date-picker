package com.margelo.nitro.lunardatepicker.utils

import com.margelo.nitro.lunardatepicker.models.DateSelection
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DateSelectionEngineTest {
  private val day10 = LocalDate.of(2026, 9, 10)
  private val day12 = LocalDate.of(2026, 9, 12)
  private val day15 = LocalDate.of(2026, 9, 15)

  @Test
  fun singleManualWaitsForConfirmAndSingleAutomaticSubmitsOnTap() {
    val manual = DateSelectionEngine.select(DateSelection(), day12, true, autoSubmit = false)
    val automatic = DateSelectionEngine.select(DateSelection(), day12, true, autoSubmit = true)

    assertEquals(DateSelection(day12), manual.selection)
    assertTrue(manual.isComplete)
    assertFalse(manual.shouldSubmit)
    assertTrue(automatic.shouldSubmit)
  }

  @Test
  fun automaticRangeStartsResetsAndSubmitsOnlyAfterAValidEndTap() {
    val start = DateSelectionEngine.select(DateSelection(), day12, false, autoSubmit = true)
    val resetBeforeStart = DateSelectionEngine.select(start.selection, day10, false, autoSubmit = true)
    val completeSameDay = DateSelectionEngine.select(resetBeforeStart.selection, day10, false, autoSubmit = true)
    val startsAgainAfterCompletion = DateSelectionEngine.select(completeSameDay.selection, day15, false, autoSubmit = true)

    assertEquals(DateSelection(day12), start.selection)
    assertFalse(start.shouldSubmit)
    assertEquals(DateSelection(day10), resetBeforeStart.selection)
    assertFalse(resetBeforeStart.shouldSubmit)
    assertEquals(DateSelection(day10, day10), completeSameDay.selection)
    assertTrue(completeSameDay.shouldSubmit)
    assertEquals(DateSelection(day15), startsAgainAfterCompletion.selection)
    assertFalse(startsAgainAfterCompletion.shouldSubmit)
  }

  @Test
  fun manualRangeKeepsAndroidSwapAndInclusiveEndpoints() {
    val initialOnlyFrom = DateSelection(startDate = day12)
    val earlier = DateSelectionEngine.select(initialOnlyFrom, day10, false, autoSubmit = false)
    val later = DateSelectionEngine.select(initialOnlyFrom, day15, false, autoSubmit = false)
    val same = DateSelectionEngine.select(initialOnlyFrom, day12, false, autoSubmit = false)
    val restart = DateSelectionEngine.select(later.selection, day10, false, autoSubmit = false)

    assertEquals(DateSelection(day10, day12), earlier.selection)
    assertEquals(DateSelection(day12, day15), later.selection)
    assertEquals(DateSelection(day12, day12), same.selection)
    assertTrue(earlier.isComplete)
    assertFalse(earlier.shouldSubmit)
    assertEquals(DateSelection(day10), restart.selection)
    assertFalse(restart.isComplete)
  }
}
