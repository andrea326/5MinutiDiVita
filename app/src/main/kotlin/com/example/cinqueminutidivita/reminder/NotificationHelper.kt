package com.example.cinqueminutidivita.reminder

import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.cinqueminutidivita.MainActivity
import com.example.cinqueminutidivita.R
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NotificationHelper @Inject constructor(@param:ApplicationContext private val context: Context) {
  fun createChannel() {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
    val channel =
      NotificationChannel(
          CHANNEL_ID,
          context.getString(R.string.notification_channel_name),
          NotificationManager.IMPORTANCE_DEFAULT,
        )
        .apply { description = context.getString(R.string.notification_channel_description) }
    context.getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
  }

  // areNotificationsEnabled() is false when POST_NOTIFICATIONS has not been granted.
  @SuppressLint("MissingPermission")
  fun showDailyReading() {
    val manager = NotificationManagerCompat.from(context)
    if (!manager.areNotificationsEnabled()) return

    val openApp =
      PendingIntent.getActivity(
        context,
        0,
        Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
      )
    val notification =
      NotificationCompat.Builder(context, CHANNEL_ID)
        .setSmallIcon(R.drawable.ic_notification)
        .setContentTitle(context.getString(R.string.notification_title))
        .setContentText(context.getString(R.string.notification_text))
        .setContentIntent(openApp)
        .setAutoCancel(true)
        .setCategory(NotificationCompat.CATEGORY_REMINDER)
        .build()
    manager.notify(NOTIFICATION_ID, notification)
  }

  /** Removes the reminder from the notification shade, e.g. once the reading has been confirmed. */
  fun cancelDailyReading() {
    NotificationManagerCompat.from(context).cancel(NOTIFICATION_ID)
  }

  private companion object {
    const val CHANNEL_ID = "daily_reading"
    const val NOTIFICATION_ID = 1
  }
}
