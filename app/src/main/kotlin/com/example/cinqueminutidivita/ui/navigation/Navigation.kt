package com.example.cinqueminutidivita.ui.navigation

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.example.cinqueminutidivita.R
import com.example.cinqueminutidivita.ui.calendar.CalendarScreen
import com.example.cinqueminutidivita.ui.reading.ReadingDetailScreen
import com.example.cinqueminutidivita.ui.settings.OnboardingScreen
import com.example.cinqueminutidivita.ui.settings.SettingsScreen
import com.example.cinqueminutidivita.ui.today.TodayScreen

private data class TopLevelDestination(val key: NavKey, val labelRes: Int, val icon: ImageVector)

private val topLevelDestinations =
  listOf(
    TopLevelDestination(TodayKey, R.string.nav_today, Icons.Filled.Home),
    TopLevelDestination(CalendarKey, R.string.nav_calendar, Icons.Filled.DateRange),
    TopLevelDestination(SettingsKey, R.string.nav_settings, Icons.Filled.Settings),
  )

@Composable
fun MainNavigation(viewModel: MainViewModel = hiltViewModel()) {
  val startKey by viewModel.startKey.collectAsStateWithLifecycle()
  startKey?.let { AppNavigation(it) }
}

@Composable
private fun AppNavigation(startKey: NavKey) {
  val backStack = rememberNavBackStack(startKey)
  val current = backStack.lastOrNull()

  Scaffold(
    contentWindowInsets = WindowInsets(0, 0, 0, 0),
    bottomBar = {
      if (topLevelDestinations.any { it.key == current }) {
        NavigationBar {
          topLevelDestinations.forEach { destination ->
            NavigationBarItem(
              selected = destination.key == current,
              onClick = { backStack.replaceRoot(destination.key) },
              icon = { Icon(destination.icon, contentDescription = null) },
              label = { Text(stringResource(destination.labelRes)) },
            )
          }
        }
      }
    },
  ) { innerPadding ->
    NavDisplay(
      backStack = backStack,
      modifier = Modifier.padding(innerPadding).consumeWindowInsets(innerPadding),
      onBack = { backStack.removeLastOrNull() },
      entryDecorators =
        listOf(rememberSaveableStateHolderNavEntryDecorator(), rememberViewModelStoreNavEntryDecorator()),
      entryProvider =
        entryProvider {
          entry<OnboardingKey> { OnboardingScreen(onDone = { backStack.replaceRoot(TodayKey) }) }
          entry<TodayKey> { TodayScreen() }
          entry<CalendarKey> {
            CalendarScreen(onReadingClick = { readingId -> backStack.add(ReadingDetailKey(readingId)) })
          }
          entry<SettingsKey> { SettingsScreen() }
          entry<ReadingDetailKey> { key ->
            ReadingDetailScreen(readingId = key.readingId, onBack = { backStack.removeLastOrNull() })
          }
        },
    )
  }
}

/** Top-level tabs replace each other instead of stacking. */
private fun NavBackStack<NavKey>.replaceRoot(key: NavKey) {
  if (lastOrNull() == key) return
  clear()
  add(key)
}
