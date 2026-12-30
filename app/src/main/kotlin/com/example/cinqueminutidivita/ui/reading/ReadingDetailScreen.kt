package com.example.cinqueminutidivita.ui.reading

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.cinqueminutidivita.R
import com.example.cinqueminutidivita.domain.ReadingEntry
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

/** A past reading with its note, reachable from the calendar. The note stays editable. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReadingDetailScreen(
  readingId: String,
  onBack: () -> Unit,
  modifier: Modifier = Modifier,
  viewModel: ReadingDetailViewModel =
    hiltViewModel<ReadingDetailViewModel, ReadingDetailViewModel.Factory>(
      creationCallback = { factory -> factory.create(readingId) }
    ),
) {
  val entry by viewModel.entry.collectAsStateWithLifecycle()

  Scaffold(
    modifier = modifier,
    topBar = {
      CenterAlignedTopAppBar(
        title = { Text(stringResource(R.string.calendar_title)) },
        navigationIcon = {
          IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
          }
        },
      )
    },
  ) { innerPadding ->
    val current = entry
    if (current == null) {
      Box(Modifier.padding(innerPadding).fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
      }
    } else {
      DetailContent(current, onNoteChange = viewModel::onNoteChange, modifier = Modifier.padding(innerPadding))
    }
  }
}

@Composable
private fun DetailContent(
  entry: ReadingEntry,
  onNoteChange: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  var note by rememberSaveable(entry.reading.id) { mutableStateOf(entry.note) }

  Column(
    modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(24.dp),
  ) {
    entry.completedOn?.let { date ->
      Text(
        text =
          stringResource(
            R.string.reading_detail_completed_on,
            date.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.LONG)),
          ),
        style = MaterialTheme.typography.titleSmall,
      )
    }
    ReadingContent(entry.reading)
    NoteField(
      value = note,
      onValueChange = {
        note = it
        onNoteChange(it)
      },
    )
  }
}
