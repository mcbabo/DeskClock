/*
 * Copyright 2027 mcbabo
 * SPDX-License-Identifier: Apache-2.0
 */

package app.grapheneos.deskclock.timer.presentation

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.CircularWavyProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.WavyProgressIndicatorDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import app.grapheneos.deskclock.R
import app.grapheneos.deskclock.core.presentation.components.groupitems.ListGroup
import app.grapheneos.deskclock.core.presentation.screenPadding
import app.grapheneos.deskclock.core.theme.DeskClockTheme
import app.grapheneos.deskclock.timer.data.PomodoroPhase
import app.grapheneos.deskclock.timer.data.TimerMode
import app.grapheneos.deskclock.timer.presentation.components.PomodoroDurationRow
import app.grapheneos.deskclock.timer.presentation.components.PomodoroPhaseCountRow
import app.grapheneos.deskclock.timer.presentation.components.TimerKeypad
import app.grapheneos.deskclock.timer.presentation.components.TimerModeSelector
import app.grapheneos.deskclock.timer.util.TimerUtils
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimerScreen(
    uiState: TimerUiState,
    remainingMillisFlow: Flow<Long>,
    onIntent: (TimerIntent) -> Unit,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val pagerState = rememberPagerState(
        initialPage = uiState.mode.ordinal,
        pageCount = { TimerMode.entries.size }
    )
    val pagerScope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current

    LaunchedEffect(pagerState.isScrollInProgress, focusManager) {
        if (pagerState.isScrollInProgress) {
            focusManager.clearFocus()
        }
    }

    LaunchedEffect(pagerState, onIntent) {
        snapshotFlow { pagerState.currentPage }.drop(1).collect { page ->
            onIntent(TimerIntent.SelectMode(TimerMode.entries[page]))
        }
    }
    LaunchedEffect(uiState.mode, pagerState) {
        val targetPage = uiState.mode.ordinal
        if (pagerState.currentPage != targetPage) {
            pagerState.animateScrollToPage(targetPage)
        }
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.timer)) },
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
            TimerModeSelector(
                selectedMode = TimerMode.entries[pagerState.currentPage],
                enabled = !uiState.isStarted && !uiState.isRunning,
                onModeSelected = { mode ->
                    pagerScope.launch {
                        pagerState.animateScrollToPage(mode.ordinal)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .screenPadding()
            )
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                userScrollEnabled = !uiState.isStarted && !uiState.isRunning
            ) { page ->
                TimerPageContent(
                    uiState = uiState,
                    mode = TimerMode.entries[page],
                    remainingMillisFlow = remainingMillisFlow,
                    onIntent = onIntent
                )
            }
        }
    }
}

@Composable
private fun TimerPageContent(
    uiState: TimerUiState,
    mode: TimerMode,
    remainingMillisFlow: Flow<Long>,
    onIntent: (TimerIntent) -> Unit
) {
    val isActive = uiState.mode == mode && (uiState.isStarted || uiState.isFinished)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .screenPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = if (mode == TimerMode.POMODORO && !isActive) Arrangement.Top else Arrangement.Center
    ) {
        when {
            isActive -> {
                TimerRunningLayout(
                    uiState = uiState,
                    remainingMillisFlow = remainingMillisFlow,
                    onTogglePauseResume = { onIntent(TimerIntent.TogglePauseResume) },
                    onResetClick = { onIntent(TimerIntent.Reset) },
                    onSkipClick = { onIntent(TimerIntent.SkipPhase) }
                )
            }

            mode == TimerMode.POMODORO -> {
                PomodoroSetupLayout(
                    uiState = uiState,
                    onDurationChange = { phase, delta ->
                        onIntent(TimerIntent.AdjustPomodoroDuration(phase, delta))
                    },
                    onFocusPhaseCountChange = {
                        onIntent(TimerIntent.AdjustFocusPhaseCount(it))
                    },
                    onStartClick = { onIntent(TimerIntent.Start) }
                )
            }

            else -> {
                TimerSetupLayout(
                    uiState = uiState,
                    onDigitClick = { digit -> onIntent(TimerIntent.EnterDigit(digit)) },
                    onBackspace = { onIntent(TimerIntent.Backspace) },
                    onLongBackspace = { onIntent(TimerIntent.ClearInput) },
                    onStartClick = { onIntent(TimerIntent.Start) }
                )
            }
        }
    }
}

@Composable
private fun TimerSetupLayout(
    uiState: TimerUiState,
    onDigitClick: (Int) -> Unit,
    onBackspace: () -> Unit,
    onLongBackspace: () -> Unit,
    onStartClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(48.dp)
    ) {
        Text(
            text = TimerUtils.formatInputTime(uiState.inputTime),
            style = MaterialTheme.typography.displayLarge.copy(
                fontFeatureSettings = "tnum"
            ),
            color = if (uiState.canStart) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            }
        )

        TimerKeypad(
            onDigitClick = onDigitClick,
            onBackspace = onBackspace,
            onLongBackspace = onLongBackspace
        )

        StartButton(
            enabled = uiState.canStart,
            onClick = onStartClick
        )
    }
}

@Composable
private fun PomodoroSetupLayout(
    uiState: TimerUiState,
    onDurationChange: (PomodoroPhase, Int) -> Unit,
    onFocusPhaseCountChange: (Int) -> Unit,
    onStartClick: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        ListGroup {
            PomodoroDurationRow(
                label = stringResource(R.string.pomodoro_focus),
                minutes = uiState.focusDurationMinutes,
                onValueChange = { newValue ->
                    onDurationChange(
                        PomodoroPhase.FOCUS,
                        newValue - uiState.focusDurationMinutes
                    )
                },
                step = 5
            )
            PomodoroDurationRow(
                label = stringResource(R.string.pomodoro_short_break),
                minutes = uiState.shortBreakDurationMinutes,
                onValueChange = { newValue ->
                    onDurationChange(
                        PomodoroPhase.SHORT_BREAK,
                        newValue - uiState.shortBreakDurationMinutes
                    )
                },
                step = 5
            )
            PomodoroDurationRow(
                label = stringResource(R.string.pomodoro_long_break),
                minutes = uiState.longBreakDurationMinutes,
                onValueChange = { newValue ->
                    onDurationChange(
                        PomodoroPhase.LONG_BREAK,
                        newValue - uiState.longBreakDurationMinutes
                    )
                },
                step = 5
            )
            PomodoroPhaseCountRow(
                label = stringResource(R.string.pomodoro_focus_phases),
                count = uiState.focusSessionsBeforeLongBreak,
                onValueChange = { newValue ->
                    onFocusPhaseCountChange(
                        newValue - uiState.focusSessionsBeforeLongBreak
                    )
                }
            )
        }
        Text(
            text = stringResource(
                R.string.pomodoro_long_break_hint,
                uiState.focusSessionsBeforeLongBreak
            ),
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(12.dp))
        StartButton(
            enabled = uiState.canStart,
            onClick = onStartClick
        )
    }
}

@Composable
private fun StartButton(
    enabled: Boolean,
    onClick: () -> Unit
) {
    FilledTonalIconButton(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.size(96.dp),
        colors = IconButtonDefaults.filledTonalIconButtonColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
        )
    ) {
        Icon(
            imageVector = Icons.Filled.PlayArrow,
            contentDescription = stringResource(R.string.start),
            modifier = Modifier.size(36.dp)
        )
    }
}

@Composable
private fun TimerRunningLayout(
    uiState: TimerUiState,
    remainingMillisFlow: Flow<Long>,
    onTogglePauseResume: () -> Unit,
    onResetClick: () -> Unit,
    onSkipClick: () -> Unit
) {
    val primaryLabel = when {
        uiState.isFinished && uiState.mode == TimerMode.POMODORO -> {
            val nextPhase = uiState.nextPomodoroPhase ?: uiState.pomodoroPhase
            stringResource(
                R.string.start_next_phase,
                stringResource(nextPhase.labelRes())
            )
        }

        uiState.isFinished -> stringResource(R.string.restart)
        uiState.isRunning -> stringResource(R.string.pause)
        else -> stringResource(R.string.resume)
    }
    Column(
        modifier = Modifier.padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (uiState.mode == TimerMode.POMODORO) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = stringResource(uiState.pomodoroPhase.labelRes()),
                    style = MaterialTheme.typography.headlineSmall
                )
                Text(
                    text = stringResource(
                        R.string.pomodoro_cycle_progress,
                        uiState.completedPomodoros,
                        uiState.focusSessionsBeforeLongBreak
                    ),
                    style = MaterialTheme.typography.bodyMedium
                )
                if (uiState.isFinished) {
                    Text(
                        text = stringResource(
                            R.string.pomodoro_phase_finished,
                            stringResource(uiState.pomodoroPhase.labelRes())
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
        TimerIndicator(
            totalTime = uiState.totalTime,
            remainingMillisFlow = remainingMillisFlow,
            isRunning = uiState.isRunning
        )
        Spacer(modifier = Modifier.height(24.dp))
        if (uiState.mode == TimerMode.POMODORO) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(
                    onClick = onResetClick,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(text = stringResource(R.string.reset))
                }
                OutlinedButton(
                    onClick = onSkipClick,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(text = stringResource(R.string.skip))
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = onTogglePauseResume,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = primaryLabel, textAlign = TextAlign.Center)
            }
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(onClick = onResetClick) {
                    Text(text = stringResource(R.string.reset))
                }
                Button(onClick = onTogglePauseResume) {
                    Text(text = primaryLabel)
                }
            }
        }
    }
}

@Composable
private fun TimerIndicator(
    totalTime: Long,
    remainingMillisFlow: Flow<Long>,
    isRunning: Boolean
) {
    val remainingTimeMillis by remainingMillisFlow.collectAsState(initial = totalTime)

    val progress = if (totalTime > 0) {
        (remainingTimeMillis.toFloat() / totalTime).coerceIn(0f, 1f)
    } else {
        0f
    }

    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = WavyProgressIndicatorDefaults.ProgressAnimationSpec,
        label = "TimerProgressAnimation"
    )

    val wavelength = WavyProgressIndicatorDefaults.CircularWavelength

    Box(contentAlignment = Alignment.Center) {
        CircularWavyProgressIndicator(
            progress = { animatedProgress },
            modifier = Modifier.size(240.dp),
            amplitude = if (isRunning) {
                WavyProgressIndicatorDefaults.indicatorAmplitude
            } else {
                { 0f }
            },
            waveSpeed = if (isRunning) wavelength else 0.dp
        )
        Text(
            text = TimerUtils.formatRemainingTime(remainingTimeMillis),
            style = MaterialTheme.typography.displayMedium
        )
    }
}

@Preview
@Composable
fun TimerSetupPreview() {
    DeskClockTheme {
        TimerScreen(
            uiState = TimerUiState(inputTime = "001000"),
            remainingMillisFlow = flowOf(0L),
            onIntent = {},
            onSettingsClick = {},
        )
    }
}

@Preview
@Composable
fun TimerRunningPreview() {
    DeskClockTheme {
        TimerScreen(
            uiState = TimerUiState(
                isRunning = true,
                isStarted = true,
                isFinished = false,
                totalTime = 60000L
            ),
            remainingMillisFlow = flowOf(45000L),
            onIntent = {},
            onSettingsClick = {},
        )
    }
}

@Preview
@Composable
fun TimerPomodoroPreview() {
    DeskClockTheme {
        TimerScreen(
            uiState = TimerUiState(
                mode = TimerMode.POMODORO,
                pomodoroPhase = PomodoroPhase.FOCUS,
                completedPomodoros = 1,
                isRunning = true,
                isStarted = true,
                totalTime = 25 * 60_000L
            ),
            remainingMillisFlow = flowOf(15 * 60_000L),
            onIntent = {},
            onSettingsClick = {},
        )
    }
}

@Preview
@Composable
fun TimerPomodoroSetupPreview() {
    DeskClockTheme {
        TimerScreen(
            uiState = TimerUiState(
                mode = TimerMode.POMODORO,
                focusDurationMinutes = 5,
                shortBreakDurationMinutes = 25,
                longBreakDurationMinutes = 15,
                focusSessionsBeforeLongBreak = 12
            ),
            remainingMillisFlow = flowOf(0L),
            onIntent = {},
            onSettingsClick = {},
        )
    }
}
