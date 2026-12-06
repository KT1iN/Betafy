package com.betafy.feature.search.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

@Composable
internal fun ConversationRequestDialog(
    recipient: String,
    onDismiss: () -> Unit,
    onSend: suspend (String) -> Result<Unit>,
    onSent: () -> Unit
) {
    var message by rememberSaveable { mutableStateOf("") }
    var sending by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    AlertDialog(
        onDismissRequest = { if (!sending) onDismiss() },
        title = { Text("Запрос на переписку") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Кому: $recipient")
                OutlinedTextField(
                    value = message,
                    onValueChange = {
                        message = it
                        error = null
                    },
                    label = { Text("Сообщение") },
                    minLines = 3,
                    maxLines = 5,
                    enabled = !sending,
                    modifier = Modifier.fillMaxWidth()
                )
                error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            }
        },
        confirmButton = {
            Button(
                enabled = message.isNotBlank() && !sending,
                onClick = {
                    sending = true
                    error = null
                    scope.launch {
                        val result = onSend(message.trim())
                        sending = false
                        result.fold(
                            onSuccess = { onSent() },
                            onFailure = { error = it.message ?: "Не удалось отправить запрос" }
                        )
                    }
                }
            ) { Text(if (sending) "Отправляем…" else "Отправить") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !sending) { Text("Отмена") }
        }
    )
}
