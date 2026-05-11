package com.pomodoro.timer.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import com.pomodoro.timer.MainActivity
import com.pomodoro.timer.data.PomodoroSettings
import com.pomodoro.timer.data.TimerPhase
import com.pomodoro.timer.data.TimerStatus
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class PomodoroService : Service() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private var countdownJob: Job? = null

    override fun onCreate() {
        super.onCreate()
        ensureNotificationChannel()
        ServiceCompat.startForeground(
            this,
            NOTIFICATION_ID,
            buildNotification(TimerPhase.WORK, 0, TimerStatus.IDLE),
            ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE,
        )
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START -> handleStart()
            ACTION_PAUSE -> handlePause()
            ACTION_RESUME -> handleResume()
            ACTION_STOP -> handleStop()
            ACTION_PHASE_DONE -> handlePhaseDone()
        }
        return START_STICKY
    }

    private fun handleStart() {
        val settings = pendingSettings.value
        val phase = timerPhase.value
        remainingSeconds.value = phaseSeconds(phase, settings)
        timerStatus.value = TimerStatus.RUNNING
        startCountdown()
        updateNotification()
    }

    private fun handlePause() {
        countdownJob?.cancel()
        timerStatus.value = TimerStatus.PAUSED
        updateNotification()
    }

    private fun handleResume() {
        timerStatus.value = TimerStatus.RUNNING
        startCountdown()
        updateNotification()
    }

    private fun handleStop() {
        countdownJob?.cancel()
        val settings = pendingSettings.value
        timerStatus.value = TimerStatus.IDLE
        timerPhase.value = TimerPhase.WORK
        remainingSeconds.value = phaseSeconds(TimerPhase.WORK, settings)
        completedPomodoros.value = 0
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun handlePhaseDone() {
        countdownJob?.cancel()
        val settings = pendingSettings.value
        val currentPhase = timerPhase.value

        val nextPhase: TimerPhase
        if (currentPhase == TimerPhase.WORK) {
            val newCount = completedPomodoros.value + 1
            completedPomodoros.value = newCount
            nextPhase = if (newCount % settings.pomodorosBeforeLongBreak == 0) {
                TimerPhase.LONG_BREAK
            } else {
                TimerPhase.SHORT_BREAK
            }
        } else {
            nextPhase = TimerPhase.WORK
        }

        timerPhase.value = nextPhase
        remainingSeconds.value = phaseSeconds(nextPhase, settings)
        // Video continues — no video command emitted here. Only user actions affect video.
        timerStatus.value = TimerStatus.RUNNING
        startCountdown()
        updateNotification()
    }

    private fun startCountdown() {
        countdownJob?.cancel()
        countdownJob = scope.launch {
            while (remainingSeconds.value > 0) {
                delay(1_000L)
                remainingSeconds.value = (remainingSeconds.value - 1).coerceAtLeast(0)
                updateNotification()
            }
            sendPhaseDone()
        }
    }

    private fun sendPhaseDone() {
        startService(Intent(this, PomodoroService::class.java).setAction(ACTION_PHASE_DONE))
    }

    private fun updateNotification() {
        val mgr = getSystemService(NotificationManager::class.java)
        mgr.notify(NOTIFICATION_ID, buildNotification(timerPhase.value, remainingSeconds.value, timerStatus.value))
    }

    private fun buildNotification(phase: TimerPhase, secs: Int, status: TimerStatus): Notification {
        val mm = secs / 60
        val ss = secs % 60
        val timeStr = "%02d:%02d".format(mm, ss)
        val phaseLabel = when (phase) {
            TimerPhase.WORK -> "Foco"
            TimerPhase.SHORT_BREAK -> "Pausa Curta"
            TimerPhase.LONG_BREAK -> "Pausa Longa"
        }
        val statusLabel = when (status) {
            TimerStatus.RUNNING -> "Rodando"
            TimerStatus.PAUSED -> "Pausado"
            TimerStatus.IDLE -> "Pronto"
        }

        val launchPi = PendingIntent.getActivity(
            this, 0,
            Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val stopPi = PendingIntent.getService(
            this, 1,
            Intent(this, PomodoroService::class.java).setAction(ACTION_STOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle("Pomodoro · $phaseLabel")
            .setContentText("$timeStr · $statusLabel")
            .setContentIntent(launchPi)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setForegroundServiceBehavior(NotificationCompat.FOREGROUND_SERVICE_IMMEDIATE)
            .addAction(0, "Parar", stopPi)
            .build()
    }

    private fun ensureNotificationChannel() {
        val mgr = getSystemService(NotificationManager::class.java)
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Pomodoro Timer",
            NotificationManager.IMPORTANCE_LOW,
        ).apply {
            description = "Status do timer Pomodoro"
            setShowBadge(false)
        }
        mgr.createNotificationChannel(channel)
    }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?) = null

    companion object {
        const val ACTION_START = "com.pomodoro.timer.START"
        const val ACTION_PAUSE = "com.pomodoro.timer.PAUSE"
        const val ACTION_RESUME = "com.pomodoro.timer.RESUME"
        const val ACTION_STOP = "com.pomodoro.timer.STOP"
        private const val ACTION_PHASE_DONE = "com.pomodoro.timer.PHASE_DONE"

        private const val CHANNEL_ID = "pomodoro_timer"
        private const val NOTIFICATION_ID = 1001

        val timerStatus: MutableStateFlow<TimerStatus> = MutableStateFlow(TimerStatus.IDLE)
        val timerPhase: MutableStateFlow<TimerPhase> = MutableStateFlow(TimerPhase.WORK)
        val remainingSeconds: MutableStateFlow<Int> = MutableStateFlow(25 * 60)
        val completedPomodoros: MutableStateFlow<Int> = MutableStateFlow(0)
        val pendingSettings: MutableStateFlow<PomodoroSettings> = MutableStateFlow(PomodoroSettings())

        fun phaseSeconds(phase: TimerPhase, settings: PomodoroSettings): Int = when (phase) {
            TimerPhase.WORK -> settings.workMinutes * 60
            TimerPhase.SHORT_BREAK -> settings.shortBreakMinutes * 60
            TimerPhase.LONG_BREAK -> settings.longBreakMinutes * 60
        }

        val timerStatusState: StateFlow<TimerStatus> get() = timerStatus
        val timerPhaseState: StateFlow<TimerPhase> get() = timerPhase
        val remainingSecondsState: StateFlow<Int> get() = remainingSeconds
        val completedPomodorosState: StateFlow<Int> get() = completedPomodoros
    }
}
