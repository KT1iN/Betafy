package com.betafy.feature.auth.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun SecuritySettingsScreen(
    onBack: () -> Unit,
    onNameChanged: () -> Unit,
    viewModel: AccountSettingsViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LifecycleResumeEffect(viewModel) {
        viewModel.refresh()
        onPauseOrDispose {}
    }
    AccountPage("Безопасность", onBack) {
        Text(
            text = "Данные для входа",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(start = 4.dp)
        )
        SecuritySettingsCard(
            username = state.details?.username.orEmpty(),
            email = state.details?.email.orEmpty(),
            onSelect = viewModel::select
        )
        Text(
            text = "Для смены почты или пароля понадобится текущий пароль. Новый адрес нужно подтвердить по ссылке из письма.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 4.dp)
        )
        if (state.details == null && state.error != null && state.action == null) {
            TextButton(onClick = viewModel::refresh) { Text("Повторить загрузку") }
        }
        StatusMessage(state.notice, if (state.action == null) state.error else null)
    }
    state.action?.let { action ->
        AccountEditDialog(
            action = action,
            state = state,
            onClose = { viewModel.select(null) },
            onSave = { value, password, repeated ->
                viewModel.save(value, password, repeated, onNameChanged)
            }
        )
    }
}

@Composable
private fun SecuritySettingsCard(
    username: String,
    email: String,
    onSelect: (AccountAction) -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(containerColor = colorScheme.surfaceContainerLow)
    ) {
        SecuritySettingRow(
            action = AccountAction.Username,
            detail = username.takeIf(String::isNotBlank)?.let { "@" + it.removePrefix("@") } ?: "Никнейм",
            icon = Icons.Outlined.Person,
            onSelect = onSelect
        )
        HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = colorScheme.outlineVariant)
        SecuritySettingRow(
            action = AccountAction.Email,
            detail = email.ifBlank { "Электронная почта" },
            icon = Icons.Outlined.Email,
            onSelect = onSelect
        )
        HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = colorScheme.outlineVariant)
        SecuritySettingRow(
            action = AccountAction.Password,
            detail = "Пароль для входа в аккаунт",
            icon = Icons.Outlined.Lock,
            onSelect = onSelect
        )
    }
}

@Composable
private fun SecuritySettingRow(
    action: AccountAction,
    detail: String,
    icon: ImageVector,
    onSelect: (AccountAction) -> Unit
) {
    ListItem(
        headlineContent = { Text(action.title) },
        supportingContent = { Text(detail) },
        leadingContent = { Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
        trailingContent = { Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null) },
        colors = ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        modifier = Modifier.clickable { onSelect(action) }
    )
}

@Composable
fun PasswordResetScreen(onBack: () -> Unit, viewModel: AccountSettingsViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var email by rememberSaveable { mutableStateOf("") }
    AccountPage("Сброс пароля", onBack) {
        Text("Укажи почту, привязанную к аккаунту. Firebase отправит ссылку для установки нового пароля.")
        AccountField(email, { email = it }, "Электронная почта", KeyboardType.Email)
        Button(
            onClick = { viewModel.reset(email) },
            enabled = email.isNotBlank() && !state.loading,
            modifier = Modifier.fillMaxWidth()
        ) { Text(if (state.loading) "Отправляем…" else "Отправить ссылку") }
        StatusMessage(state.notice, state.error)
    }
}

@Composable
private fun AccountPage(title: String, onBack: () -> Unit, content: @Composable () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
            }
            Text(title, style = MaterialTheme.typography.headlineSmall)
        }
        content()
    }
}

@Composable
private fun AccountEditDialog(
    action: AccountAction,
    state: AccountUiState,
    onClose: () -> Unit,
    onSave: (String, String, String) -> Unit
) {
    var value by remember(action) { mutableStateOf("") }
    var current by remember(action) { mutableStateOf("") }
    var confirmation by remember(action) { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onClose,
        title = { Text(action.title) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (action != AccountAction.Username) {
                    AccountField(current, { current = it }, "Текущий пароль", KeyboardType.Password)
                }
                val label = when (action) {
                    AccountAction.Username -> "Новый никнейм"
                    AccountAction.Email -> "Новая электронная почта"
                    AccountAction.Password -> "Новый пароль"
                }
                val type = when (action) {
                    AccountAction.Username -> KeyboardType.Text
                    AccountAction.Email -> KeyboardType.Email
                    AccountAction.Password -> KeyboardType.Password
                }
                AccountField(value, { value = it }, label, type)
                if (action == AccountAction.Password) {
                    AccountField(confirmation, { confirmation = it }, "Повторите новый пароль", KeyboardType.Password)
                }
                StatusMessage(null, state.error)
            }
        },
        confirmButton = {
            Button(
                enabled = value.isNotBlank() && !state.loading &&
                    (action == AccountAction.Username || current.isNotEmpty()),
                onClick = { onSave(value, current, confirmation) }
            ) { Text(if (state.loading) "Сохраняем…" else "Подтвердить") }
        },
        dismissButton = {
            TextButton(onClick = onClose, enabled = !state.loading) { Text("Отмена") }
        }
    )
}

@Composable
private fun StatusMessage(notice: String?, error: String?) {
    notice?.let { Text(it) }
    error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
}

@Composable
private fun AccountField(value: String, onChange: (String) -> Unit, label: String, type: KeyboardType) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label) },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = type),
        visualTransformation = if (type == KeyboardType.Password) PasswordVisualTransformation() else VisualTransformation.None
    )
}

private val AccountAction.title: String
    get() = when (this) {
        AccountAction.Username -> "Сменить никнейм"
        AccountAction.Email -> "Сменить почту"
        AccountAction.Password -> "Сменить пароль"
    }
