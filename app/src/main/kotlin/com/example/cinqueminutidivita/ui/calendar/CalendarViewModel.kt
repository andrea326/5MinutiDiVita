package com.example.cinqueminutidivita.ui.calendar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cinqueminutidivita.data.ReadingRepository
import com.example.cinqueminutidivita.domain.TimeProvider
import com.example.cinqueminutidivita.domain.todayFlow
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class CalendarUiState(
  val today: LocalDate,
  /** Reading id of the reading completed on each day. */
  val completedReadings: Map<LocalDate, String>,
)

@HiltViewModel
class CalendarViewModel @Inject constructor(repository: ReadingRepository, time: TimeProvider) : ViewModel() {
  /** Null while loading. */
  val uiState: StateFlow<CalendarUiState?> =
    combine(time.todayFlow(), repository.observeCompleted()) { today, completed ->
        CalendarUiState(
          today = today,
          completedReadings =
            completed.mapNotNull { entry -> entry.completedOn?.let { it to entry.reading.id } }.toMap(),
        )
      }
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
}
