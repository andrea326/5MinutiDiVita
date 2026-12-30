package com.example.cinqueminutidivita.data

import androidx.room.withTransaction
import com.example.cinqueminutidivita.data.assets.ReadingsSeeder
import com.example.cinqueminutidivita.data.local.AppDatabase
import com.example.cinqueminutidivita.data.local.EntryEntity
import com.example.cinqueminutidivita.data.local.toDomain
import com.example.cinqueminutidivita.domain.ReadingEntry
import com.example.cinqueminutidivita.domain.TodayReading
import com.example.cinqueminutidivita.domain.resolveTodayReading
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

interface ReadingRepository {
  /** Imports new readings from the bundled assets. */
  suspend fun sync()

  fun observeToday(day: LocalDate): Flow<TodayReading>

  /** Completed readings, oldest first. */
  fun observeCompleted(): Flow<List<ReadingEntry>>

  fun observeEntry(readingId: String): Flow<ReadingEntry?>

  suspend fun saveNote(readingId: String, note: String)

  /** Confirms a reading as read on [day]. No-op if it is already completed or [day] is taken. */
  suspend fun completeReading(readingId: String, note: String, day: LocalDate)
}

@Singleton
class DefaultReadingRepository
@Inject
constructor(private val database: AppDatabase, private val seeder: ReadingsSeeder) :
  ReadingRepository {
  private val dao = database.readingDao()

  override suspend fun sync() = seeder.sync()

  override fun observeToday(day: LocalDate): Flow<TodayReading> =
    combine(dao.observeCompletedOn(day.toEpochDay()), dao.observeNextPending(), dao.observeCount()) {
      completedToday,
      nextPending,
      count ->
      resolveTodayReading(completedToday?.toDomain(), nextPending?.toDomain(), hasReadings = count > 0)
    }

  override fun observeCompleted(): Flow<List<ReadingEntry>> =
    dao.observeCompleted().map { rows -> rows.map { it.toDomain() } }

  override fun observeEntry(readingId: String): Flow<ReadingEntry?> =
    dao.observeById(readingId).map { it?.toDomain() }

  override suspend fun saveNote(readingId: String, note: String) {
    database.withTransaction {
      dao.insertEntryIfMissing(EntryEntity(readingId, note = "", completedOn = null))
      dao.updateNote(readingId, note)
    }
  }

  override suspend fun completeReading(readingId: String, note: String, day: LocalDate) {
    database.withTransaction {
      if (dao.countCompletedOn(day.toEpochDay()) > 0) return@withTransaction
      dao.insertEntryIfMissing(EntryEntity(readingId, note = "", completedOn = null))
      dao.markCompleted(readingId, note, day.toEpochDay())
    }
  }
}
