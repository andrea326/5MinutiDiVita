package com.example.cinqueminutidivita.data.assets

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/**
 * A text split into readings. Each file in assets/readings is one source; files are read in file
 * name order. Readings are identified by "<id>/<index>", so existing readings must never be
 * reordered or removed: new ones can only be appended.
 */
@Serializable
data class ReadingSourceDto(
  val id: String,
  val title: String,
  val author: String? = null,
  val readings: List<ReadingDto>,
)

@Serializable data class ReadingDto(val title: String = "", val text: String)

private val json = Json { ignoreUnknownKeys = true }

fun parseReadingSource(raw: String): ReadingSourceDto = json.decodeFromString<ReadingSourceDto>(raw)

interface ReadingsSource {
  suspend fun load(): List<ReadingSourceDto>
}

@Singleton
class AssetReadingsSource @Inject constructor(@param:ApplicationContext private val context: Context) :
  ReadingsSource {
  override suspend fun load(): List<ReadingSourceDto> =
    withContext(Dispatchers.IO) {
      val assets = context.assets
      assets
        .list(READINGS_ASSET_DIR)
        .orEmpty()
        .filter { it.endsWith(".json") }
        .sorted()
        .map { name ->
          assets.open("$READINGS_ASSET_DIR/$name").bufferedReader().use { parseReadingSource(it.readText()) }
        }
    }

  companion object {
    const val READINGS_ASSET_DIR = "readings"
  }
}
