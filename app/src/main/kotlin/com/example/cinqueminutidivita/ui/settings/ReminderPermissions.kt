package com.example.cinqueminutidivita.ui.settings

import android.Manifest
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.app.NotificationManagerCompat
import androidx.core.net.toUri
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.example.cinqueminutidivita.R
import com.example.cinqueminutidivita.reminder.canScheduleExactAlarms

@Stable
class ReminderPermissions
internal constructor(
  val notificationsAllowed: Boolean,
  val exactAlarmsAllowed: Boolean,
  val requestNotifications: () -> Unit,
  val openExactAlarmSettings: () -> Unit,
)

/** Tracks the permissions the reminder needs, re-checking them when the app comes back to the foreground. */
@Composable
fun rememberReminderPermissions(): ReminderPermissions {
  val context = LocalContext.current
  var notificationsAllowed by remember { mutableStateOf(NotificationManagerCompat.from(context).areNotificationsEnabled()) }
  var exactAlarmsAllowed by remember { mutableStateOf(context.canScheduleExactAlarms()) }
  var alreadyRequested by rememberSaveable { mutableStateOf(false) }

  val launcher =
    rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
      notificationsAllowed = granted
    }

  LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
    notificationsAllowed = NotificationManagerCompat.from(context).areNotificationsEnabled()
    exactAlarmsAllowed = context.canScheduleExactAlarms()
  }

  return ReminderPermissions(
    notificationsAllowed = notificationsAllowed,
    exactAlarmsAllowed = exactAlarmsAllowed,
    requestNotifications = {
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !alreadyRequested) {
        alreadyRequested = true
        launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
      } else {
        // The system no longer shows the dialog (or notifications are blocked below Android 13).
        context.openNotificationSettings()
      }
    },
    openExactAlarmSettings = { context.openExactAlarmSettings() },
  )
}

private fun Context.openNotificationSettings() {
  val intent =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, packageName)
    } else {
      Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, "package:$packageName".toUri())
    }
  startActivity(intent)
}

private fun Context.openExactAlarmSettings() {
  if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
    startActivity(
      Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, "package:$packageName".toUri())
    )
  }
}

@Composable
fun ReminderPermissionCards(permissions: ReminderPermissions, modifier: Modifier = Modifier) {
  Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
    if (!permissions.notificationsAllowed) {
      PermissionCard(
        title = R.string.permission_notifications_title,
        description = R.string.permission_notifications_description,
        action = R.string.permission_notifications_action,
        onAction = permissions.requestNotifications,
      )
    }
    if (!permissions.exactAlarmsAllowed) {
      PermissionCard(
        title = R.string.permission_exact_alarm_title,
        description = R.string.permission_exact_alarm_description,
        action = R.string.permission_exact_alarm_action,
        onAction = permissions.openExactAlarmSettings,
      )
    }
  }
}

@Composable
private fun PermissionCard(title: Int, description: Int, action: Int, onAction: () -> Unit) {
  Card(
    modifier = Modifier.fillMaxWidth(),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Text(stringResource(title), style = MaterialTheme.typography.titleSmall)
      Text(
        stringResource(description),
        modifier = Modifier.padding(vertical = 8.dp),
        style = MaterialTheme.typography.bodyMedium,
      )
      Button(onClick = onAction) { Text(stringResource(action)) }
    }
  }
}
