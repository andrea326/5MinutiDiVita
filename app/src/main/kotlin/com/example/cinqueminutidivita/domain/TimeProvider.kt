package com.example.cinqueminutidivita.domain

import java.time.Duration
import java.time.LocalDate
import java.time.ZonedDateTime
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flow

interface TimeProvider {
  fun now(): ZonedDateTime

  fun today(): LocalDate = now().toLocalDate()
}

/** Reads the current time zone on every call, so time zone changes are picked up. */
@Singleton
class SystemTimeProvider @Inject constructor() : TimeProvider {
  override fun now(): ZonedDateTime = ZonedDateTime.now()
}

/** Emits today's date and emits again at every midnight while collected. */
fun TimeProvider.todayFlow(): Flow<LocalDate> =
  flow {
      while (true) {
        val now = now()
        emit(now.toLocalDate())
        val nextMidnight = now.toLocalDate().plusDays(1).atStartOfDay(now.zone)
        delay(Duration.between(now, nextMidnight).toMillis() + 1)
      }
    }
    .distinctUntilChanged()
