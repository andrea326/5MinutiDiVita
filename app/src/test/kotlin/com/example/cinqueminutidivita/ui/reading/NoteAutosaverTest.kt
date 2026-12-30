package com.example.cinqueminutidivita.ui.reading

import com.example.cinqueminutidivita.data.ReadingRepository
import com.example.cinqueminutidivita.domain.ReadingEntry
import com.example.cinqueminutidivita.domain.TodayReading
import java.time.LocalDate
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class NoteAutosaverTest {
  @Test
  fun `saves only the last note once typing pauses`() = runTest {
    val repository = RecordingRepository()
    val autosaver = NoteAutosaver(backgroundScope, repository, debounceMillis = 400)

    autosaver.onNoteChange("r", "a")
    advanceTimeBy(100)
    autosaver.onNoteChange("r", "ab")

    advanceTimeBy(399)
    runCurrent()
    assertTrue(repository.saved.isEmpty())

    advanceTimeBy(2)
    runCurrent()
    assertEquals(listOf("r" to "ab"), repository.saved)
  }
}

private class RecordingRepository : ReadingRepository {
  val saved = mutableListOf<Pair<String, String>>()

  override suspend fun saveNote(readingId: String, note: String) {
    saved += readingId to note
  }

  override suspend fun sync() = error("unused")

  override fun observeToday(day: LocalDate): Flow<TodayReading> = error("unused")

  override fun observeCompleted(): Flow<List<ReadingEntry>> = error("unused")

  override fun observeEntry(readingId: String): Flow<ReadingEntry?> = error("unused")

  override suspend fun completeReading(readingId: String, note: String, day: LocalDate) = error("unused")
}
