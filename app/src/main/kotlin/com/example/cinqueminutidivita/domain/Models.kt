package com.example.cinqueminutidivita.domain

import java.time.LocalDate
import java.time.LocalTime

data class Reading(
  val id: String,
  val number: Int,
  val sourceTitle: String,
  val author: String?,
  val title: String,
  val text: String,
)

/** A reading with the user's note; [completedOn] is null until the user confirms it. */
data class ReadingEntry(val reading: Reading, val note: String, val completedOn: LocalDate?)

sealed interface TodayReading {
  data object NoReadings : TodayReading

  data object AllCompleted : TodayReading

  /** Not yet confirmed: it is proposed again every day until it is completed. */
  data class Pending(val entry: ReadingEntry) : TodayReading

  /** Confirmed today: the next reading is proposed from tomorrow. */
  data class Completed(val entry: ReadingEntry) : TodayReading
}

/** The daily reminder is only useful while there is still something to read today. */
val TodayReading.needsReminder: Boolean
  get() = this !is TodayReading.Completed && this !is TodayReading.AllCompleted

fun resolveTodayReading(
  completedToday: ReadingEntry?,
  nextPending: ReadingEntry?,
  hasReadings: Boolean,
): TodayReading =
  when {
    completedToday != null -> TodayReading.Completed(completedToday)
    nextPending != null -> TodayReading.Pending(nextPending)
    hasReadings -> TodayReading.AllCompleted
    else -> TodayReading.NoReadings
  }

/** [time] is null until the user chooses it during onboarding. */
data class ReminderSettings(val time: LocalTime? = null, val enabled: Boolean = true) {
  val isConfigured: Boolean get() = time != null
}
