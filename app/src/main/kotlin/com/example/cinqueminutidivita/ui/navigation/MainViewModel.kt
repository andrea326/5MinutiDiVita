package com.example.cinqueminutidivita.ui.navigation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation3.runtime.NavKey
import com.example.cinqueminutidivita.data.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn

@HiltViewModel
class MainViewModel @Inject constructor(settings: SettingsRepository) : ViewModel() {
  /** Where the app starts: onboarding until the reminder time is chosen. Null while loading. */
  val startKey: StateFlow<NavKey?> =
    flow { emit(if (settings.reminder.first().isConfigured) TodayKey else OnboardingKey) }
      .stateIn(viewModelScope, SharingStarted.Eagerly, null)
}
