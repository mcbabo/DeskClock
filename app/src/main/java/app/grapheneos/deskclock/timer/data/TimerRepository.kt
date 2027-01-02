/*
 * Copyright 2027 mcbabo
 * SPDX-License-Identifier: Apache-2.0
 */

package app.grapheneos.deskclock.timer.data

import android.content.Context
import android.os.SystemClock
import app.grapheneos.deskclock.core.util.startTimerService
import app.grapheneos.deskclock.core.util.stopTimerService
import app.grapheneos.deskclock.timer.util.TimerUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

/**
 * Data layer for managing the state and lifecycle of a Timer.
 */
class TimerRepository(
    private val context: Context
) {
    private val _state = MutableStateFlow(TimerData())
    val state = _state.asStateFlow()

    private val repositoryScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var finishJob: Job? = null

    @OptIn(ExperimentalCoroutinesApi::class)
    val remainingMillis: Flow<Long> = state.flatMapLatest { d ->
        if (d.isRunning) {
            flow {
                while (true) {
                    emit(d.getRemainingTime())
                    delay(100.milliseconds)
                }
            }
        } else {
            flowOf(d.getRemainingTime())
        }
    }

    fun selectMode(mode: TimerMode) {
        val current = _state.value
        if (current.mode == mode || current.isStarted || current.isRunning) return

        finishJob?.cancel()
        val duration = if (mode == TimerMode.POMODORO) {
            current.durationMillis(PomodoroPhase.FOCUS)
        } else {
            TimerUtils.parseInputToMillis(current.inputTime)
        }
        _state.update {
            it.copy(
                mode = mode,
                totalMillis = duration,
                remainingTimeAtStart = duration,
                startTime = null,
                isStarted = false,
                isRunning = false,
                isFinished = false,
                pomodoroPhase = PomodoroPhase.FOCUS,
                completedPomodoros = 0,
                isPomodoroPhaseCounted = false
            )
        }
        context.stopTimerService()
    }

    fun adjustPomodoroDuration(phase: PomodoroPhase, deltaMinutes: Int) {
        val current = _state.value
        if (current.mode != TimerMode.POMODORO || current.isStarted || current.isRunning) return

        _state.update { state ->
            val oldMinutes = Pomodoro.durationMinutes(
                phase = phase,
                focusMinutes = state.focusDurationMinutes,
                shortBreakMinutes = state.shortBreakDurationMinutes,
                longBreakMinutes = state.longBreakDurationMinutes
            )
            val newMinutes = (oldMinutes + deltaMinutes).coerceIn(
                Pomodoro.MIN_DURATION_MINUTES,
                Pomodoro.MAX_DURATION_MINUTES
            )
            if (newMinutes == oldMinutes) return@update state

            val updated = when (phase) {
                PomodoroPhase.FOCUS -> state.copy(focusDurationMinutes = newMinutes)
                PomodoroPhase.SHORT_BREAK -> state.copy(shortBreakDurationMinutes = newMinutes)
                PomodoroPhase.LONG_BREAK -> state.copy(longBreakDurationMinutes = newMinutes)
            }
            if (phase == state.pomodoroPhase) {
                val duration = updated.durationMillis(phase)
                updated.copy(totalMillis = duration, remainingTimeAtStart = duration)
            } else {
                updated
            }
        }
    }

    fun adjustFocusPhaseCount(delta: Int) {
        val current = _state.value
        if (current.mode != TimerMode.POMODORO || current.isStarted || current.isRunning) return

        _state.update { state ->
            val newCount = (state.focusSessionsBeforeLongBreak + delta).coerceIn(
                Pomodoro.MIN_FOCUS_SESSIONS_BEFORE_LONG_BREAK,
                Pomodoro.MAX_FOCUS_SESSIONS_BEFORE_LONG_BREAK
            )
            if (newCount == state.focusSessionsBeforeLongBreak) {
                state
            } else {
                state.copy(focusSessionsBeforeLongBreak = newCount)
            }
        }
    }

    fun start() {
        val current = _state.value
        if (current.mode == TimerMode.POMODORO && current.isFinished) {
            startNextPomodoroPhase()
            return
        }

        val now = SystemClock.elapsedRealtime()
        var didStart = false
        _state.update { state ->
            if (state.isRunning) return@update state

            val remaining = state.getRemainingTime(now)
            val startRemaining = if (remaining <= 0L && state.isFinished &&
                state.mode == TimerMode.REGULAR
            ) {
                state.totalMillis
            } else {
                remaining
            }
            if (startRemaining <= 0L) return@update state

            didStart = true
            state.copy(
                isStarted = true,
                isRunning = true,
                startTime = now,
                remainingTimeAtStart = startRemaining,
                totalMillis = if (state.totalMillis == 0L) startRemaining else state.totalMillis,
                isFinished = false
            )
        }
        if (!didStart) return

        context.startTimerService()
        scheduleFinish()
    }

    private fun startNextPomodoroPhase() {
        val current = _state.value
        if (current.mode != TimerMode.POMODORO || !current.isFinished) return

        val nextPhase = Pomodoro.nextPhase(
            phase = current.pomodoroPhase,
            completedPomodoros = current.completedPomodoros,
            focusSessionsBeforeLongBreak = current.focusSessionsBeforeLongBreak
        )
        val nextCompleted = Pomodoro.completedCountForNextPhase(
            phase = current.pomodoroPhase,
            completedPomodoros = current.completedPomodoros
        )
        startPomodoroPhase(nextPhase, nextCompleted)
    }

    private fun startPomodoroPhase(
        phase: PomodoroPhase,
        completedPomodoros: Int,
        replaceRunning: Boolean = false
    ) {
        val current = _state.value
        if (current.mode != TimerMode.POMODORO) return

        val duration = current.durationMillis(phase)
        val now = SystemClock.elapsedRealtime()
        var didStart = false
        _state.update { state ->
            if (state.mode != TimerMode.POMODORO || (state.isRunning && !replaceRunning)) {
                return@update state
            }

            didStart = true
            state.copy(
                pomodoroPhase = phase,
                completedPomodoros = completedPomodoros,
                totalMillis = duration,
                remainingTimeAtStart = duration,
                startTime = now,
                isStarted = true,
                isRunning = true,
                isFinished = false,
                isPomodoroPhaseCounted = false
            )
        }
        if (!didStart) return

        context.startTimerService()
        scheduleFinish()
    }

    private fun scheduleFinish() {
        finishJob?.cancel()
        val current = _state.value
        val startTime = current.startTime
        if (!current.isRunning || current.isFinished || startTime == null) return

        val remaining = current.getRemainingTime()
        if (remaining <= 0L) {
            completePhase(startTime)
            return
        }

        finishJob = repositoryScope.launch {
            delay(remaining.milliseconds)
            completePhase(startTime)
        }
    }

    private fun completePhase(startTime: Long) {
        _state.update { current ->
            if (!current.isRunning || current.startTime != startTime) return@update current

            val shouldCountFocus = current.mode == TimerMode.POMODORO &&
                    current.pomodoroPhase == PomodoroPhase.FOCUS &&
                    !current.isPomodoroPhaseCounted
            val completedPomodoros = if (shouldCountFocus) {
                (current.completedPomodoros + 1).coerceAtMost(
                    current.focusSessionsBeforeLongBreak
                )
            } else {
                current.completedPomodoros
            }
            current.copy(
                isFinished = true,
                isRunning = false,
                startTime = null,
                remainingTimeAtStart = 0L,
                completedPomodoros = completedPomodoros,
                isPomodoroPhaseCounted = current.isPomodoroPhaseCounted || shouldCountFocus
            )
        }
    }

    fun pause() {
        finishJob?.cancel()
        _state.update { current ->
            if (!current.isRunning) return@update current
            current.copy(
                isRunning = false,
                startTime = null,
                remainingTimeAtStart = current.getRemainingTime().coerceAtLeast(0L)
            )
        }
    }

    fun reset() {
        finishJob?.cancel()
        _state.update { current ->
            val duration = if (current.mode == TimerMode.POMODORO) {
                current.durationMillis(PomodoroPhase.FOCUS)
            } else {
                TimerUtils.parseInputToMillis(current.inputTime)
            }
            current.copy(
                totalMillis = duration,
                remainingTimeAtStart = duration,
                startTime = null,
                isStarted = false,
                isRunning = false,
                isFinished = false,
                pomodoroPhase = PomodoroPhase.FOCUS,
                completedPomodoros = 0,
                isPomodoroPhaseCounted = false
            )
        }
        context.stopTimerService()
    }

    fun togglePauseResume() {
        if (_state.value.isRunning) pause() else start()
    }

    fun skipPhase() {
        val current = _state.value
        if (current.mode != TimerMode.POMODORO || (!current.isStarted && !current.isFinished)) {
            return
        }

        val nextPhase = Pomodoro.nextPhase(
            phase = current.pomodoroPhase,
            completedPomodoros = current.completedPomodoros,
            focusSessionsBeforeLongBreak = current.focusSessionsBeforeLongBreak
        )
        val nextCompleted = Pomodoro.completedCountForNextPhase(
            phase = current.pomodoroPhase,
            completedPomodoros = current.completedPomodoros
        )
        finishJob?.cancel()
        startPomodoroPhase(nextPhase, nextCompleted, replaceRunning = true)
    }

    fun addTime(millis: Long) {
        if (millis <= 0L) return

        val now = SystemClock.elapsedRealtime()
        _state.update { current ->
            val remaining = if (current.isFinished) 0L else current.getRemainingTime(now)
            val newRemaining = (remaining + millis).coerceAtLeast(0L)
            current.copy(
                remainingTimeAtStart = newRemaining,
                totalMillis = current.totalMillis + millis,
                startTime = if (current.isRunning) now else null,
                inputTime = if (current.mode == TimerMode.REGULAR) {
                    TimerUtils.formatMillisToInput(newRemaining)
                } else {
                    current.inputTime
                },
                isFinished = false
            )
        }
        if (_state.value.isRunning) {
            scheduleFinish()
        }
    }

    fun enterDigit(digit: Int) {
        _state.update { current ->
            if (current.mode != TimerMode.REGULAR || current.isStarted || current.isRunning) {
                return@update current
            }
            val currentInput = current.inputTime.replaceFirst("^0+".toRegex(), "")
            if (currentInput.length >= 6) return@update current
            val newInput = (currentInput + digit).padStart(6, '0')
            val parsedTimeMs = TimerUtils.parseInputToMillis(newInput)
            current.copy(
                inputTime = newInput,
                totalMillis = parsedTimeMs,
                remainingTimeAtStart = parsedTimeMs,
                isStarted = false,
                isFinished = false
            )
        }
    }

    fun backspace() {
        _state.update { current ->
            if (current.mode != TimerMode.REGULAR || current.isStarted || current.isRunning) {
                return@update current
            }
            val newInput = ("0" + current.inputTime.dropLast(1)).padStart(6, '0')
            val parsedTimeMs = TimerUtils.parseInputToMillis(newInput)
            current.copy(
                inputTime = newInput,
                totalMillis = parsedTimeMs,
                remainingTimeAtStart = parsedTimeMs,
                isStarted = false,
                isFinished = false
            )
        }
    }

    fun clearInput() {
        _state.update { current ->
            if (current.mode != TimerMode.REGULAR || current.isStarted || current.isRunning) {
                return@update current
            }
            current.copy(
                inputTime = "000000",
                totalMillis = 0L,
                remainingTimeAtStart = 0L,
                isStarted = false,
                isFinished = false
            )
        }
    }
}
