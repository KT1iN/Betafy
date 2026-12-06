package com.betafy.feature.auth.domain

class SignInUseCase(private val repository: AuthRepository) {
    suspend operator fun invoke(identifier: String, password: String): Result<String> {
        if (identifier.isBlank() || password.isBlank()) {
            return Result.failure(IllegalArgumentException("Введите почту или ник и пароль"))
        }
        return repository.signIn(identifier.trim(), password)
    }
}
