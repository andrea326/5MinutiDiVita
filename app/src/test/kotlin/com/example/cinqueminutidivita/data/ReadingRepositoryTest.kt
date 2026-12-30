package com.example.cinqueminutidivita.data

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.cinqueminutidivita.data.assets.ReadingDto
import com.example.cinqueminutidivita.data.assets.ReadingSourceDto
import com.example.cinqueminutidivita.data.assets.ReadingsSeeder
import com.example.cinqueminutidivita.data.assets.ReadingsSource
import com.example.cinqueminutidivita.data.local.AppDatabase
import com.example.cinqueminutidivita.domain.TodayReading
import com.example.cinqueminutidivita.domain.needsReminder
import java.time.LocalDate
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class ReadingRepositoryTest {
  private lateinit var database: AppDatabase
  private lateinit var source: FakeReadingsSource
  private lateinit var repository: DefaultReadingRepository

  private val day1 = LocalDate.of(2026, 1, 10)
  private val day2 = day1.plusDays(1)
  private val day3 = day1.plusDays(2)

  @Before
  fun setUp() {
    database =
      Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext(), AppDatabase::class.java)
        .allowMainThreadQueries()
        .build()
    source = FakeReadingsSource(listOf(readingSource("a", count = 3)))
    repository = DefaultReadingRepository(database, ReadingsSeeder(database, source))
  }

  @After
  fun tearDown() {
    database.close()
  }

  @Test
  fun `no readings before the first sync`() = runTest {
    assertEquals(TodayReading.NoReadings, repository.observeToday(day1).first())
  }

  @Test
  fun `the same reading is proposed every day until it is confirmed`() = runTest {
    repository.sync()

    assertEquals("a/0", pendingId(day1))
    assertEquals("a/0", pendingId(day2))
    assertEquals("a/0", pendingId(day3))
  }

  @Test
  fun `confirming a reading proposes the next one from the following day`() = runTest {
    repository.sync()

    repository.completeReading("a/0", "my note", day1)

    val completed = repository.observeToday(day1).first() as TodayReading.Completed
    assertEquals("a/0", completed.entry.reading.id)
    assertEquals("my note", completed.entry.note)
    assertEquals(day1, completed.entry.completedOn)
    assertEquals("a/1", pendingId(day2))
  }

  @Test
  fun `only one reading can be confirmed per day`() = runTest {
    repository.sync()
    repository.completeReading("a/0", "", day1)

    repository.completeReading("a/1", "", day1)

    assertEquals(listOf("a/0"), repository.observeCompleted().first().map { it.reading.id })
    assertEquals("a/1", pendingId(day2))
  }

  @Test
  fun `a draft note is kept without completing the reading`() = runTest {
    repository.sync()

    repository.saveNote("a/0", "draft")

    val pending = repository.observeToday(day2).first() as TodayReading.Pending
    assertEquals("draft", pending.entry.note)
    assertTrue(repository.observeCompleted().first().isEmpty())
  }

  @Test
  fun `a note can still be edited after the reading is completed`() = runTest {
    repository.sync()
    repository.completeReading("a/0", "first", day1)

    repository.saveNote("a/0", "edited")

    val entry = repository.observeEntry("a/0").first()!!
    assertEquals("edited", entry.note)
    assertEquals(day1, entry.completedOn)
  }

  @Test
  fun `completed readings are listed by date`() = runTest {
    repository.sync()
    repository.completeReading("a/0", "", day1)
    repository.completeReading("a/1", "", day2)

    val completed = repository.observeCompleted().first()

    assertEquals(listOf("a/0" to day1, "a/1" to day2), completed.map { it.reading.id to it.completedOn })
  }

  @Test
  fun `all completed once every reading is confirmed`() = runTest {
    repository.sync()
    repository.completeReading("a/0", "", day1)
    repository.completeReading("a/1", "", day2)
    repository.completeReading("a/2", "", day3)

    assertEquals(TodayReading.AllCompleted, repository.observeToday(day3.plusDays(1)).first())
  }

  @Test
  fun `sync keeps the progress, refreshes the text and appends new readings`() = runTest {
    repository.sync()
    repository.completeReading("a/0", "note", day1)

    source.sources = listOf(readingSource("a", count = 3, textSuffix = " (edited)"), readingSource("b", count = 1))
    repository.sync()
    repository.sync()

    val first = repository.observeEntry("a/0").first()!!
    assertEquals("Text 0 (edited)", first.reading.text)
    assertEquals("note", first.note)
    assertEquals(day1, first.completedOn)

    repository.completeReading("a/1", "", day2)
    repository.completeReading("a/2", "", day3)
    val next = repository.observeToday(day3.plusDays(1)).first() as TodayReading.Pending
    assertEquals("b/0", next.entry.reading.id)
    assertEquals(4, next.entry.reading.number)
  }

  @Test
  fun `the reminder is only needed while today's reading is not confirmed`() = runTest {
    repository.sync()

    assertTrue(repository.observeToday(day1).first().needsReminder)

    repository.completeReading("a/0", "", day1)
    assertFalse(repository.observeToday(day1).first().needsReminder)
    assertTrue(repository.observeToday(day2).first().needsReminder)

    repository.completeReading("a/1", "", day2)
    repository.completeReading("a/2", "", day3)
    assertFalse(repository.observeToday(day3.plusDays(1)).first().needsReminder)
  }

  private suspend fun pendingId(day: LocalDate): String =
    (repository.observeToday(day).first() as TodayReading.Pending).entry.reading.id
}

private class FakeReadingsSource(var sources: List<ReadingSourceDto>) : ReadingsSource {
  override suspend fun load(): List<ReadingSourceDto> = sources
}

private fun readingSource(id: String, count: Int, textSuffix: String = "") =
  ReadingSourceDto(
    id = id,
    title = "Book $id",
    author = "Author",
    readings = List(count) { ReadingDto(title = "Title $it", text = "Text $it$textSuffix") },
  )
