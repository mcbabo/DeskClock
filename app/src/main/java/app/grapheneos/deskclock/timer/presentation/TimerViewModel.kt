/*
 * Copyright 2027 mcbabo
 * SPDX-License-Identifier: Apache-2.0
 */

package app.grapheneos.deskclock.timer.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.grapheneos.deskclock.timer.data.Pomodoro
import app.grapheneos.deskclock.timer.data.TimerMode
import app.grapheneos.deskclock.timer.data.TimerRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class TimerViewModel(
    private val timerRepository: TimerRepository
) : ViewModel() {

    val uiState: StateFlow<TimerUiState> = timerRepository.state
        .map { data ->
            TimerUiState(
                inputTime = data.inputTime,
                totalTime = data.totalMillis,
                isRunning = data.isRunning,
                isStarted = data.isStarted,
                isFinished = data.isFinished,
                mode = data.mode,
                pomodoroPhase = data.pomodoroPhase,
                nextPomodoroPhase = if (data.mode == TimerMode.POMODORO && data.isFinished) {
                    Pomodoro.nextPhase(
                        phase = data.pomodoroPhase,
                        completedPomodoros = data.completedPomodoros,
                        focusSessionsBeforeLongBreak = data.focusSessionsBeforeLongBreak
                    )
                } else {
                    null
                },
                completedPomodoros = data.completedPomodoros,
                focusDurationMinutes = data.focusDurationMinutes,
                shortBreakDurationMinutes = data.shortBreakDurationMinutes,
                longBreakDurationMinutes = data.longBreakDurationMinutes,
                focusSessionsBeforeLongBreak = data.focusSessionsBeforeLongBreak
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = TimerUiState()
        )

    val remainingMillis: Flow<Long> = timerRepository.remainingMillis

    fun handleIntent(intent: TimerIntent) {
        viewModelScope.launch {
            when (intent) {
                is TimerIntent.EnterDigit -> timerRepository.enterDigit(intent.digit)
                TimerIntent.Backspace -> timerRepository.backspace()
                TimerIntent.ClearInput -> timerRepository.clearInput()
                TimerIntent.Start -> timerRepository.start()
                TimerIntent.TogglePauseResume -> timerRepository.togglePauseResume()
                TimerIntent.Reset -> timerRepository.reset()
                is TimerIntent.SelectMode -> timerRepository.selectMode(intent.mode)
                is TimerIntent.AdjustPomodoroDuration -> timerRepository.adjustPomodoroDuration(
                    phase = intent.phase,
                    deltaMinutes = intent.deltaMinutes
                )

                is TimerIntent.AdjustFocusPhaseCount ->
                    timerRepository.adjustFocusPhaseCount(intent.delta)

                TimerIntent.SkipPhase -> timerRepository.skipPhase()
            }
        }
    }
}
