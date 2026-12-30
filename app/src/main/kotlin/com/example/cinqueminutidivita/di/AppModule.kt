package com.example.cinqueminutidivita.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStoreFile
import androidx.room.Room
import com.example.cinqueminutidivita.data.DataStoreSettingsRepository
import com.example.cinqueminutidivita.data.DefaultReadingRepository
import com.example.cinqueminutidivita.data.ReadingRepository
import com.example.cinqueminutidivita.data.SettingsRepository
import com.example.cinqueminutidivita.data.assets.AssetReadingsSource
import com.example.cinqueminutidivita.data.assets.ReadingsSource
import com.example.cinqueminutidivita.data.local.AppDatabase
import com.example.cinqueminutidivita.domain.SystemTimeProvider
import com.example.cinqueminutidivita.domain.TimeProvider
import com.example.cinqueminutidivita.reminder.AlarmReminderScheduler
import com.example.cinqueminutidivita.reminder.ReminderScheduler
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Qualifier
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

@Qualifier @Retention(AnnotationRetention.BINARY) annotation class ApplicationScope

@Module
@InstallIn(SingletonComponent::class)
abstract class BindingsModule {
  @Binds abstract fun readingRepository(impl: DefaultReadingRepository): ReadingRepository

  @Binds abstract fun settingsRepository(impl: DataStoreSettingsRepository): SettingsRepository

  @Binds abstract fun readingsSource(impl: AssetReadingsSource): ReadingsSource

  @Binds abstract fun timeProvider(impl: SystemTimeProvider): TimeProvider

  @Binds abstract fun reminderScheduler(impl: AlarmReminderScheduler): ReminderScheduler
}

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
  @Provides
  @Singleton
  fun database(@ApplicationContext context: Context): AppDatabase =
    Room.databaseBuilder(context, AppDatabase::class.java, "5minutidivita.db").build()

  @Provides
  @Singleton
  fun settingsDataStore(@ApplicationContext context: Context): DataStore<Preferences> =
    PreferenceDataStoreFactory.create { context.preferencesDataStoreFile("settings") }

  @Provides
  @Singleton
  @ApplicationScope
  fun applicationScope(): CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
}
