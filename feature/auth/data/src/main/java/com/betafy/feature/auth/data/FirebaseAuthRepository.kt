package com.betafy.feature.auth.data

import com.betafy.feature.auth.domain.AccountDetails
import com.betafy.feature.auth.domain.AuthRepository
import com.google.firebase.FirebaseNetworkException
import java.io.IOException
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ServerValue
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeout

class FirebaseAuthRepository(
    private val auth: FirebaseAuth,
    private val database: FirebaseDatabase
) : AuthRepository {

    override val currentUserId: String?
        get() = auth.currentUser?.uid

    override suspend fun signUp(
        email: String,
        password: String,
        username: String
    ): Result<String> = runCatching {
        val firebaseUser = try {
            auth.createUserWithEmailAndPassword(email, password).await().user
        } catch (e: FirebaseAuthUserCollisionException) {
            throw IllegalStateException("Эта почта уже зарегистрирована")
        } ?: error("User id is missing")

        val uid = firebaseUser.uid
        val nickKey = username.lowercase()
        val root = database.reference

        try {
            withTimeout(15_000) {
                val taken = root.child("usernames").child(nickKey).get().await().exists()
                if (taken) throw IllegalStateException("Этот ник уже занят")

                val user = mapOf(
                    "username" to username,
                    "avatarUrl" to "",
                    "createdAt" to ServerValue.TIMESTAMP
                )
                root.updateChildren(
                    mapOf(
                        "Users/$uid" to user,
                        "usernames/$nickKey" to uid
                    )
                ).await()
            }
        } catch (e: Exception) {
            runCatching { withTimeout(5_000) { firebaseUser.delete().await() } }
            auth.signOut()
            if (e is TimeoutCancellationException) {
                throw IllegalStateException("Нет связи с базой, проверьте интернет или включите VPN")
            }
            throw e
        }

        auth.signOut()
        uid
    }

    override suspend fun currentUsername(): String? {
        val uid = auth.currentUser?.uid ?: return null
        return try {
            withTimeout(15_000) {
                database.reference.child("Users").child(uid).child("username").get().await().value as? String
            }?.takeIf { it.isNotBlank() }
        } catch (_: TimeoutCancellationException) {
            null
        } catch (error: CancellationException) {
            throw error
        } catch (error: Exception) {
            null
        }
    }

    override suspend fun signIn(identifier: String, password: String): Result<String> = accountResult {
        val input = identifier.trim()
        val result = if (!input.startsWith("@") && input.contains('@')) {
            auth.signInWithEmailAndPassword(input, password).await()
        } else {
            val username = input.removePrefix("@")
            require(NICKNAME.matches(username)) { "Проверьте почту или ник и пароль" }
            val project = auth.app.options.projectId ?: error("Вход по нику сейчас недоступен")
            val token = UsernameLogin.requestToken(project, username.lowercase(), password)
            auth.signInWithCustomToken(token).await()
        }
        result.user?.uid ?: error("Не удалось войти")
    }

    override suspend fun requestPasswordReset(email: String): Result<Unit> = accountResult {
        require(isEmail(email)) { "Введите действующую электронную почту" }
        auth.useAppLanguage()
        try {
            auth.sendPasswordResetEmail(email.trim()).await()
        } catch (_: FirebaseAuthInvalidUserException) {
            // The same response is used for existing and unknown accounts.
        }
    }

    override suspend fun accountDetails(refresh: Boolean): Result<AccountDetails> = accountResult {
        val user = signedInUser()
        if (refresh) user.reload().await()
        AccountDetails(signedInUser().email.orEmpty(), currentUsername().orEmpty())
    }

    override suspend fun changeUsername(username: String): Result<Unit> = accountResult {
        val user = signedInUser()
        val nickname = username.trim().removePrefix("@")
        require(NICKNAME.matches(nickname)) { "Ник: 3–20 символов, буквы, цифры, _ и -" }
        val root = database.reference
        val profile = root.child("Users").child(user.uid)
        val lookup = root.child("usernames")
        withTimeout(15_000) {
            val old = (profile.child("username").get().await().value as? String).orEmpty()
            val oldKey = old.lowercase()
            val newKey = nickname.lowercase()
            val owner = lookup.child(newKey).get().await().value as? String
            check(owner == null || owner == user.uid) { "Этот ник уже занят" }
            val changes = mutableMapOf<String, Any?>("Users/${user.uid}/username" to nickname)
            if (owner == null) changes["usernames/$newKey"] = user.uid
            if (oldKey.isNotEmpty() && oldKey != newKey && lookup.child(oldKey).get().await().value == user.uid) {
                changes["usernames/$oldKey"] = null
            }
            try {
                root.updateChildren(changes).await()
            } catch (error: Exception) {
                if (error is CancellationException) throw error
                if (lookup.child(newKey).get().await().value?.let { it != user.uid } == true) {
                    error("Этот ник уже занят")
                }
                throw error
            }
        }
    }

    override suspend fun requestEmailChange(email: String, currentPassword: String): Result<Unit> = accountResult {
        val target = email.trim()
        require(isEmail(target)) { "Введите действующую электронную почту" }
        val user = signedInUser()
        require(!target.equals(user.email, ignoreCase = true)) { "Эта почта уже используется в аккаунте" }
        reauthenticate(user, currentPassword)
        auth.useAppLanguage()
        user.verifyBeforeUpdateEmail(target).await()
    }

    override suspend fun changePassword(currentPassword: String, newPassword: String): Result<Unit> = accountResult {
        require(newPassword.length >= 6) { "Новый пароль должен быть не короче 6 символов" }
        require(newPassword != currentPassword) { "Новый пароль должен отличаться от текущего" }
        val user = signedInUser()
        reauthenticate(user, currentPassword)
        user.updatePassword(newPassword).await()
    }

    private fun signedInUser(): FirebaseUser = auth.currentUser ?: error("Войдите в аккаунт")

    private suspend fun reauthenticate(user: FirebaseUser, password: String) {
        require(password.isNotEmpty()) { "Введите текущий пароль" }
        val email = user.email ?: error("У аккаунта нет электронной почты")
        user.reauthenticate(EmailAuthProvider.getCredential(email, password)).await()
    }

    private fun isEmail(text: String): Boolean =
        android.util.Patterns.EMAIL_ADDRESS.matcher(text.trim()).matches()

    private suspend inline fun <T> accountResult(block: () -> T): Result<T> = try {
        Result.success(block())
    } catch (_: TimeoutCancellationException) {
        Result.failure(IllegalStateException("Нет связи с Firebase. Попробуйте ещё раз"))
    } catch (err: CancellationException) {
        throw err
    } catch (_: FirebaseAuthUserCollisionException) {
        Result.failure(IllegalStateException("Эта почта уже используется"))
    } catch (_: FirebaseAuthWeakPasswordException) {
        Result.failure(IllegalStateException("Пароль не соответствует требованиям Firebase"))
    } catch (_: FirebaseAuthInvalidCredentialsException) {
        Result.failure(IllegalStateException("Проверьте данные для входа и пароль"))
    } catch (_: FirebaseAuthInvalidUserException) {
        Result.failure(IllegalStateException("Проверьте данные для входа и пароль"))
    } catch (err: IllegalArgumentException) {
        Result.failure(err)
    } catch (err: IllegalStateException) {
        Result.failure(err)
    } catch (err: FirebaseNetworkException) {
        Result.failure(IllegalStateException("Нет связи с Firebase. Проверьте интернет и настройки VPN", err))
    } catch (err: IOException) {
        Result.failure(IllegalStateException("Нет связи с сервером входа. Проверьте интернет и настройки VPN", err))
    } catch (_: Exception) {
        Result.failure(IllegalStateException("Не удалось выполнить операцию. Попробуйте ещё раз"))
    }

    private companion object {
        val NICKNAME = Regex("^[\\p{L}\\p{N}_-]{3,20}$")
    }

    override fun signOut() = auth.signOut()
}
