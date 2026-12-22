package com.betafy.betafyapp

import com.betafy.common.ReadingTime

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.betafy.betafyapp.core.uikit.theme.brandColors
import com.betafy.betafyapp.core.uikit.theme.extendedColors

@Composable
internal fun AboutPreview(chapter: Int) {
    val colors = MaterialTheme.colorScheme
    val brand = MaterialTheme.brandColors
    val tone = when (chapter) {
        1 -> brand.blush
        2 -> brand.mint
        3 -> brand.butter
        else -> brand.lavender
    }
    Surface(
        color = tone.copy(alpha = 0.35f),
        shape = RoundedCornerShape(28.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                modifier = Modifier.widthIn(max = 320.dp).fillMaxWidth(),
                color = colors.surface,
                border = BorderStroke(2.dp, colors.onSurface.copy(alpha = 0.75f)),
                shape = RoundedCornerShape(24.dp)
            ) {
                Column(
                    Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(Modifier.align(Alignment.CenterHorizontally).size(44.dp, 4.dp)
                        .background(colors.onSurface, CircleShape))
                    when (chapter) {
                        0 -> ProfilePreview()
                        1 -> BookPreview()
                        2 -> MatchPreview()
                        3 -> ChatPreview()
                        else -> MenuPreview()
                    }
                    Box(Modifier.align(Alignment.CenterHorizontally).size(64.dp, 3.dp)
                        .background(colors.outlineVariant, CircleShape))
                }
            }
            Text("Пример интерфейса · демонстрационные данные",
                style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.Center,
                color = colors.onSurfaceVariant)
        }
    }
}

@Composable
private fun ProfilePreview() {
    val colors = MaterialTheme.colorScheme
    Text("Мой профиль", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
    Surface(color = colors.secondaryContainer, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)) {
            PreviewAvatar("А", MaterialTheme.brandColors.butter)
            Text("Анна", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text("Писатель · Русский", style = MaterialTheme.typography.bodySmall,
                color = colors.onSecondaryContainer)
        }
    }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        PreviewBadge("Пишу истории", colors.secondaryContainer, colors.onSecondaryContainer)
    }
    Text("Или станьте бета-ридером и помогайте историям расти.",
        style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
}

@Composable
private fun BookPreview() {
    val colors = MaterialTheme.colorScheme
    Text("Мои произведения", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
        Surface(color = MaterialTheme.brandColors.lavender, shape = RoundedCornerShape(8.dp)) {
            Box(Modifier.size(52.dp, 72.dp), contentAlignment = Alignment.Center) {
                Text("И", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.brandColors.night)
            }
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("Там, где живут истории", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text("${ReadingTime.label(80_000)} · Русский", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
        }
    }
    PreviewBadge("Ориджинал", colors.secondaryContainer, colors.onSecondaryContainer)
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        PreviewBadge("Фэнтези", MaterialTheme.brandColors.blush, MaterialTheme.brandColors.night)
        PreviewBadge("Приключения", MaterialTheme.brandColors.blush, MaterialTheme.brandColors.night)
    }
    HorizontalDivider(color = colors.outlineVariant)
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Filled.Check, contentDescription = null, tint = colors.primary, modifier = Modifier.size(20.dp))
        Text("Бета-чтение открыто", style = MaterialTheme.typography.labelLarge, color = colors.primary)
    }
}

@Composable
private fun MatchPreview() {
    val brand = MaterialTheme.brandColors
    val colors = MaterialTheme.colorScheme
    Text("Ваш мэтч", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
    Column(
        Modifier.fillMaxWidth().background(colors.secondaryContainer, RoundedCornerShape(18.dp)).padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(Modifier.fillMaxWidth().height(76.dp), contentAlignment = Alignment.Center) {
            Box(Modifier.offset(x = (-48).dp)) { PreviewAvatar("М", brand.mint) }
            Box(Modifier.offset(x = 48.dp)) { PreviewAvatar("А", brand.lavender) }
            Surface(
                shape = CircleShape, border = BorderStroke(3.dp, colors.primary),
                color = colors.surface, contentColor = colors.onSurface
            ) {
                Box(Modifier.size(72.dp), contentAlignment = Alignment.Center) {
                    Text("92%", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                }
            }
        }
        Text("Анна и Мария", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Text("Для книги «Там, где живут истории»", style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
    }
    PreviewMetric("Жанры", 0.9f, colors.primary)
    PreviewMetric("Объём", 1f, colors.secondary)
    PreviewMetric("Обратная связь", 0.85f, colors.tertiary)
    PreviewMetric("Условия", 1f, MaterialTheme.extendedColors.info.color)
}

@Composable
private fun PreviewMetric(label: String, progress: Float, color: Color) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(Modifier.fillMaxWidth()) {
            Text(label, style = MaterialTheme.typography.labelMedium, modifier = Modifier.weight(1f))
            Text("${(progress * 100).toInt()}%", style = MaterialTheme.typography.labelMedium)
        }
        LinearProgressIndicator(
            progress = { progress }, modifier = Modifier.fillMaxWidth().height(4.dp),
            color = color, trackColor = color.copy(alpha = 0.12f)
        )
    }
}

@Composable
private fun ChatPreview() {
    val colors = MaterialTheme.colorScheme
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        PreviewAvatar("М", MaterialTheme.brandColors.lavender)
        Column {
            Text("Мария", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text("Чат после принятия запроса", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
        }
    }
    HorizontalDivider(color = colors.outlineVariant)
    PreviewBadge("Запрос принят", colors.primaryContainer, colors.onPrimaryContainer)
    Surface(
        color = colors.surfaceContainerHigh,
        shape = RoundedCornerShape(16.dp, 16.dp, 16.dp, 4.dp),
        modifier = Modifier.fillMaxWidth(0.9f)
    ) {
        Text("Прочитала первые главы. Хочу обсудить героиню.",
            style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(12.dp))
    }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
        Surface(
            color = colors.secondaryContainer,
            contentColor = colors.onSecondaryContainer,
            shape = RoundedCornerShape(16.dp, 16.dp, 4.dp, 16.dp),
            modifier = Modifier.fillMaxWidth(0.9f)
        ) {
            Text("Спасибо! Мне очень важен взгляд со стороны.",
                style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(12.dp))
        }
    }
}

@Composable
private fun MenuPreview() {
    val colors = MaterialTheme.colorScheme
    Text("Меню профиля", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
    listOf("Профиль ридера", "Профиль писателя", "Безопасность").forEach { title ->
        Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(title, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null,
                modifier = Modifier.size(18.dp), tint = colors.onSurfaceVariant)
        }
        HorizontalDivider(color = colors.outlineVariant)
    }
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text("Подсказки", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        Box(Modifier.size(36.dp, 22.dp).background(colors.primary, CircleShape).padding(3.dp),
            contentAlignment = Alignment.CenterEnd) {
            Box(Modifier.size(16.dp).background(colors.onPrimary, CircleShape))
        }
    }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        PreviewBadge("FAQ", colors.secondaryContainer, colors.onSecondaryContainer)
        PreviewBadge("О приложении", colors.secondaryContainer, colors.onSecondaryContainer)
    }
}

@Composable
private fun PreviewAvatar(initial: String, tone: Color) {
    Surface(shape = CircleShape, color = tone, contentColor = MaterialTheme.brandColors.night) {
        Box(Modifier.size(44.dp), contentAlignment = Alignment.Center) {
            Text(initial, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun PreviewBadge(label: String, container: Color, content: Color) {
    Surface(shape = CircleShape, color = container, contentColor = content) {
        Text(label, style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
    }
}
