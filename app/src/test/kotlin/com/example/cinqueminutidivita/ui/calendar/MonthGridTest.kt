package com.example.cinqueminutidivita.ui.calendar

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MonthGridTest {
  // February 2026 starts on a Sunday and has 28 days.
  private val february = YearMonth.of(2026, 2)

  @Test
  fun `weeks starting on monday pad the first and last row`() {
    val grid = monthGrid(february, DayOfWeek.MONDAY)

    assertEquals(5, grid.size)
    assertEquals(listOf(7, 7, 7, 7, 7), grid.map { it.size })
    assertEquals(6, grid[0].count { it == null })
    assertEquals(LocalDate.of(2026, 2, 1), grid[0][6])
    assertEquals(LocalDate.of(2026, 2, 28), grid[4][5])
    assertNull(grid[4][6])
  }

  @Test
  fun `weeks starting on sunday fit exactly in four rows`() {
    val grid = monthGrid(february, DayOfWeek.SUNDAY)

    assertEquals(4, grid.size)
    assertEquals(LocalDate.of(2026, 2, 1), grid[0][0])
    assertEquals(LocalDate.of(2026, 2, 28), grid[3][6])
  }

  @Test
  fun `every day of the month appears once`() {
    val days = monthGrid(YearMonth.of(2026, 3), DayOfWeek.MONDAY).flatten().filterNotNull()

    assertEquals((1..31).map { LocalDate.of(2026, 3, it) }, days)
  }
}
