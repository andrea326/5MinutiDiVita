package com.example.cinqueminutidivita.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

private const val ROW_SELECT =
  "SELECT r.id AS id, r.sourceTitle AS sourceTitle, r.author AS author, r.title AS title, " +
    "r.text AS text, r.sortIndex + 1 AS number, COALESCE(e.note, '') AS note, " +
    "e.completedOn AS completedOn " +
    "FROM readings r LEFT JOIN entries e ON e.readingId = r.id "

@Dao
interface ReadingDao {
  @Query("SELECT COUNT(*) FROM readings") fun observeCount(): Flow<Int>

  /** The reading to propose: the first one, in reading order, that has not been confirmed yet. */
  @Query(ROW_SELECT + "WHERE e.completedOn IS NULL ORDER BY r.sortIndex LIMIT 1")
  fun observeNextPending(): Flow<ReadingRow?>

  @Query(ROW_SELECT + "WHERE e.completedOn = :epochDay")
  fun observeCompletedOn(epochDay: Long): Flow<ReadingRow?>

  @Query(ROW_SELECT + "WHERE e.completedOn IS NOT NULL ORDER BY e.completedOn")
  fun observeCompleted(): Flow<List<ReadingRow>>

  @Query(ROW_SELECT + "WHERE r.id = :id") fun observeById(id: String): Flow<ReadingRow?>

  @Query("SELECT COALESCE(MAX(sortIndex), -1) FROM readings") suspend fun maxSortIndex(): Int

  @Insert(onConflict = OnConflictStrategy.IGNORE) suspend fun insertReading(reading: ReadingEntity)

  @Query(
    "UPDATE readings SET sourceTitle = :sourceTitle, author = :author, title = :title, " +
      "text = :text WHERE id = :id"
  )
  suspend fun updateReadingContent(
    id: String,
    sourceTitle: String,
    author: String?,
    title: String,
    text: String,
  ): Int

  @Insert(onConflict = OnConflictStrategy.IGNORE) suspend fun insertEntryIfMissing(entry: EntryEntity)

  @Query("UPDATE entries SET note = :note WHERE readingId = :readingId")
  suspend fun updateNote(readingId: String, note: String)

  @Query(
    "UPDATE entries SET note = :note, completedOn = :epochDay " +
      "WHERE readingId = :readingId AND completedOn IS NULL"
  )
  suspend fun markCompleted(readingId: String, note: String, epochDay: Long): Int

  @Query("SELECT COUNT(*) FROM entries WHERE completedOn = :epochDay")
  suspend fun countCompletedOn(epochDay: Long): Int
}
