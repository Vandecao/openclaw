package com.pomodoro.timer.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import com.pomodoro.timer.viewmodel.PomodoroViewModel

@Composable
fun PomodoroScreen(viewModel: PomodoroViewModel) {
    val timerStatus by viewModel.timerStatus.collectAsState()
    val timerPhase by viewModel.timerPhase.collectAsState()
    val remainingSeconds by viewModel.remainingSeconds.collectAsState()
    val completedPomodoros by viewModel.completedPomodoros.collectAsState()
    val settings by viewModel.settings.collectAsState()
    val tasks by viewModel.tasks.collectAsState()
    val videoUrl by viewModel.videoUrl.collectAsState()
    val videoCommand by viewModel.videoCommand.collectAsState()

    var showSettings by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val notifPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { /* no-op: timer starts regardless */ }

    fun requestNotifAndStart() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) {
            notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
        viewModel.startTimer()
    }

    val videoVisible = videoUrl.isNotBlank()

    Scaffold(modifier = Modifier.fillMaxSize()) { _ ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding(),
        ) {
            if (videoVisible) {
                VideoSection(
                    videoUrl = videoUrl,
                    command = videoCommand,
                    onCommandConsumed = viewModel::clearVideoCommand,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                )
                HorizontalDivider()
            }

            TimerSection(
                phase = timerPhase,
                status = timerStatus,
                remainingSeconds = remainingSeconds,
                completedPomodoros = completedPomodoros,
                settings = settings,
                onStart = ::requestNotifAndStart,
                onPause = viewModel::pauseTimer,
                onResume = viewModel::resumeTimer,
                onStop = viewModel::stopTimer,
                onSettingsClick = { showSettings = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
            )

            HorizontalDivider()

            VideoUrlInput(
                currentUrl = videoUrl,
                onUrlSet = viewModel::setVideoUrl,
            )

            HorizontalDivider()

            TasksSection(
                tasks = tasks,
                onAdd = viewModel::addTask,
                onEdit = viewModel::editTask,
                onToggle = viewModel::toggleTask,
                onDelete = viewModel::deleteTask,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
            )
        }
    }

    if (showSettings) {
        SettingsSheet(
            settings = settings,
            onDismiss = { showSettings = false },
            onSave = { newSettings ->
                viewModel.updateSettings(newSettings)
                showSettings = false
            },
        )
    }
}
