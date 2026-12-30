package com.example.cinqueminutidivita.ui.settings

import android.os.Build
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TimePicker
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.cinqueminutidivita.R
import java.time.LocalTime

/** First launch: the user picks the time of the daily notification. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OnboardingScreen(
  onDone: () -> Unit,
  modifier: Modifier = Modifier,
  viewModel: SettingsViewModel = hiltViewModel(),
) {
  val permissions = rememberReminderPermissions()
  val timePickerState = rememberReminderTimePickerState(DefaultReminderTime)

  LaunchedEffect(Unit) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !permissions.notificationsAllowed) {
      permissions.requestNotifications()
    }
  }

  Scaffold(modifier = modifier) { innerPadding ->
    Column(
      modifier = Modifier.padding(innerPadding).fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(24.dp),
    ) {
      Text(stringResource(R.string.onboarding_title), style = MaterialTheme.typography.headlineMedium)
      Text(stringResource(R.string.onboarding_description), style = MaterialTheme.typography.bodyLarge)
      TimePicker(state = timePickerState)
      ReminderPermissionCards(permissions)
      Button(
        onClick = { viewModel.setTime(LocalTime.of(timePickerState.hour, timePickerState.minute), onSaved = onDone) },
        modifier = Modifier.fillMaxWidth(),
      ) {
        Text(stringResource(R.string.onboarding_confirm))
      }
    }
  }
}
