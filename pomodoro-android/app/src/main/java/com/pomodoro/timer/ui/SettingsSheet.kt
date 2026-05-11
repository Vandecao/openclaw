package com.pomodoro.timer.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.pomodoro.timer.data.PomodoroSettings

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsSheet(
    settings: PomodoroSettings,
    onDismiss: () -> Unit,
    onSave: (PomodoroSettings) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var workText by remember { mutableStateOf(settings.workMinutes.toString()) }
    var shortBreakText by remember { mutableStateOf(settings.shortBreakMinutes.toString()) }
    var longBreakText by remember { mutableStateOf(settings.longBreakMinutes.toString()) }
    var pomodorosText by remember { mutableStateOf(settings.pomodorosBeforeLongBreak.toString()) }

    val workErr = workText.toIntOrNull()?.let { it !in 1..120 } ?: true
    val shortErr = shortBreakText.toIntOrNull()?.let { it !in 1..60 } ?: true
    val longErr = longBreakText.toIntOrNull()?.let { it !in 1..60 } ?: true
    val pomErr = pomodorosText.toIntOrNull()?.let { it !in 1..20 } ?: true
    val hasError = workErr || shortErr || longErr || pomErr

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 32.dp),
        ) {
            Text("Configurações", style = androidx.compose.material3.MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(16.dp))

            MinutesField(
                label = "Duração do Foco (minutos)",
                value = workText,
                isError = workErr,
                onValueChange = { workText = it },
            )
            Spacer(Modifier.height(12.dp))

            MinutesField(
                label = "Pausa Curta (minutos)",
                value = shortBreakText,
                isError = shortErr,
                onValueChange = { shortBreakText = it },
            )
            Spacer(Modifier.height(12.dp))

            MinutesField(
                label = "Pausa Longa (minutos)",
                value = longBreakText,
                isError = longErr,
                onValueChange = { longBreakText = it },
            )
            Spacer(Modifier.height(12.dp))

            MinutesField(
                label = "Quantidade de Pomodoros",
                value = pomodorosText,
                isError = pomErr,
                onValueChange = { pomodorosText = it },
                supportText = "1–20",
            )
            Spacer(Modifier.height(24.dp))

            Button(
                onClick = {
                    if (!hasError) {
                        onSave(
                            PomodoroSettings(
                                workMinutes = workText.toInt(),
                                shortBreakMinutes = shortBreakText.toInt(),
                                longBreakMinutes = longBreakText.toInt(),
                                pomodorosBeforeLongBreak = pomodorosText.toInt(),
                            ),
                        )
                    }
                },
                enabled = !hasError,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Salvar")
            }
        }
    }
}

@Composable
private fun MinutesField(
    label: String,
    value: String,
    isError: Boolean,
    onValueChange: (String) -> Unit,
    supportText: String = "1–120",
) {
    OutlinedTextField(
        value = value,
        onValueChange = { if (it.length <= 3) onValueChange(it) },
        label = { Text(label) },
        isError = isError,
        supportingText = if (isError) { { Text("Valor inválido ($supportText)") } } else null,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
    )
}
