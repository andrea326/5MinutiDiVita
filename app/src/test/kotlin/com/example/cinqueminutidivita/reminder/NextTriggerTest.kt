package com.example.cinqueminutidivita.reminder

import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import org.junit.Assert.assertEquals
import org.junit.Test

class NextTriggerTest {
  private val rome = ZoneId.of("Europe/Rome")
  private val eight = LocalTime.of(8, 0)

  private fun at(date: String, time: String) =
    ZonedDateTime.of(LocalDate.parse(date), LocalTime.parse(time), rome)

  @Test
  fun `later today when the time has not passed`() {
    assertEquals(at("2026-03-10", "08:00"), nextTrigger(eight, at("2026-03-10", "07:00")))
  }

  @Test
  fun `tomorrow when the time has passed`() {
    assertEquals(at("2026-03-11", "08:00"), nextTrigger(eight, at("2026-03-10", "09:00")))
  }

  @Test
  fun `tomorrow when the alarm has just fired`() {
    assertEquals(at("2026-03-11", "08:00"), nextTrigger(eight, at("2026-03-10", "08:00")))
  }

  @Test
  fun `rolls over the end of the month`() {
    assertEquals(at("2026-04-01", "08:00"), nextTrigger(eight, at("2026-03-31", "20:00")))
  }

  @Test
  fun `a time skipped by daylight saving moves forward`() {
    val trigger = nextTrigger(LocalTime.of(2, 30), at("2026-03-29", "00:30"))

    assertEquals(LocalTime.of(3, 30), trigger.toLocalTime())
    assertEquals(LocalDate.of(2026, 3, 29), trigger.toLocalDate())
  }
}
