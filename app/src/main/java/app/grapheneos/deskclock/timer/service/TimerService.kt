/*
 * Copyright 2027 mcbabo
 * SPDX-License-Identifier: Apache-2.0
 */

package app.grapheneos.deskclock.timer.service

import android.Manifest
import android.app.Notification
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ServiceInfo
import android.util.Log
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import app.grapheneos.deskclock.R
import app.grapheneos.deskclock.core.notification.baseNotificationBuilder
import app.grapheneos.deskclock.core.service.BaseAlertService
import app.grapheneos.deskclock.core.util.Constants
import app.grapheneos.deskclock.core.util.Intents
import app.grapheneos.deskclock.settings.data.SettingsRepository
import app.grapheneos.deskclock.timer.data.PomodoroPhase
import app.grapheneos.deskclock.timer.data.TimerData
import app.grapheneos.deskclock.timer.data.TimerMode
import app.grapheneos.deskclock.timer.data.TimerRepository
import app.grapheneos.deskclock.timer.util.TimerUtils
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import org.koin.android.ext.android.inject

/**
 * Foreground service that tracks the countdown of an active timer and handles the finished state.
 */
class TimerService : BaseAlertService(Constants.Timer.PM_TAG) {
    private val timerRepository: TimerRepository by inject()
    private val settingsRepository: SettingsRepository by inject()

    private var isSoundPlaying = false
    private var autoStartTransition = false
    private var observationJob: Job? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        observeTimer()
        return START_STICKY
    }

    private fun observeTimer() {
        if (observationJob != null) return
        observationJob = serviceScope.launch {
            combine(timerRepository.state, timerRepository.remainingMillis) { state, remaining ->
                state to (remaining / 1000)
            }
                .distinctUntilChanged()
                .collect { (state, _) ->
                    val remaining = state.getRemainingTime()

                    if (state.isStarted && remaining > 0) {
                        if (isSoundPlaying && !autoStartTransition) {
                            audioPlayer.stop()
                            vibrationManager.stop()
                        }
                        isSoundPlaying = false
                        autoStartTransition = false
                        showNotification(state)
                    } else if (state.isFinished) {
                        handleFinishedState(state)
                    } else {
                        stopSelf()
                    }
                }
        }
    }

    private suspend fun handleFinishedState(state: TimerData) {
        if (isSoundPlaying) {
            showNotification(state)
            return
        }

        isSoundPlaying = true
        val appSettings = settingsRepository.settings.first()
        val autoStart = state.mode == TimerMode.POMODORO && appSettings.pomodoroAutoStart
        val ringtoneVolume = if (appSettings.useCustomRingtoneVolume) {
            appSettings.ringtoneVolume
        } else {
            null
        }

        if (autoStart) {
            autoStartTransition = true
        } else {
            launchPopUp()
        }
        startAlert(
            loop = !autoStart,
            volume = ringtoneVolume,
            graduallyIncreaseVolume = appSettings.graduallyIncreaseVolume,
            graduallyIncreaseVolumeDuration = appSettings.graduallyIncreaseVolumeDuration
        )
        showNotification(state)
        if (autoStart) {
            timerRepository.start()
        }
    }

    private fun launchPopUp() {
        val intent = Intents.Timer.createTimerPopUpIntent(this)
        startActivity(intent)
    }

    private fun showNotification(state: TimerData) {
        val notification = buildTimerNotification(state)

        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
            == PackageManager.PERMISSION_GRANTED
        ) {
            startForeground(
                Constants.Notifications.Timer.NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
            )
        } else {
            Log.e(Constants.TAG_TIMER_SERVICE, "Notification permission NOT granted")
        }
    }

    private fun buildTimerNotification(state: TimerData): Notification {
        val remaining = state.getRemainingTime()
        val formattedTime = TimerUtils.formatRemainingTime(remaining)

        return baseNotificationBuilder(
            channelId = Constants.Notifications.Timer.CHANNEL_ID,
            icon = R.drawable.ic_hourglass
        )
            .setContentTitle(getNotificationTitle(state))
            .setContentText(
                if (state.isFinished) getString(R.string.timer_finished) else formattedTime
            )
            .setOngoing(state.isRunning)
            .setOnlyAlertOnce(true)
            .addAction(buildPauseAction(state))
            .addAction(
                android.R.drawable.ic_menu_close_clear_cancel,
                getString(R.string.reset),
                Intents.Timer.createTimerReceiverPendingIntent(this, Constants.Timer.ACTION_RESET)
            )
            .build()
    }

    private fun getNotificationTitle(state: TimerData): String {
        if (state.mode != TimerMode.POMODORO) return getString(R.string.timer)

        val phaseLabel = when (state.pomodoroPhase) {
            PomodoroPhase.FOCUS -> R.string.pomodoro_focus
            PomodoroPhase.SHORT_BREAK -> R.string.pomodoro_short_break
            PomodoroPhase.LONG_BREAK -> R.string.pomodoro_long_break
        }
        return getString(phaseLabel)
    }

    private fun buildPauseAction(state: TimerData): NotificationCompat.Action {
        val icon = if (state.isRunning) {
            android.R.drawable.ic_media_pause
        } else {
            android.R.drawable.ic_media_play
        }
        val title = when {
            state.isRunning -> getString(R.string.pause)
            state.isFinished -> getString(R.string.start)
            else -> getString(R.string.resume)
        }
        return NotificationCompat.Action(
            icon,
            title,
            Intents.Timer.createTimerReceiverPendingIntent(
                this,
                Constants.Timer.ACTION_PAUSE_RESUME
            )
        )
    }

    override fun onDestroy() {
        observationJob = null
        isSoundPlaying = false
        autoStartTransition = false
        super.onDestroy()
    }
}
