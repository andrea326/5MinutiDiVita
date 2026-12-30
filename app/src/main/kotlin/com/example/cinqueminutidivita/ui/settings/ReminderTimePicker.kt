package com.example.cinqueminutidivita.ui.settings

import android.text.format.DateFormat
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.example.cinqueminutidivita.R
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

val DefaultReminderTime: LocalTime = LocalTime.of(8, 0)

fun LocalTime.formatShort(): String = format(DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT))

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun rememberReminderTimePickerState(initial: LocalTime): TimePickerState {
  val is24Hour = DateFormat.is24HourFormat(LocalContext.current)
  return rememberTimePickerState(initialHour = initial.hour, initialMinute = initial.minute, is24Hour = is24Hour)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReminderTimePickerDialog(initial: LocalTime, onConfirm: (LocalTime) -> Unit, onDismiss: () -> Unit) {
  val state = rememberReminderTimePickerState(initial)
  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(stringResource(R.string.settings_time_dialog_title)) },
    text = { TimePicker(state = state) },
    confirmButton = {
      TextButton(onClick = { onConfirm(LocalTime.of(state.hour, state.minute)) }) {
        Text(stringResource(R.string.action_ok))
      }
    },
    dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) } },
  )
}
