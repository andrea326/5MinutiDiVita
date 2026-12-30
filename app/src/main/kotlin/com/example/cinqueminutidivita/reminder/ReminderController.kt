package com.example.cinqueminutidivita.reminder

import com.example.cinqueminutidivita.data.ReadingRepository
import com.example.cinqueminutidivita.data.SettingsRepository
import com.example.cinqueminutidivita.domain.TimeProvider
import com.example.cinqueminutidivita.domain.needsReminder
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.first

/** Keeps the scheduled alarm in sync with the saved reminder settings. */
@Singleton
class ReminderController
@Inject
constructor(
  private val settings: SettingsRepository,
  private val readings: ReadingRepository,
  private val scheduler: ReminderScheduler,
  private val notificationHelper: NotificationHelper,
  private val time: TimeProvider,
) {
  /** Notifies only if today's reading is still to be read, then schedules the next day's alarm. */
  suspend fun onAlarmFired() {
    if (readings.observeToday(time.today()).first().needsReminder) {
      notificationHelper.showDailyReading()
    }
    apply()
  }

  /** Schedules the next daily alarm, or cancels it when the reminder is disabled or not configured. */
  suspend fun apply() {
    val reminder = settings.reminder.first()
    val reminderTime = reminder.time
    if (reminder.enabled && reminderTime != null) {
      scheduler.schedule(nextTrigger(reminderTime, time.now()))
    } else {
      scheduler.cancel()
    }
  }
}
