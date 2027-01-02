/*
 * Copyright 2027 mcbabo
 * SPDX-License-Identifier: Apache-2.0
 */

package app.grapheneos.deskclock.stopwatch.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import app.grapheneos.deskclock.R
import app.grapheneos.deskclock.core.presentation.Layout
import app.grapheneos.deskclock.core.presentation.components.groupitems.lazyGroup
import app.grapheneos.deskclock.core.theme.DeskClockTheme
import app.grapheneos.deskclock.stopwatch.data.Lap
import app.grapheneos.deskclock.stopwatch.presentation.components.LapListItem
import app.grapheneos.deskclock.stopwatch.presentation.components.StopwatchControls
import app.grapheneos.deskclock.stopwatch.presentation.components.StopwatchTimeText
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StopwatchScreen(
    uiState: StopwatchUiState,
    elapsedMillisFlow: Flow<Long>,
    onIntent: (StopwatchIntent) -> Unit,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        contentWindowInsets = WindowInsets.statusBars,
        topBar = {
            TopAppBar(
                title = { Text(text = stringResource(R.string.tab_stopwatch)) },
                navigationIcon = {
                    IconButton(onClick = onSettingsClick) {
                        Icon(
                            imageVector = Icons.Outlined.Settings,
                            contentDescription = stringResource(R.string.settings)
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.Center
                ) {
                    StopwatchTimeText(
                        elapsedMillisFlow = elapsedMillisFlow,
                        initialMillis = uiState.elapsedMillis,
                        isRunning = uiState.isRunning,
                        showMilliseconds = uiState.showMilliseconds,
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontFeatureSettings = "tnum"
                        )
                    )
                }

                if (uiState.hasLaps) {
                    val lapString = stringResource(R.string.lap)
                    val lapExtremes = calculateLapExtremes(uiState.laps)
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        verticalArrangement = Arrangement.spacedBy(Layout.GroupedList.ItemSpacing),
                        contentPadding = Layout.contentPadding(extraBottom = Layout.ScreenVertical)
                    ) {
                        lazyGroup(
                            items = uiState.laps,
                            title = lapString,
                            key = { it.number }
                        ) { lap ->
                            val isFastestLap = lapExtremes.isFastest(lap)
                            val isSlowestLap = lapExtremes.isSlowest(lap)
                            LapListItem(
                                lap = lap,
                                isFastestLap = isFastestLap,
                                isSlowestLap = isSlowestLap
                            )
                        }
                    }
                }
            }

            StopwatchControls(
                isRunning = uiState.isRunning,
                canReset = uiState.canReset,
                onStartPause = {
                    if (uiState.isRunning) {
                        onIntent(StopwatchIntent.Pause)
                    } else {
                        onIntent(StopwatchIntent.StartOrResume)
                    }
                },
                onLapOrReset = {
                    if (uiState.isRunning) {
                        onIntent(StopwatchIntent.Lap)
                    } else {
                        onIntent(StopwatchIntent.Reset)
                    }
                },
                modifier = Modifier.padding(vertical = Layout.SectionSpacing)
            )
        }
    }
}

@Preview
@Composable
fun StopwatchScreenPreview() {
    DeskClockTheme {
        StopwatchScreen(
            uiState = StopwatchUiState(
                isRunning = true,
                elapsedMillis = 77_320L,
                laps = listOf(
                    Lap(4, 12_000L, 77_320L),
                    Lap(3, 10_000L, 65_320L),
                    Lap(2, 20_120L, 55_320L),
                    Lap(1, 35_200L, 35_200L)
                )
            ),
            elapsedMillisFlow = flowOf(77_320L),
            onIntent = {},
            onSettingsClick = {}
        )
    }
}
