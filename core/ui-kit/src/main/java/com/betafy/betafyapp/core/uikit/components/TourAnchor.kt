package com.betafy.betafyapp.core.uikit.components

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot

interface TourAnchorRegistry {
    fun update(id: String, bounds: Rect)
    fun remove(id: String)
    fun activate(id: String)
}

val LocalTourAnchorRegistry = compositionLocalOf<TourAnchorRegistry?> { null }

fun Modifier.tourAnchor(id: String): Modifier = composed {
    val registry = LocalTourAnchorRegistry.current
    DisposableEffect(registry, id) {
        onDispose { registry?.remove(id) }
    }
    onGloballyPositioned { coordinates ->
        val position = coordinates.positionInRoot()
        registry?.update(id, Rect(position.x, position.y,
            position.x + coordinates.size.width, position.y + coordinates.size.height))
    }.pointerInput(registry, id) {
        if (registry != null) {
            awaitEachGesture {
                awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                if (waitForUpOrCancellation(pass = PointerEventPass.Initial) != null) registry.activate(id)
            }
        }
    }
}
