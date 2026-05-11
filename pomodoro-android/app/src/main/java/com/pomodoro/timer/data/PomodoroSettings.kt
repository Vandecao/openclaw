package com.pomodoro.timer.data

import kotlinx.serialization.Serializable

@Serializable
data class PomodoroSettings(
    val workMinutes: Int = 25,
    val shortBreakMinutes: Int = 5,
    val longBreakMinutes: Int = 15,
    val pomodorosBeforeLongBreak: Int = 4,
)
