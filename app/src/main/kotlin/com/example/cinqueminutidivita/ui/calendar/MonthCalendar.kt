package com.example.cinqueminutidivita.ui.calendar

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.cinqueminutidivita.R
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.time.format.TextStyle
import java.util.Locale

/** Weeks of [month] as rows of 7 cells, padded with nulls outside the month. */
fun monthGrid(month: YearMonth, firstDayOfWeek: DayOfWeek): List<List<LocalDate?>> {
  val leadingBlanks = (month.atDay(1).dayOfWeek.value - firstDayOfWeek.value + 7) % 7
  val days = List(leadingBlanks) { null } + (1..month.lengthOfMonth()).map { month.atDay(it) }
  val trailingBlanks = (7 - days.size % 7) % 7
  return (days + List(trailingBlanks) { null }).chunked(7)
}

@Composable
fun MonthCalendar(
  month: YearMonth,
  today: LocalDate,
  completedDays: Set<LocalDate>,
  firstDayOfWeek: DayOfWeek,
  onPreviousMonth: () -> Unit,
  onNextMonth: () -> Unit,
  onCompletedDayClick: (LocalDate) -> Unit,
  modifier: Modifier = Modifier,
  locale: Locale = Locale.getDefault(),
) {
  Column(modifier = modifier) {
    Row(verticalAlignment = Alignment.CenterVertically) {
      IconButton(onClick = onPreviousMonth) {
        Icon(
          Icons.AutoMirrored.Filled.KeyboardArrowLeft,
          contentDescription = stringResource(R.string.calendar_previous_month),
        )
      }
      Text(
        text = "${month.month.getDisplayName(TextStyle.FULL_STANDALONE, locale)} ${month.year}"
          .replaceFirstChar { it.titlecase(locale) },
        modifier = Modifier.weight(1f),
        textAlign = TextAlign.Center,
        style = MaterialTheme.typography.titleMedium,
      )
      IconButton(onClick = onNextMonth) {
        Icon(
          Icons.AutoMirrored.Filled.KeyboardArrowRight,
          contentDescription = stringResource(R.string.calendar_next_month),
        )
      }
    }

    Row(modifier = Modifier.fillMaxWidth()) {
      for (offset in 0..6) {
        Text(
          text = firstDayOfWeek.plus(offset.toLong()).getDisplayName(TextStyle.NARROW, locale),
          modifier = Modifier.weight(1f),
          textAlign = TextAlign.Center,
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }

    monthGrid(month, firstDayOfWeek).forEach { week ->
      Row(modifier = Modifier.fillMaxWidth()) {
        week.forEach { day ->
          Box(modifier = Modifier.weight(1f).aspectRatio(1f), contentAlignment = Alignment.Center) {
            if (day != null) {
              DayCell(
                day = day,
                isToday = day == today,
                isCompleted = day in completedDays,
                onClick = { onCompletedDayClick(day) },
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun DayCell(day: LocalDate, isToday: Boolean, isCompleted: Boolean, onClick: () -> Unit) {
  val colors = MaterialTheme.colorScheme
  val dateText = day.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.LONG))
  val description =
    when {
      isCompleted -> stringResource(R.string.calendar_day_completed, dateText)
      isToday -> stringResource(R.string.calendar_day_today, dateText)
      else -> dateText
    }

  Box(
    modifier =
      Modifier.fillMaxSize()
        .padding(4.dp)
        .clip(CircleShape)
        .background(if (isCompleted) colors.primary else colors.surface)
        .let { if (isToday) it.border(BorderStroke(2.dp, colors.primary), CircleShape) else it }
        .clickable(enabled = isCompleted, onClick = onClick)
        .semantics { contentDescription = description },
    contentAlignment = Alignment.Center,
  ) {
    Text(
      text = day.dayOfMonth.toString(),
      style = MaterialTheme.typography.bodyMedium,
      color = if (isCompleted) colors.onPrimary else colors.onSurface,
    )
  }
}
