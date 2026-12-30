package com.example.cinqueminutidivita.ui.reading

import com.example.cinqueminutidivita.data.ReadingRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Saves the note while the user types, so a draft survives leaving the app before confirming. */
@OptIn(FlowPreview::class)
class NoteAutosaver(
  scope: CoroutineScope,
  private val repository: ReadingRepository,
  debounceMillis: Long = DEFAULT_DEBOUNCE_MILLIS,
) {
  private data class Draft(val readingId: String, val note: String)

  private val drafts =
    MutableSharedFlow<Draft>(extraBufferCapacity = 1, onBufferOverflow = BufferOverflow.DROP_OLDEST)

  init {
    // UNDISPATCHED: subscribe right away, otherwise early changes would be dropped.
    scope.launch(start = CoroutineStart.UNDISPATCHED) {
      drafts.debounce(debounceMillis).collect { draft ->
        withContext(NonCancellable) { repository.saveNote(draft.readingId, draft.note) }
      }
    }
  }

  fun onNoteChange(readingId: String, note: String) {
    drafts.tryEmit(Draft(readingId, note))
  }

  companion object {
    const val DEFAULT_DEBOUNCE_MILLIS = 400L
  }
}
