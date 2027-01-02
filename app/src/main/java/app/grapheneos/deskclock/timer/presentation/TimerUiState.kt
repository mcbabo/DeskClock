/*
 * Copyright 2027 mcbabo
 * SPDX-License-Identifier: Apache-2.0
 */

package app.grapheneos.deskclock.timer.presentation

import androidx.annotation.StringRes
import androidx.compose.runtime.Immutable
import app.grapheneos.deskclock.R
import app.grapheneos.deskclock.timer.data.Pomodoro
import app.grapheneos.deskclock.timer.data.PomodoroPhase
import app.grapheneos.deskclock.timer.data.TimerMode

/**
 * UI state for the Timer screen.
 */
@Immutable
data class TimerUiState(
    val inputTime: String = "000000",
    val totalTime: Long = 0L,
    val isRunning: Boolean = false,
    val isStarted: Boolean = false,
    val isFinished: Boolean = false,
    val mode: TimerMode = TimerMode.REGULAR,
    val pomodoroPhase: PomodoroPhase = PomodoroPhase.FOCUS,
    val nextPomodoroPhase: PomodoroPhase? = null,
    val completedPomodoros: Int = 0,
    val focusDurationMinutes: Int = Pomodoro.DEFAULT_FOCUS_MINUTES,
    val shortBreakDurationMinutes: Int = Pomodoro.DEFAULT_SHORT_BREAK_MINUTES,
    val longBreakDurationMinutes: Int = Pomodoro.DEFAULT_LONG_BREAK_MINUTES,
    val focusSessionsBeforeLongBreak: Int = Pomodoro.DEFAULT_FOCUS_SESSIONS_BEFORE_LONG_BREAK
) {
    val canStart: Boolean
        get() = when (mode) {
            TimerMode.REGULAR -> inputTime.replace("0", "").isNotEmpty()
            TimerMode.POMODORO -> true
        }
}

/**
 * User intents for the Timer screen.
 */
sealed interface TimerIntent {
    data class EnterDigit(val digit: Int) : TimerIntent
    data object Backspace : TimerIntent
    data object ClearInput : TimerIntent
    data object Start : TimerIntent
    data object TogglePauseResume : TimerIntent
    data object Reset : TimerIntent
    data class SelectMode(val mode: TimerMode) : TimerIntent
    data class AdjustPomodoroDuration(
        val phase: PomodoroPhase,
        val deltaMinutes: Int
    ) : TimerIntent

    data class AdjustFocusPhaseCount(val delta: Int) : TimerIntent
    data object SkipPhase : TimerIntent
}

@StringRes
fun PomodoroPhase.labelRes(): Int = when (this) {
    PomodoroPhase.FOCUS -> R.string.pomodoro_focus
    PomodoroPhase.SHORT_BREAK -> R.string.pomodoro_short_break
    PomodoroPhase.LONG_BREAK -> R.string.pomodoro_long_break
}
