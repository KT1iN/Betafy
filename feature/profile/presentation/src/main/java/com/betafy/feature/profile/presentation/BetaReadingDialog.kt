package com.betafy.feature.profile.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableIntStateOf
import com.betafy.feature.profile.domain.model.FeedbackType
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.betafy.feature.profile.domain.model.ProfileChoices
import com.betafy.feature.profile.domain.model.WorkInfo
import kotlinx.coroutines.launch

@Composable
internal fun BetaReadingDialog(
    work: WorkInfo,
    onDismiss: () -> Unit,
    loadFeedbackTypes: suspend () -> Result<List<FeedbackType>>,
    onSubmit: suspend (String, String, Set<String>) -> Result<String>,
    onOpened: () -> Unit
) {
    var description by remember(work.id) { mutableStateOf("") }
    var cooperation by remember(work.id) { mutableStateOf("") }
    var feedbackIds by remember(work.id) { mutableStateOf(emptySet<String>()) }
    var feedbackTypes by remember(work.id) { mutableStateOf(emptyList<FeedbackType>()) }
    var feedbackError by remember(work.id) { mutableStateOf<String?>(null) }
    var feedbackAttempt by remember(work.id) { mutableIntStateOf(0) }
    LaunchedEffect(work.id, feedbackAttempt) {
        feedbackError = null
        loadFeedbackTypes().onSuccess { feedbackTypes = it }
            .onFailure { feedbackError = it.message ?: "Не удалось загрузить виды обратной связи" }
    }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    AlertDialog(
        onDismissRequest = { if (!busy) onDismiss() },
        title = { Text("Открыть бета-чтение") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(work.title, style = MaterialTheme.typography.titleMedium)
                Text("Книга появится в подборе подходящих ридеров. Текст книги загружать не нужно.")
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it.take(1000); error = null },
                    label = { Text("Что нужно проверить — необязательно") },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !busy,
                    minLines = 2,
                    maxLines = 4
                )
                Text("Формат сотрудничества")
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ProfileChoices.cooperationTypes.forEach { option ->
                        FilterChip(
                            selected = cooperation == option,
                            onClick = { cooperation = option; error = null },
                            enabled = !busy,
                            label = { Text(option.replaceFirstChar { it.uppercase() }) }
                        )
                    }
                }
                Text("Нужная обратная связь — необязательно")
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    feedbackTypes.forEach { type ->
                        FilterChip(
                            selected = type.id in feedbackIds,
                            onClick = {
                                feedbackIds = if (type.id in feedbackIds) feedbackIds - type.id else feedbackIds + type.id
                            },
                            enabled = !busy,
                            label = { Text(type.name) }
                        )
                    }
                }
                feedbackError?.let { message ->
                    Text(message, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    TextButton(onClick = { feedbackAttempt++ }, enabled = !busy) { Text("Повторить загрузку") }
                }
                Text("Срок приёма откликов не ограничен.", style = MaterialTheme.typography.bodySmall)
                error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            }
        },
        confirmButton = {
            Button(
                enabled = cooperation.isNotBlank() && !busy,
                onClick = {
                    busy = true
                    error = null
                    scope.launch {
                        try {
                            onSubmit(description, cooperation, feedbackIds)
                                .onSuccess { onOpened() }
                                .onFailure { error = it.message ?: "Не удалось открыть запрос" }
                        } finally {
                            busy = false
                        }
                    }
                }
            ) { Text(if (busy) "Открываем…" else "Открыть запрос") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !busy) { Text("Отмена") }
        }
    )
}
