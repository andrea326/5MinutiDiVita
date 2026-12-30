package com.example.cinqueminutidivita.ui.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable data object OnboardingKey : NavKey

@Serializable data object TodayKey : NavKey

@Serializable data object CalendarKey : NavKey

@Serializable data object SettingsKey : NavKey

@Serializable data class ReadingDetailKey(val readingId: String) : NavKey
