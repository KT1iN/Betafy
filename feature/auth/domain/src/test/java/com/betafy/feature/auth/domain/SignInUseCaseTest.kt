package com.betafy.feature.auth.domain

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SignInUseCaseTest {
    @Test fun stalledLoginTimesOutAndNextAttemptCanSucceed() = runTest {
        var attempts = 0
        val repository = FakeAuthRepository { _, _ ->
            if (++attempts == 1) awaitCancellation()
            Result.success("uid")
        }
        val login = SignInUseCase(repository, timeoutMillis = 1_000)
        val timeout = login("@reader", "password")
        assertTrue(timeout.isFailure)
        assertTrue(timeout.exceptionOrNull()?.message.orEmpty().contains("VPN"))
        assertEquals("uid", login("@reader", "password").getOrThrow())
        assertEquals(2, attempts)
    }

    @Test fun blankCredentialsDoNotReachFirebaseAndUsernameIsTrimmed() = runTest {
        var identifier = ""
        val login = SignInUseCase(FakeAuthRepository { input, _ ->
            identifier = input
            Result.success("uid")
        })
        assertTrue(login("", "password").isFailure)
        assertEquals("", identifier)
        assertEquals("uid", login("  @reader  ", "password").getOrThrow())
        assertEquals("@reader", identifier)
    }

    @Test fun externalCancellationIsNotReportedAsAnAuthenticationFailure() = runTest {
        val login = SignInUseCase(FakeAuthRepository { _, _ -> throw CancellationException("closed") })
        val attempt = async { login("@reader", "password") }
        try {
            attempt.await()
            throw AssertionError("Cancellation must propagate")
        } catch (_: CancellationException) {
            assertTrue(attempt.isCancelled)
        }
    }

    private class FakeAuthRepository(
        val login: suspend (String, String) -> Result<String>
    ) : AuthRepository {
        override val currentUserId: String? = null
        override suspend fun signIn(identifier: String, password: String) = login(identifier, password)
        override suspend fun signUp(email: String, password: String, username: String): Result<String> = unexpected()
        override suspend fun requestPasswordReset(email: String): Result<Unit> = unexpected()
        override suspend fun accountDetails(refresh: Boolean): Result<AccountDetails> = unexpected()
        override suspend fun changeUsername(username: String): Result<Unit> = unexpected()
        override suspend fun requestEmailChange(email: String, currentPassword: String): Result<Unit> = unexpected()
        override suspend fun changePassword(currentPassword: String, newPassword: String): Result<Unit> = unexpected()
        override suspend fun currentUsername(): String? = unexpected()
        override fun signOut(): Unit = unexpected()
        private fun <T> unexpected(): T = error("Unexpected repository call")
    }
}
