package com.example.cinqueminutidivita.ui.today

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.cinqueminutidivita.R
import com.example.cinqueminutidivita.domain.ReadingEntry
import com.example.cinqueminutidivita.domain.TodayReading
import com.example.cinqueminutidivita.ui.reading.NoteField
import com.example.cinqueminutidivita.ui.reading.ReadingContent

@Composable
fun TodayScreen(modifier: Modifier = Modifier, viewModel: TodayViewModel = hiltViewModel()) {
  val state by viewModel.uiState.collectAsStateWithLifecycle()
  TodayContent(
    state = state,
    onNoteChange = viewModel::onNoteChange,
    onConfirm = viewModel::onConfirm,
    modifier = modifier,
  )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun TodayContent(
  state: TodayReading?,
  onNoteChange: (readingId: String, note: String) -> Unit,
  onConfirm: (readingId: String, note: String) -> Unit,
  modifier: Modifier = Modifier,
) {
  Scaffold(
    modifier = modifier,
    topBar = { CenterAlignedTopAppBar(title = { Text(stringResource(R.string.app_name)) }) },
  ) { innerPadding ->
    // Pending and Completed share one call site so the note being typed survives the confirmation.
    val entry =
      when (state) {
        is TodayReading.Pending -> state.entry
        is TodayReading.Completed -> state.entry
        else -> null
      }
    when {
      state == null ->
        Box(Modifier.padding(innerPadding).fillMaxSize(), contentAlignment = Alignment.Center) {
          CircularProgressIndicator()
        }
      entry != null ->
        ReadingPage(
          entry = entry,
          isCompleted = state is TodayReading.Completed,
          onNoteChange = onNoteChange,
          onConfirm = onConfirm,
          modifier = Modifier.padding(innerPadding),
        )
      else ->
        Box(Modifier.padding(innerPadding).fillMaxSize(), contentAlignment = Alignment.Center) {
          Text(
            text =
              stringResource(
                if (state == TodayReading.AllCompleted) R.string.reading_all_completed
                else R.string.reading_none
              ),
            modifier = Modifier.padding(32.dp),
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.bodyLarge,
          )
        }
    }
  }
}

@Composable
private fun ReadingPage(
  entry: ReadingEntry,
  isCompleted: Boolean,
  onNoteChange: (String, String) -> Unit,
  onConfirm: (String, String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val readingId = entry.reading.id
  var note by rememberSaveable(readingId) { mutableStateOf(entry.note) }

  Column(
    modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(24.dp),
  ) {
    ReadingContent(entry.reading)
    NoteField(
      value = note,
      onValueChange = {
        note = it
        onNoteChange(readingId, it)
      },
    )
    if (isCompleted) {
      Text(
        text = stringResource(R.string.reading_completed_today),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.primary,
      )
    } else {
      Button(onClick = { onConfirm(readingId, note) }, modifier = Modifier.fillMaxWidth()) {
        Text(stringResource(R.string.reading_confirm))
      }
    }
  }
}
