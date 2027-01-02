/*
 * Copyright 2027 mcbabo
 * SPDX-License-Identifier: Apache-2.0
 */

package app.grapheneos.deskclock.timer.presentation.popup

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.grapheneos.deskclock.settings.data.SettingsRepository
import app.grapheneos.deskclock.settings.presentation.AppSettingsUiModel
import app.grapheneos.deskclock.settings.presentation.toUiModel
import app.grapheneos.deskclock.timer.data.TimerRepository
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.minutes

class TimerPopUpViewModel(
    private val timerRepository: TimerRepository,
    settingsRepository: SettingsRepository
) : ViewModel() {
    val uiState: StateFlow<TimerPopUpUiState> = combine(
        timerRepository.state,
        timerRepository.remainingMillis,
        settingsRepository.settings
    ) { _, remaining, settings ->
        TimerPopUpUiState(
            remainingTime = remaining,
            style = settings.timerPopUpStyle
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = TimerPopUpUiState()
    )

    val settings: StateFlow<AppSettingsUiModel?> = settingsRepository.settings
        .map { it.toUiModel() }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = null
        )

    private val _effect = Channel<TimerPopUpEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    fun handleIntent(action: TimerPopUpIntent) {
        when (action) {
            TimerPopUpIntent.Stop -> {
                viewModelScope.launch {
                    timerRepository.pause()
                    _effect.send(TimerPopUpEffect.Finish)
                }
            }

            TimerPopUpIntent.AddMinute -> {
                timerRepository.addTime(1.minutes.inWholeMilliseconds)
            }
        }
    }
}
