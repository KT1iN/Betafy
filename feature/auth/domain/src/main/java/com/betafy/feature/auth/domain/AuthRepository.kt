package com.betafy.feature.auth.domain

interface AuthRepository {
    val currentUserId: String?
    suspend fun signUp(
        email: String,
        password: String,
        username: String
    ): Result<String>
    suspend fun signIn(identifier: String, password: String): Result<String>
    suspend fun requestPasswordReset(email: String): Result<Unit>
    suspend fun accountDetails(refresh: Boolean = false): Result<AccountDetails>
    suspend fun changeUsername(username: String): Result<Unit>
    suspend fun requestEmailChange(email: String, currentPassword: String): Result<Unit>
    suspend fun changePassword(currentPassword: String, newPassword: String): Result<Unit>
    suspend fun currentUsername(): String?
    fun signOut()
}

data class AccountDetails(val email: String, val username: String)
