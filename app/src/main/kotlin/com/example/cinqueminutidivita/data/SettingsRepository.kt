package com.example.cinqueminutidivita.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import com.example.cinqueminutidivita.domain.ReminderSettings
import java.time.LocalTime
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

interface SettingsRepository {
  val reminder: Flow<ReminderSettings>

  suspend fun setReminderTime(time: LocalTime)

  suspend fun setReminderEnabled(enabled: Boolean)
}

@Singleton
class DataStoreSettingsRepository @Inject constructor(private val dataStore: DataStore<Preferences>) :
  SettingsRepository {
  override val reminder: Flow<ReminderSettings> =
    dataStore.data.map { prefs ->
      ReminderSettings(
        time = prefs[REMINDER_MINUTE_OF_DAY]?.let { LocalTime.ofSecondOfDay(it * 60L) },
        enabled = prefs[REMINDER_ENABLED] ?: true,
      )
    }

  override suspend fun setReminderTime(time: LocalTime) {
    dataStore.edit { it[REMINDER_MINUTE_OF_DAY] = time.hour * 60 + time.minute }
  }

  override suspend fun setReminderEnabled(enabled: Boolean) {
    dataStore.edit { it[REMINDER_ENABLED] = enabled }
  }

  private companion object {
    val REMINDER_MINUTE_OF_DAY = intPreferencesKey("reminder_minute_of_day")
    val REMINDER_ENABLED = booleanPreferencesKey("reminder_enabled")
  }
}
