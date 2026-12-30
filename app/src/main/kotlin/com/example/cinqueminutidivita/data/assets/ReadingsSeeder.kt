package com.example.cinqueminutidivita.data.assets

import androidx.room.withTransaction
import com.example.cinqueminutidivita.data.local.AppDatabase
import com.example.cinqueminutidivita.data.local.ReadingEntity
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Imports the bundled readings into the database. Safe to run at every app start: known readings
 * only get their text refreshed (progress is untouched), new readings are appended at the end.
 */
@Singleton
class ReadingsSeeder
@Inject
constructor(private val database: AppDatabase, private val source: ReadingsSource) {
  suspend fun sync() {
    val sources = source.load()
    val dao = database.readingDao()
    database.withTransaction {
      var nextSortIndex = dao.maxSortIndex() + 1
      for (readingSource in sources) {
        readingSource.readings.forEachIndexed { index, item ->
          val id = "${readingSource.id}/$index"
          val updated =
            dao.updateReadingContent(id, readingSource.title, readingSource.author, item.title, item.text)
          if (updated == 0) {
            dao.insertReading(
              ReadingEntity(
                id = id,
                sourceTitle = readingSource.title,
                author = readingSource.author,
                title = item.title,
                text = item.text,
                sortIndex = nextSortIndex++,
              )
            )
          }
        }
      }
    }
  }
}
