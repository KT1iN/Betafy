package com.betafy.feature.auth.domain

import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout

class SignInUseCase(
    private val repository: AuthRepository,
    private val timeoutMillis: Long = 30_000L
) {
    suspend operator fun invoke(identifier: String, password: String): Result<String> {
        if (identifier.isBlank() || password.isBlank()) {
            return Result.failure(IllegalArgumentException("Введите почту или ник и пароль"))
        }
        return try {
            withTimeout(timeoutMillis) {
                repository.signIn(identifier.trim(), password)
            }
        } catch (error: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Result.failure(IllegalStateException(
                "Сервер входа не отвечает. Проверьте интернет и VPN и попробуйте ещё раз", error
            ))
        }
    }
}
