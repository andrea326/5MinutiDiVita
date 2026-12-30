package com.example.cinqueminutidivita.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cinqueminutidivita.data.SettingsRepository
import com.example.cinqueminutidivita.domain.ReminderSettings
import com.example.cinqueminutidivita.reminder.ReminderController
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalTime
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class SettingsViewModel
@Inject
constructor(
  private val settings: SettingsRepository,
  private val reminderController: ReminderController,
) : ViewModel() {
  val reminder: StateFlow<ReminderSettings> =
    settings.reminder.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ReminderSettings())

  /** Saves the time, reschedules the alarm and then calls [onSaved]. */
  fun setTime(time: LocalTime, onSaved: () -> Unit = {}) {
    viewModelScope.launch {
      settings.setReminderTime(time)
      reminderController.apply()
      onSaved()
    }
  }

  fun setEnabled(enabled: Boolean) {
    viewModelScope.launch {
      settings.setReminderEnabled(enabled)
      reminderController.apply()
    }
  }
}
