package com.betafy.feature.auth.data

import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

internal object UsernameLogin {
    suspend fun requestToken(projectId: String, username: String, password: String): String =
        withContext(Dispatchers.IO) {
            val url = URL("https://europe-west1-$projectId.cloudfunctions.net/signInWithUsername")
            val connection = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 10_000
                readTimeout = 12_000
                instanceFollowRedirects = false
                doOutput = true
                setRequestProperty("Content-Type", "application/json")
            }
            try {
                val body = JSONObject().put("username", username).put("password", password)
                connection.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
                when (connection.responseCode) {
                    200 -> JSONObject(connection.inputStream.bufferedReader().use { it.readText() })
                        .optString("token").ifBlank { error(UNAVAILABLE) }
                    400, 401 -> error("Проверьте ник и пароль")
                    429 -> error("Слишком много попыток. Попробуйте позже")
                    else -> error(UNAVAILABLE)
                }
            } finally {
                connection.disconnect()
            }
        }

    private const val UNAVAILABLE = "Вход по нику сейчас недоступен. Можно войти по почте"
}
