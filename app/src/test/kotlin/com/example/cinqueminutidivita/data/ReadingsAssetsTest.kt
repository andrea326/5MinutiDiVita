package com.example.cinqueminutidivita.data

import com.example.cinqueminutidivita.data.assets.parseReadingSource
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ReadingsAssetsTest {
  private val assetsDir = File("src/main/assets/readings")

  @Test
  fun `parses a source with optional fields`() {
    val source =
      parseReadingSource(
        """{"id":"x","title":"T","readings":[{"text":"Body"},{"title":"Second","text":"More"}],"unknown":1}"""
      )

    assertEquals("x", source.id)
    assertEquals(null, source.author)
    assertEquals(listOf("", "Second"), source.readings.map { it.title })
  }

  @Test
  fun `bundled readings are valid`() {
    val files = assetsDir.listFiles { file -> file.extension == "json" }.orEmpty().sortedBy { it.name }
    assertTrue("No reading files in $assetsDir", files.isNotEmpty())

    val sources = files.map { parseReadingSource(it.readText()) }

    assertEquals("Duplicate source ids", sources.size, sources.map { it.id }.toSet().size)
    sources.forEach { source ->
      assertTrue("Blank id", source.id.isNotBlank())
      assertTrue("${source.id} has no readings", source.readings.isNotEmpty())
      assertTrue("${source.id} has a blank text", source.readings.all { it.text.isNotBlank() })
    }
  }
}
