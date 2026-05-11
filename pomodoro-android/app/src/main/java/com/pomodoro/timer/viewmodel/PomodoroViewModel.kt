package com.pomodoro.timer.viewmodel

import android.app.Application
import android.content.Intent
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.pomodoro.timer.data.PomodoroSettings
import com.pomodoro.timer.data.Task
import com.pomodoro.timer.data.TimerPhase
import com.pomodoro.timer.data.TimerStatus
import com.pomodoro.timer.data.store.SettingsStore
import com.pomodoro.timer.service.PomodoroService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface VideoCommand {
    data object Play : VideoCommand
    data object Pause : VideoCommand
    data object Stop : VideoCommand
}

class PomodoroViewModel(app: Application) : AndroidViewModel(app) {

    private val settingsStore = SettingsStore(app)

    val timerStatus: StateFlow<TimerStatus> = PomodoroService.timerStatus
    val timerPhase: StateFlow<TimerPhase> = PomodoroService.timerPhase
    val remainingSeconds: StateFlow<Int> = PomodoroService.remainingSeconds
    val completedPomodoros: StateFlow<Int> = PomodoroService.completedPomodoros

    val settings: StateFlow<PomodoroSettings> = settingsStore.settings
        .stateIn(viewModelScope, SharingStarted.Eagerly, PomodoroSettings())

    val tasks: StateFlow<List<Task>> = settingsStore.tasks
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val videoUrl: StateFlow<String> = settingsStore.videoUrl
        .stateIn(viewModelScope, SharingStarted.Eagerly, "")

    private val _videoCommand = MutableStateFlow<VideoCommand?>(null)
    val videoCommand: StateFlow<VideoCommand?> = _videoCommand.asStateFlow()

    fun startTimer() {
        PomodoroService.pendingSettings.value = settings.value
        getApplication<Application>().startForegroundService(
            Intent(getApplication(), PomodoroService::class.java)
                .setAction(PomodoroService.ACTION_START),
        )
        _videoCommand.value = VideoCommand.Play
    }

    fun pauseTimer() {
        getApplication<Application>().startService(
            Intent(getApplication(), PomodoroService::class.java)
                .setAction(PomodoroService.ACTION_PAUSE),
        )
        _videoCommand.value = VideoCommand.Pause
    }

    fun resumeTimer() {
        getApplication<Application>().startService(
            Intent(getApplication(), PomodoroService::class.java)
                .setAction(PomodoroService.ACTION_RESUME),
        )
        _videoCommand.value = VideoCommand.Play
    }

    fun stopTimer() {
        getApplication<Application>().startService(
            Intent(getApplication(), PomodoroService::class.java)
                .setAction(PomodoroService.ACTION_STOP),
        )
        _videoCommand.value = VideoCommand.Stop
    }

    fun clearVideoCommand() {
        _videoCommand.value = null
    }

    fun setVideoUrl(url: String) {
        viewModelScope.launch {
            settingsStore.updateVideoUrl(url.trim())
        }
    }

    fun addTask(title: String) {
        if (title.isBlank()) return
        viewModelScope.launch {
            val updated = tasks.value + Task(title = title.trim())
            settingsStore.updateTasks(updated)
        }
    }

    fun editTask(task: Task, newTitle: String) {
        if (newTitle.isBlank()) return
        viewModelScope.launch {
            val updated = tasks.value.map { if (it.id == task.id) it.copy(title = newTitle.trim()) else it }
            settingsStore.updateTasks(updated)
        }
    }

    fun toggleTask(task: Task) {
        viewModelScope.launch {
            val updated = tasks.value.map { if (it.id == task.id) it.copy(isCompleted = !it.isCompleted) else it }
            settingsStore.updateTasks(updated)
        }
    }

    fun deleteTask(task: Task) {
        viewModelScope.launch {
            val updated = tasks.value.filter { it.id != task.id }
            settingsStore.updateTasks(updated)
        }
    }

    fun updateSettings(s: PomodoroSettings) {
        viewModelScope.launch {
            settingsStore.updateSettings(s)
        }
    }
}
