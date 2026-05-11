package com.pomodoro.timer.data.store

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.pomodoro.timer.data.PomodoroSettings
import com.pomodoro.timer.data.Task
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "pomodoro_prefs")

class SettingsStore(context: Context) {
    private val store = context.applicationContext.dataStore

    private object Keys {
        val WORK_MINUTES = intPreferencesKey("work_minutes")
        val SHORT_BREAK_MINUTES = intPreferencesKey("short_break_minutes")
        val LONG_BREAK_MINUTES = intPreferencesKey("long_break_minutes")
        val POMODOROS_BEFORE_LONG = intPreferencesKey("pomodoros_before_long")
        val TASKS_JSON = stringPreferencesKey("tasks_json")
        val VIDEO_URL = stringPreferencesKey("video_url")
    }

    val settings: Flow<PomodoroSettings> = store.data.map { prefs ->
        PomodoroSettings(
            workMinutes = prefs[Keys.WORK_MINUTES] ?: 25,
            shortBreakMinutes = prefs[Keys.SHORT_BREAK_MINUTES] ?: 5,
            longBreakMinutes = prefs[Keys.LONG_BREAK_MINUTES] ?: 15,
            pomodorosBeforeLongBreak = prefs[Keys.POMODOROS_BEFORE_LONG] ?: 4,
        )
    }

    val tasks: Flow<List<Task>> = store.data.map { prefs ->
        val json = prefs[Keys.TASKS_JSON] ?: return@map emptyList()
        runCatching { Json.decodeFromString<List<Task>>(json) }.getOrElse { emptyList() }
    }

    val videoUrl: Flow<String> = store.data.map { prefs ->
        prefs[Keys.VIDEO_URL] ?: ""
    }

    suspend fun updateSettings(settings: PomodoroSettings) {
        store.edit { prefs ->
            prefs[Keys.WORK_MINUTES] = settings.workMinutes
            prefs[Keys.SHORT_BREAK_MINUTES] = settings.shortBreakMinutes
            prefs[Keys.LONG_BREAK_MINUTES] = settings.longBreakMinutes
            prefs[Keys.POMODOROS_BEFORE_LONG] = settings.pomodorosBeforeLongBreak
        }
    }

    suspend fun updateTasks(tasks: List<Task>) {
        store.edit { prefs ->
            prefs[Keys.TASKS_JSON] = Json.encodeToString(tasks)
        }
    }

    suspend fun updateVideoUrl(url: String) {
        store.edit { prefs ->
            prefs[Keys.VIDEO_URL] = url
        }
    }
}
