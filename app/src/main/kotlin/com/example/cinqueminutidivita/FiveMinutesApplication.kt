package com.example.cinqueminutidivita

import android.app.Application
import com.example.cinqueminutidivita.data.ReadingRepository
import com.example.cinqueminutidivita.di.ApplicationScope
import com.example.cinqueminutidivita.reminder.NotificationHelper
import com.example.cinqueminutidivita.reminder.ReminderController
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

@HiltAndroidApp
class FiveMinutesApplication : Application() {
  @Inject lateinit var startup: AppStartup

  override fun onCreate() {
    super.onCreate()
    startup.run()
  }
}

@Singleton
class AppStartup
@Inject
constructor(
  private val notificationHelper: NotificationHelper,
  private val readingRepository: ReadingRepository,
  private val reminderController: ReminderController,
  @param:ApplicationScope private val scope: CoroutineScope,
) {
  fun run() {
    notificationHelper.createChannel()
    scope.launch { readingRepository.sync() }
    // Also covers a force stop, which silently removes the scheduled alarm.
    scope.launch { reminderController.apply() }
  }
}
