package com.example.cinqueminutidivita.ui.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ListItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.cinqueminutidivita.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(modifier: Modifier = Modifier, viewModel: SettingsViewModel = hiltViewModel()) {
  val reminder by viewModel.reminder.collectAsStateWithLifecycle()
  val permissions = rememberReminderPermissions()
  var showTimePicker by rememberSaveable { mutableStateOf(false) }

  Scaffold(
    modifier = modifier,
    topBar = { CenterAlignedTopAppBar(title = { Text(stringResource(R.string.settings_title)) }) },
  ) { innerPadding ->
    Column(modifier = Modifier.padding(innerPadding).verticalScroll(rememberScrollState())) {
      if (reminder.enabled) {
        ReminderPermissionCards(permissions, modifier = Modifier.padding(16.dp))
      }
      ListItem(
        headlineContent = { Text(stringResource(R.string.settings_reminder_enabled)) },
        trailingContent = { Switch(checked = reminder.enabled, onCheckedChange = viewModel::setEnabled) },
      )
      ListItem(
        headlineContent = { Text(stringResource(R.string.settings_reminder_time)) },
        supportingContent = { Text((reminder.time ?: DefaultReminderTime).formatShort()) },
        modifier = Modifier.clickable(enabled = reminder.enabled) { showTimePicker = true },
      )
    }
  }

  if (showTimePicker) {
    ReminderTimePickerDialog(
      initial = reminder.time ?: DefaultReminderTime,
      onConfirm = { time ->
        viewModel.setTime(time)
        showTimePicker = false
      },
      onDismiss = { showTimePicker = false },
    )
  }
}
