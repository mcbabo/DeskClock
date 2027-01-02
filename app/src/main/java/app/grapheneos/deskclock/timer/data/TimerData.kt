/*
 * Copyright 2027 mcbabo
 * SPDX-License-Identifier: Apache-2.0
 */

package app.grapheneos.deskclock.timer.data

import android.os.SystemClock

data class TimerData(
    val inputTime: String = "000000",
    val totalMillis: Long = 0L,
    val remainingTimeAtStart: Long = 0L,
    val startTime: Long? = null,
    val isStarted: Boolean = false,
    val isRunning: Boolean = false,
    val isFinished: Boolean = false,
    val mode: TimerMode = TimerMode.REGULAR,
    val pomodoroPhase: PomodoroPhase = PomodoroPhase.FOCUS,
    val completedPomodoros: Int = 0,
    val focusDurationMinutes: Int = Pomodoro.DEFAULT_FOCUS_MINUTES,
    val shortBreakDurationMinutes: Int = Pomodoro.DEFAULT_SHORT_BREAK_MINUTES,
    val longBreakDurationMinutes: Int = Pomodoro.DEFAULT_LONG_BREAK_MINUTES,
    val isPomodoroPhaseCounted: Boolean = false,
    val focusSessionsBeforeLongBreak: Int = Pomodoro.DEFAULT_FOCUS_SESSIONS_BEFORE_LONG_BREAK
) {
    fun getRemainingTime(now: Long = SystemClock.elapsedRealtime()): Long {
        return if (startTime != null) {
            remainingTimeAtStart - (now - startTime)
        } else {
            remainingTimeAtStart
        }
    }

    fun durationMillis(phase: PomodoroPhase = pomodoroPhase): Long {
        return Pomodoro.durationMillis(
            phase = phase,
            focusMinutes = focusDurationMinutes,
            shortBreakMinutes = shortBreakDurationMinutes,
            longBreakMinutes = longBreakDurationMinutes
        )
    }

    val progress: Float
        get() = if (totalMillis > 0) {
            (getRemainingTime().toFloat() / totalMillis).coerceIn(0f, 1f)
        } else {
            0f
        }
}
