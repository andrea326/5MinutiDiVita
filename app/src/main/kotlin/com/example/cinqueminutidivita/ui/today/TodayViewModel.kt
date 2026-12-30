package com.example.cinqueminutidivita.ui.today

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cinqueminutidivita.data.ReadingRepository
import com.example.cinqueminutidivita.domain.TimeProvider
import com.example.cinqueminutidivita.domain.TodayReading
import com.example.cinqueminutidivita.domain.todayFlow
import com.example.cinqueminutidivita.reminder.NotificationHelper
import com.example.cinqueminutidivita.ui.reading.NoteAutosaver
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class TodayViewModel
@Inject
constructor(
  private val repository: ReadingRepository,
  private val time: TimeProvider,
  private val notificationHelper: NotificationHelper,
) : ViewModel() {
  /** Null while loading. */
  @OptIn(ExperimentalCoroutinesApi::class)
  val uiState: StateFlow<TodayReading?> =
    time
      .todayFlow()
      .flatMapLatest { day -> repository.observeToday(day) }
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

  private val noteAutosaver = NoteAutosaver(viewModelScope, repository)

  fun onNoteChange(readingId: String, note: String) = noteAutosaver.onNoteChange(readingId, note)

  fun onConfirm(readingId: String, note: String) {
    viewModelScope.launch {
      repository.completeReading(readingId, note, time.today())
      notificationHelper.cancelDailyReading()
    }
  }
}
