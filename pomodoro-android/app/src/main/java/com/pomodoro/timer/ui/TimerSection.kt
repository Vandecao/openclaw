package com.pomodoro.timer.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pomodoro.timer.data.PomodoroSettings
import com.pomodoro.timer.data.TimerPhase
import com.pomodoro.timer.data.TimerStatus

@Composable
fun TimerSection(
    phase: TimerPhase,
    status: TimerStatus,
    remainingSeconds: Int,
    completedPomodoros: Int,
    settings: PomodoroSettings,
    onStart: () -> Unit,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onStop: () -> Unit,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val mm = remainingSeconds / 60
    val ss = remainingSeconds % 60
    val timeText = "%02d:%02d".format(mm, ss)

    val phaseLabel = when (phase) {
        TimerPhase.WORK -> "Foco"
        TimerPhase.SHORT_BREAK -> "Pausa Curta"
        TimerPhase.LONG_BREAK -> "Pausa Longa"
    }
    val phaseColor = when (phase) {
        TimerPhase.WORK -> Color(0xFFE53935)
        TimerPhase.SHORT_BREAK -> Color(0xFF43A047)
        TimerPhase.LONG_BREAK -> Color(0xFF1E88E5)
    }

    val posInCycle = completedPomodoros % settings.pomodorosBeforeLongBreak
    val totalDots = settings.pomodorosBeforeLongBreak

    Column(
        modifier = modifier.padding(horizontal = 24.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        AssistChip(
            onClick = {},
            label = { Text(phaseLabel) },
            colors = AssistChipDefaults.assistChipColors(
                containerColor = phaseColor.copy(alpha = 0.15f),
                labelColor = phaseColor,
            ),
        )

        Spacer(Modifier.height(8.dp))

        Text(
            text = timeText,
            fontSize = 72.sp,
            fontWeight = FontWeight.Light,
            color = MaterialTheme.colorScheme.onSurface,
        )

        Spacer(Modifier.height(8.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            repeat(totalDots) { idx ->
                Text(
                    text = if (idx < posInCycle) "●" else "○",
                    color = if (idx < posInCycle) phaseColor else MaterialTheme.colorScheme.outline,
                    fontSize = 18.sp,
                )
            }
        }

        Spacer(Modifier.height(20.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth(),
        ) {
            if (status != TimerStatus.IDLE) {
                IconButton(onClick = onStop, modifier = Modifier.size(56.dp)) {
                    Icon(
                        imageVector = Icons.Filled.Stop,
                        contentDescription = "Parar",
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(32.dp),
                    )
                }
            }

            when (status) {
                TimerStatus.IDLE -> {
                    IconButton(onClick = onStart, modifier = Modifier.size(72.dp)) {
                        Icon(
                            imageVector = Icons.Filled.PlayArrow,
                            contentDescription = "Iniciar",
                            tint = phaseColor,
                            modifier = Modifier.size(48.dp),
                        )
                    }
                }
                TimerStatus.RUNNING -> {
                    IconButton(onClick = onPause, modifier = Modifier.size(72.dp)) {
                        Icon(
                            imageVector = Icons.Filled.Pause,
                            contentDescription = "Pausar",
                            tint = phaseColor,
                            modifier = Modifier.size(48.dp),
                        )
                    }
                }
                TimerStatus.PAUSED -> {
                    IconButton(onClick = onResume, modifier = Modifier.size(72.dp)) {
                        Icon(
                            imageVector = Icons.Filled.PlayArrow,
                            contentDescription = "Continuar",
                            tint = phaseColor,
                            modifier = Modifier.size(48.dp),
                        )
                    }
                }
            }

            IconButton(onClick = onSettingsClick) {
                Icon(
                    imageVector = Icons.Filled.Settings,
                    contentDescription = "Configurações",
                    tint = MaterialTheme.colorScheme.outline,
                )
            }
        }
    }
}
