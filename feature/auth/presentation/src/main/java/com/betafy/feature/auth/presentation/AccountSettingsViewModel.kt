package com.betafy.feature.auth.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.betafy.feature.auth.domain.AccountDetails
import com.betafy.feature.auth.domain.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AccountAction { Username, Email, Password }

data class AccountUiState(
    val details: AccountDetails? = null,
    val action: AccountAction? = null,
    val loading: Boolean = false,
    val notice: String? = null,
    val error: String? = null
)

@HiltViewModel
class AccountSettingsViewModel @Inject constructor(
    private val repository: AuthRepository
) : ViewModel() {
    private val _state = MutableStateFlow(AccountUiState())
    val state = _state.asStateFlow()

    fun refresh() {
        viewModelScope.launch {
            repository.accountDetails(refresh = true).onSuccess { details ->
                _state.update { it.copy(details = details) }
            }.onFailure { error ->
                if (_state.value.details == null) {
                    _state.update { it.copy(error = error.message ?: "Не удалось загрузить аккаунт") }
                }
            }
        }
    }

    fun select(action: AccountAction?) {
        if (_state.value.loading) return
        _state.update { it.copy(action = action, error = null, notice = null) }
    }

    fun save(value: String, currentPassword: String, confirmation: String, onNameChanged: () -> Unit) {
        val current = _state.value
        val action = current.action ?: return
        if (current.loading) return
        if (action == AccountAction.Password && value != confirmation) {
            _state.update { it.copy(error = "Новые пароли не совпадают") }
            return
        }
        _state.update { it.copy(loading = true, error = null) }
        viewModelScope.launch {
            val result = when (action) {
                AccountAction.Username -> repository.changeUsername(value)
                AccountAction.Email -> repository.requestEmailChange(value, currentPassword)
                AccountAction.Password -> repository.changePassword(currentPassword, value)
            }
            result.onSuccess {
                val notice = when (action) {
                    AccountAction.Username -> "Никнейм изменён"
                    AccountAction.Email -> "Письмо отправлено на новую почту. Адрес изменится после подтверждения."
                    AccountAction.Password -> "Пароль изменён"
                }
                _state.update { it.copy(action = null, loading = false, notice = notice) }
                if (action == AccountAction.Username) {
                    refresh()
                    onNameChanged()
                }
            }.onFailure { failure ->
                _state.update { it.copy(loading = false, error = failure.message ?: "Не удалось сохранить") }
            }
        }
    }

    fun reset(email: String) {
        if (_state.value.loading) return
        _state.update { it.copy(loading = true, error = null, notice = null) }
        viewModelScope.launch {
            repository.requestPasswordReset(email).onSuccess {
                _state.update {
                    it.copy(loading = false, notice = "Если аккаунт с этой почтой существует, придёт письмо для сброса пароля.")
                }
            }.onFailure { failure ->
                _state.update { it.copy(loading = false, error = failure.message ?: "Не удалось отправить письмо") }
            }
        }
    }
}
