package com.example.cinqueminutidivita.reminder

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.LocalTime
import java.time.ZonedDateTime
import javax.inject.Inject
import javax.inject.Singleton

interface ReminderScheduler {
  fun schedule(at: ZonedDateTime)

  fun cancel()
}

/** The next occurrence of [time] strictly after [now]. */
fun nextTrigger(time: LocalTime, now: ZonedDateTime): ZonedDateTime {
  val today = ZonedDateTime.of(now.toLocalDate(), time, now.zone)
  return if (today.isAfter(now)) today else ZonedDateTime.of(now.toLocalDate().plusDays(1), time, now.zone)
}

fun Context.canScheduleExactAlarms(): Boolean =
  Build.VERSION.SDK_INT < Build.VERSION_CODES.S ||
    getSystemService(AlarmManager::class.java).canScheduleExactAlarms()

@Singleton
class AlarmReminderScheduler @Inject constructor(@param:ApplicationContext private val context: Context) :
  ReminderScheduler {
  private val alarmManager = context.getSystemService(AlarmManager::class.java)

  override fun schedule(at: ZonedDateTime) {
    val triggerAtMillis = at.toInstant().toEpochMilli()
    if (context.canScheduleExactAlarms()) {
      alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent())
    } else {
      // Exact alarms not granted by the user: fall back to an alarm that may be delayed.
      alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent())
    }
  }

  override fun cancel() = alarmManager.cancel(pendingIntent())

  private fun pendingIntent(): PendingIntent =
    PendingIntent.getBroadcast(
      context,
      REQUEST_CODE,
      Intent(context, ReminderReceiver::class.java),
      PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
    )

  private companion object {
    const val REQUEST_CODE = 1
  }
}
