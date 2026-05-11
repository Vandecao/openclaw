package com.pomodoro.timer.ui

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun VideoUrlInput(
    currentUrl: String,
    onUrlSet: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var draftUrl by remember(currentUrl) { mutableStateOf(currentUrl) }
    val isYouTube = remember(draftUrl) { extractYouTubeId(draftUrl) != null }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        OutlinedTextField(
            value = draftUrl,
            onValueChange = { draftUrl = it },
            placeholder = { Text("Cole o link do YouTube…") },
            singleLine = true,
            trailingIcon = if (draftUrl.isNotBlank()) {
                {
                    IconButton(onClick = {
                        draftUrl = ""
                        onUrlSet("")
                    }) {
                        Icon(Icons.Filled.Clear, contentDescription = "Limpar")
                    }
                }
            } else null,
            supportingText = if (draftUrl.isNotBlank() && !isYouTube) {
                { Text("Link YouTube não reconhecido", color = MaterialTheme.colorScheme.error) }
            } else null,
            modifier = Modifier.weight(1f),
        )
        Spacer(Modifier.width(8.dp))
        IconButton(
            onClick = { if (isYouTube || draftUrl.isBlank()) onUrlSet(draftUrl) },
            enabled = isYouTube || draftUrl.isBlank(),
        ) {
            Icon(
                imageVector = Icons.Filled.PlayCircle,
                contentDescription = "Definir vídeo",
                tint = if (isYouTube) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
            )
        }
    }
}
