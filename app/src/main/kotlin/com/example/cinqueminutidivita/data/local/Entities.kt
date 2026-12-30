package com.example.cinqueminutidivita.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.cinqueminutidivita.domain.Reading
import com.example.cinqueminutidivita.domain.ReadingEntry
import java.time.LocalDate

/** A reading imported from the JSON files in assets/readings. [sortIndex] is the global reading order. */
@Entity(tableName = "readings", indices = [Index(value = ["sortIndex"], unique = true)])
data class ReadingEntity(
  @PrimaryKey val id: String,
  val sourceTitle: String,
  val author: String?,
  val title: String,
  val text: String,
  val sortIndex: Int,
)

/**
 * The user's progress on a reading. A row with [completedOn] == null is a draft note: the reading
 * is still pending. [completedOn] is an epoch day and is unique: one reading per day.
 */
@Entity(
  tableName = "entries",
  foreignKeys =
    [
      ForeignKey(
        entity = ReadingEntity::class,
        parentColumns = ["id"],
        childColumns = ["readingId"],
        onDelete = ForeignKey.CASCADE,
      )
    ],
  indices = [Index(value = ["completedOn"], unique = true)],
)
data class EntryEntity(@PrimaryKey val readingId: String, val note: String, val completedOn: Long?)

/** Result of joining a reading with its (optional) entry. */
data class ReadingRow(
  val id: String,
  val sourceTitle: String,
  val author: String?,
  val title: String,
  val text: String,
  val number: Int,
  val note: String,
  val completedOn: Long?,
)

fun ReadingRow.toDomain(): ReadingEntry =
  ReadingEntry(
    reading = Reading(id, number, sourceTitle, author, title, text),
    note = note,
    completedOn = completedOn?.let(LocalDate::ofEpochDay),
  )
