package com.betafy.betafyapp.core.uikit.components

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext

data class TourSettings(val enabled: Boolean, val generation: Int)

@Composable
fun rememberTourSettings(userId: String): TourSettings {
    val context = LocalContext.current
    val prefs = remember(context) { context.getSharedPreferences("betafy_tour", Context.MODE_PRIVATE) }
    fun read() = TourSettings(
        enabled = userId.isNotBlank() && !prefs.getBoolean("skip:$userId", false),
        generation = prefs.getInt("generation:$userId", 0)
    )
    var settings by remember(prefs, userId) { mutableStateOf(read()) }
    DisposableEffect(prefs, userId) {
        val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, _ -> settings = read() }
        prefs.registerOnSharedPreferenceChangeListener(listener)
        settings = read()
        onDispose { prefs.unregisterOnSharedPreferenceChangeListener(listener) }
    }
    return settings
}

fun setToursEnabled(context: Context, userId: String, enabled: Boolean) {
    if (userId.isBlank()) return
    val prefs = context.getSharedPreferences("betafy_tour", Context.MODE_PRIVATE)
    val edit = prefs.edit().putBoolean("skip:$userId", !enabled)
    if (enabled) {
        prefs.all.keys.filter {
            it.startsWith("spotlight:v1:$userId:") || it == "profile-choice:$userId"
        }.forEach { edit.remove(it) }
        edit.putInt("generation:$userId", prefs.getInt("generation:$userId", 0) + 1)
    }
    edit.apply()
}
