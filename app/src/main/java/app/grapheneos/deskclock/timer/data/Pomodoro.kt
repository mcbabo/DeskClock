/*
 * Copyright 2027 mcbabo
 * SPDX-License-Identifier: Apache-2.0
 */

package app.grapheneos.deskclock.timer.data

import kotlin.time.Duration.Companion.minutes

/**
 * Pomodoro cycle configuration and phase transitions.
 */
object Pomodoro {
    const val DEFAULT_FOCUS_MINUTES = 25
    const val DEFAULT_SHORT_BREAK_MINUTES = 5
    const val DEFAULT_LONG_BREAK_MINUTES = 15
    const val MIN_DURATION_MINUTES = 1
    const val MAX_DURATION_MINUTES = 99
    const val DEFAULT_FOCUS_SESSIONS_BEFORE_LONG_BREAK = 4
    const val MIN_FOCUS_SESSIONS_BEFORE_LONG_BREAK = 1
    const val MAX_FOCUS_SESSIONS_BEFORE_LONG_BREAK = 12

    fun durationMinutes(
        phase: PomodoroPhase,
        focusMinutes: Int,
        shortBreakMinutes: Int,
        longBreakMinutes: Int
    ): Int = when (phase) {
        PomodoroPhase.FOCUS -> focusMinutes
        PomodoroPhase.SHORT_BREAK -> shortBreakMinutes
        PomodoroPhase.LONG_BREAK -> longBreakMinutes
    }

    fun durationMillis(
        phase: PomodoroPhase,
        focusMinutes: Int,
        shortBreakMinutes: Int,
        longBreakMinutes: Int
    ): Long = durationMinutes(
        phase = phase,
        focusMinutes = focusMinutes,
        shortBreakMinutes = shortBreakMinutes,
        longBreakMinutes = longBreakMinutes
    ).minutes.inWholeMilliseconds

    /**
     * Returns the phase that follows [phase], using the configured cycle length.
     */
    fun nextPhase(
        phase: PomodoroPhase,
        completedPomodoros: Int,
        focusSessionsBeforeLongBreak: Int = DEFAULT_FOCUS_SESSIONS_BEFORE_LONG_BREAK
    ): PomodoroPhase {
        val cycleLength = focusSessionsBeforeLongBreak.coerceAtLeast(
            MIN_FOCUS_SESSIONS_BEFORE_LONG_BREAK
        )
        return when (phase) {
            PomodoroPhase.FOCUS -> {
                if (completedPomodoros > 0 && completedPomodoros % cycleLength == 0) {
                    PomodoroPhase.LONG_BREAK
                } else {
                    PomodoroPhase.SHORT_BREAK
                }
            }

            PomodoroPhase.SHORT_BREAK,
            PomodoroPhase.LONG_BREAK -> PomodoroPhase.FOCUS
        }
    }

    fun completedCountForNextPhase(
        phase: PomodoroPhase,
        completedPomodoros: Int
    ): Int = if (phase == PomodoroPhase.LONG_BREAK) {
        0
    } else {
        completedPomodoros
    }
}

enum class PomodoroPhase {
    FOCUS,
    SHORT_BREAK,
    LONG_BREAK
}

enum class TimerMode {
    REGULAR,
    POMODORO
}
