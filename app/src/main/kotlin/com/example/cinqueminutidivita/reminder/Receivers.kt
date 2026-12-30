package com.example.cinqueminutidivita.reminder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/** Hilt cannot inject BroadcastReceivers written in Kotlin, so they read their dependencies from here. */
@EntryPoint
@InstallIn(SingletonComponent::class)
interface ReminderEntryPoint {
  fun reminderController(): ReminderController
}

private fun Context.reminderEntryPoint(): ReminderEntryPoint =
  EntryPointAccessors.fromApplication(applicationContext, ReminderEntryPoint::class.java)

/** Runs [block] off the main thread while keeping the receiver alive until it completes. */
private fun BroadcastReceiver.launchAsync(block: suspend () -> Unit) {
  val pendingResult = goAsync()
  CoroutineScope(SupervisorJob() + Dispatchers.Default).launch {
    try {
      block()
    } finally {
      pendingResult.finish()
    }
  }
}

/** Fired by the daily alarm: notifies if today's reading is not read yet and schedules the next alarm. */
class ReminderReceiver : BroadcastReceiver() {
  override fun onReceive(context: Context, intent: Intent) {
    val entryPoint = context.reminderEntryPoint()
    launchAsync { entryPoint.reminderController().onAlarmFired() }
  }
}

/** Alarms are lost on reboot, app update and when the clock or time zone changes: schedule again. */
class RescheduleReceiver : BroadcastReceiver() {
  override fun onReceive(context: Context, intent: Intent) {
    if (intent.action !in RESCHEDULE_ACTIONS) return
    val entryPoint = context.reminderEntryPoint()
    launchAsync { entryPoint.reminderController().apply() }
  }

  private companion object {
    val RESCHEDULE_ACTIONS =
      setOf(
        Intent.ACTION_BOOT_COMPLETED,
        Intent.ACTION_MY_PACKAGE_REPLACED,
        Intent.ACTION_TIME_CHANGED,
        Intent.ACTION_TIMEZONE_CHANGED,
        "android.app.action.SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED",
      )
  }
}
