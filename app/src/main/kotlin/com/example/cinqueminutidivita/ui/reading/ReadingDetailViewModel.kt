package com.example.cinqueminutidivita.ui.reading

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cinqueminutidivita.data.ReadingRepository
import com.example.cinqueminutidivita.domain.ReadingEntry
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

@HiltViewModel(assistedFactory = ReadingDetailViewModel.Factory::class)
class ReadingDetailViewModel
@AssistedInject
constructor(@Assisted private val readingId: String, repository: ReadingRepository) : ViewModel() {
  /** Null while loading. */
  val entry: StateFlow<ReadingEntry?> =
    repository.observeEntry(readingId).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

  private val noteAutosaver = NoteAutosaver(viewModelScope, repository)

  fun onNoteChange(note: String) = noteAutosaver.onNoteChange(readingId, note)

  @AssistedFactory
  interface Factory {
    fun create(readingId: String): ReadingDetailViewModel
  }
}
