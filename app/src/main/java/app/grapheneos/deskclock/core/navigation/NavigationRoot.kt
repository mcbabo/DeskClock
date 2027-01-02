/*
 * Copyright 2027 mcbabo
 * SPDX-License-Identifier: Apache-2.0
 */

package app.grapheneos.deskclock.core.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import app.grapheneos.deskclock.core.presentation.MainPagerScreen
import app.grapheneos.deskclock.core.presentation.PermissionGate
import app.grapheneos.deskclock.core.theme.motion.clockDefaultTransitions
import app.grapheneos.deskclock.core.theme.motion.clockPopTransitions
import app.grapheneos.deskclock.core.util.Constants
import app.grapheneos.deskclock.settings.presentation.SettingsScreen
import app.grapheneos.deskclock.settings.presentation.SettingsViewModel
import app.grapheneos.deskclock.settings.presentation.style.AlarmStylePickerScreen
import app.grapheneos.deskclock.settings.presentation.style.TimerStylePickerScreen
import org.koin.androidx.compose.koinViewModel

@Composable
fun NavigationRoot(
    backStack: NavBackStack<NavKey>,
    modifier: Modifier = Modifier,
    initialAction: String? = null,
    settingsViewModel: SettingsViewModel = koinViewModel()
) {
    val settingsUiState by settingsViewModel.uiState.collectAsStateWithLifecycle()

    NavDisplay(
        backStack = backStack,
        modifier = modifier,
        onBack = { backStack.removeLastOrNull() },
        transitionSpec = { clockDefaultTransitions() },
        popTransitionSpec = { clockPopTransitions() },
        predictivePopTransitionSpec = { clockPopTransitions() },
        entryDecorators = listOf(
            NavEntryDecorator { entry ->
                val permissionsRequired =
                    entry.metadata[Constants.METADATA_PERMISSIONS_REQUIRED] as? Boolean ?: false
                if (permissionsRequired) {
                    PermissionGate { entry.Content() }
                } else {
                    entry.Content()
                }
            }
        ),
        entryProvider = entryProvider {
            entry<Route.Main>(
                metadata = mapOf(Constants.METADATA_PERMISSIONS_REQUIRED to true)
            ) {
                MainPagerScreen(
                    onSettingsClick = { backStack.add(Route.Settings) },
                    initialAction = initialAction
                )
            }

            entry<Route.Settings> {
                SettingsScreen(
                    state = settingsUiState,
                    onIntent = settingsViewModel::handleIntent,
                    onBack = { backStack.removeLastOrNull() },
                    onNavigateToAlarmStylePicker = { backStack.add(Route.AlarmStylePicker) },
                    onNavigateToTimerStylePicker = { backStack.add(Route.TimerStylePicker) }
                )
            }

            entry<Route.AlarmStylePicker> {
                AlarmStylePickerScreen(
                    state = settingsUiState,
                    onIntent = settingsViewModel::handleIntent,
                    onBack = { backStack.removeLastOrNull() }
                )
            }

            entry<Route.TimerStylePicker> {
                TimerStylePickerScreen(
                    state = settingsUiState,
                    onIntent = settingsViewModel::handleIntent,
                    onBack = { backStack.removeLastOrNull() }
                )
            }
        }
    )
}
