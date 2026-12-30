package com.example.cinqueminutidivita.ui.calendar

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.cinqueminutidivita.R
import java.time.YearMonth
import java.time.temporal.WeekFields
import java.util.Locale

private val YearMonthSaver = Saver<YearMonth, String>(save = { it.toString() }, restore = { YearMonth.parse(it) })

@Composable
fun CalendarScreen(
  onReadingClick: (readingId: String) -> Unit,
  modifier: Modifier = Modifier,
  viewModel: CalendarViewModel = hiltViewModel(),
) {
  val state by viewModel.uiState.collectAsStateWithLifecycle()
  CalendarContent(state = state, onReadingClick = onReadingClick, modifier = modifier)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun CalendarContent(
  state: CalendarUiState?,
  onReadingClick: (readingId: String) -> Unit,
  modifier: Modifier = Modifier,
) {
  Scaffold(
    modifier = modifier,
    topBar = { CenterAlignedTopAppBar(title = { Text(stringResource(R.string.calendar_title)) }) },
  ) { innerPadding ->
    if (state == null) {
      Box(Modifier.padding(innerPadding).fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
      }
      return@Scaffold
    }

    var month by rememberSaveable(stateSaver = YearMonthSaver) { mutableStateOf(YearMonth.from(state.today)) }

    Column(
      modifier = Modifier.padding(innerPadding).verticalScroll(rememberScrollState()).padding(16.dp)
    ) {
      MonthCalendar(
        month = month,
        today = state.today,
        completedDays = state.completedReadings.keys,
        firstDayOfWeek = WeekFields.of(Locale.getDefault()).firstDayOfWeek,
        onPreviousMonth = { month = month.minusMonths(1) },
        onNextMonth = { month = month.plusMonths(1) },
        onCompletedDayClick = { day -> state.completedReadings[day]?.let(onReadingClick) },
      )
      Text(
        text = stringResource(R.string.calendar_completed_count, state.completedReadings.size),
        modifier = Modifier.padding(top = 16.dp),
        style = MaterialTheme.typography.bodyMedium,
      )
    }
  }
}
