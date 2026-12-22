package com.betafy.betafyapp.core.uikit.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.input.pointer.pointerInput

data class TourStep(val anchor: String, val title: String, val description: String)

@Composable
fun SpotlightTour(
    bounds: Rect,
    step: TourStep,
    index: Int,
    count: Int,
    onNext: () -> Unit,
    onSkip: () -> Unit
) {
    var origin by remember { mutableStateOf(Offset.Zero) }
    BoxWithConstraints(
        Modifier.fillMaxSize().onGloballyPositioned { origin = it.positionInRoot() }
    ) {
        val target = bounds.translate(-origin)
        val showBelow = target.center.y < constraints.maxHeight / 2f
        Canvas(Modifier.fillMaxSize()) {
            val rect = Rect(target.left - 4.dp.toPx(), target.top - 4.dp.toPx(),
                target.right + 4.dp.toPx(), target.bottom + 4.dp.toPx())
            val path = Path().apply { addRoundRect(RoundRect(rect, CornerRadius(14.dp.toPx()))) }
            clipPath(path, clipOp = ClipOp.Difference) {
                drawRect(Color.Black.copy(alpha = 0.68f))
            }
            drawRoundRect(
                color = Color.White, topLeft = rect.topLeft, size = rect.size,
                cornerRadius = CornerRadius(14.dp.toPx()), style = Stroke(width = 2.dp.toPx())
            )
        }
        val density = LocalDensity.current
        val widthPx = constraints.maxWidth.toFloat()
        val heightPx = constraints.maxHeight.toFloat()
        val left = target.left.coerceIn(0f, widthPx)
        val right = target.right.coerceIn(left, widthPx)
        val top = target.top.coerceIn(0f, heightPx)
        val bottom = target.bottom.coerceIn(top, heightPx)
        @Composable
        fun BlockArea(x: Float, y: Float, width: Float, height: Float) {
            if (width > 0f && height > 0f) {
                Box(Modifier.offset(with(density) { x.toDp() }, with(density) { y.toDp() })
                    .size(with(density) { width.toDp() }, with(density) { height.toDp() })
                    .pointerInput(Unit) {
                        awaitPointerEventScope {
                            while (true) awaitPointerEvent().changes.forEach { it.consume() }
                        }
                    })
            }
        }
        BlockArea(0f, 0f, widthPx, top)
        BlockArea(0f, top, left, bottom - top)
        BlockArea(right, top, widthPx - right, bottom - top)
        BlockArea(0f, bottom, widthPx, heightPx - bottom)
        Surface(
            modifier = Modifier.align(if (showBelow) Alignment.BottomCenter else Alignment.TopCenter)
                .statusBarsPadding().navigationBarsPadding().padding(horizontal = 20.dp, vertical = 24.dp)
                .fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 8.dp
        ) {
            Column(Modifier.padding(20.dp)) {
                Text("Шаг ${index + 1} из $count", style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.height(6.dp))
                Text(step.title, style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(8.dp))
                Text(step.description, style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    TextButton(onClick = onSkip) { Text("Убрать подсказки") }
                    TextButton(onClick = onNext) { Text(if (index + 1 == count) "Понятно" else "Далее") }
                }
            }
        }
    }
}
