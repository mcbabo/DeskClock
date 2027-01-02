/*
 * Copyright 2027 mcbabo
 * SPDX-License-Identifier: Apache-2.0
 */

package app.grapheneos.deskclock.timer.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import app.grapheneos.deskclock.R
import app.grapheneos.deskclock.core.presentation.components.groupitems.ListGroupScope
import app.grapheneos.deskclock.timer.data.Pomodoro

@Composable
fun ListGroupScope.PomodoroDurationRow(
    label: String,
    minutes: Int,
    onValueChange: (Int) -> Unit,
    step: Int = 1
) {
    numberItem(
        label = label,
        value = minutes,
        valueText = stringResource(R.string.pomodoro_minutes, minutes),
        range = Pomodoro.MIN_DURATION_MINUTES..Pomodoro.MAX_DURATION_MINUTES,
        step = step,
        onValueChange = onValueChange,
        decreaseDescription = stringResource(R.string.decrease_duration, label),
        increaseDescription = stringResource(R.string.increase_duration, label)
    )
}

@Composable
fun ListGroupScope.PomodoroPhaseCountRow(
    label: String,
    count: Int,
    onValueChange: (Int) -> Unit,
    step: Int = 1
) {
    numberItem(
        label = label,
        value = count,
        range = Pomodoro.MIN_FOCUS_SESSIONS_BEFORE_LONG_BREAK..Pomodoro.MAX_FOCUS_SESSIONS_BEFORE_LONG_BREAK,
        step = step,
        onValueChange = onValueChange,
        decreaseDescription = stringResource(R.string.decrease_focus_phases),
        increaseDescription = stringResource(R.string.increase_focus_phases)
    )
}
