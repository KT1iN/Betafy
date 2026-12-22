package com.betafy.betafyapp

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.text.style.TextOverflow
import kotlinx.coroutines.launch
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.betafy.betafyapp.core.uikit.components.AppBackButton

private data class AboutChapter(
    val name: String,
    val title: String,
    val description: String,
    val detail: String
)

private val aboutChapters = listOf(
    AboutChapter("Знакомство", "Истории становятся\nлучше вместе.",
        "Betafy соединяет писателей и бета-ридеров. Один создаёт историю, другой помогает увидеть её глазами читателя.",
        "Создайте профиль писателя, ридера или оба. Переключайте роли в боковом меню профиля."),
    AboutChapter("Книги и предпочтения", "У каждой книги\nесть свой читатель.",
        "Расскажите о произведении или о том, что любите читать. Жанры, язык, объём и тип истории помогут найти друг друга.",
        "Писателю: профиль → «Добавить книгу» → «Открыть бета-чтение». Ридеру: настройки профиля → предпочтения и доступность. Сам текст книги загружать не нужно."),
    AboutChapter("Мэтчинг", "Совпадения,\nкоторые имеют смысл.",
        "Не только общий процент: Betafy показывает совпадения по жанрам, объёму, обратной связи и условиям сотрудничества.",
        "Перейдите во вкладку мэтчинга. Выберите поиск ридера для вашей книги или поиск писателя. Изучите карточку и отправьте приглашение."),
    AboutChapter("Общение", "Сначала знакомство.\nПотом — диалог.",
        "Начните с запроса на переписку. Расскажите о себе и о том, какое сотрудничество ищете. Чат откроется после принятия запроса.",
        "Запрос отправляется из профиля пользователя. Ответы приходят в колокольчик, переписки находятся во вкладке чатов. Сроки, условия и передачу текста обсудите лично."),
    AboutChapter("Всё под рукой", "Ваш профиль.\nВаши настройки.",
        "Управляйте аккаунтом и профилями в одном меню. А если понадобится помощь, рядом есть пошаговые подсказки и FAQ.",
        "Профиль → боковое меню → Настройки → Безопасность: данные аккаунта. Переключатель «Подсказки» возвращает или отключает тур. FAQ отвечает на частые вопросы.")
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AboutScreen(onBack: () -> Unit, onOpenFaq: () -> Unit) {
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val chapterIndex by remember {
        derivedStateOf { (listState.firstVisibleItemIndex - 1).coerceIn(aboutChapters.indices) }
    }
    val scrollToChapter: (Int) -> Unit = { index ->
        scope.launch { listState.animateScrollToItem(index.coerceIn(aboutChapters.indices) + 1) }
    }
    val context = LocalContext.current
    val version = remember(context) {
        context.packageManager.getPackageInfo(context.packageName, 0).versionName.orEmpty()
    }
    val colors = MaterialTheme.colorScheme
    Scaffold(
        containerColor = colors.background,
        topBar = {
            Column {
                TopAppBar(
                    title = { Text("О приложении", style = MaterialTheme.typography.titleLarge) },
                    navigationIcon = { AppBackButton(onBack) },
                    actions = {
                        Text("${chapterIndex + 1} / ${aboutChapters.size}",
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.onSurfaceVariant, modifier = Modifier.padding(end = 20.dp))
                    }
                )

            }
        }
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 88.dp),
                verticalArrangement = Arrangement.spacedBy(32.dp)
            ) {
                item(key = "brand") {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text("BETAFY", style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold, color = colors.primary, modifier = Modifier.weight(1f))
                        Text("Версия $version", style = MaterialTheme.typography.labelMedium, color = colors.onSurfaceVariant)
                    }
                }
                itemsIndexed(aboutChapters, key = { _, chapter -> chapter.name }) { index, chapter ->
                    Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(shape = CircleShape, color = colors.secondaryContainer, contentColor = colors.onSecondaryContainer) {
                                Text("${index + 1} / ${aboutChapters.size}",
                                    style = MaterialTheme.typography.labelMedium,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp))
                            }
                            Text(chapter.name, style = MaterialTheme.typography.labelLarge, color = colors.onSurfaceVariant)
                        }
                        Text(chapter.title, style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
                        Text(chapter.description, style = MaterialTheme.typography.bodyLarge, color = colors.onSurfaceVariant)
                        AboutPreview(index)
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Как это работает", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                            Text(chapter.detail, style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
                        }
                        if (index < aboutChapters.lastIndex) {
                            HorizontalDivider(Modifier.padding(top = 12.dp), color = colors.outlineVariant)
                        }
                    }
                }
                item(key = "footer") {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("Остались вопросы?", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Button(onClick = onOpenFaq, modifier = Modifier.fillMaxWidth(), shape = CircleShape) {
                            Text("Открыть FAQ")
                        }
                        TextButton(onClick = { scope.launch { listState.animateScrollToItem(0) } }) {
                            Text("К началу")
                        }
                    }
                }
            }
            AnimatedVisibility(
                visible = chapterIndex > 0 && !listState.isScrollInProgress,
                modifier = Modifier.align(Alignment.TopCenter).padding(horizontal = 20.dp, vertical = 12.dp),
                enter = fadeIn() + slideInVertically { -it / 2 },
                exit = fadeOut()
            ) {
                Surface(
                    onClick = { scrollToChapter(chapterIndex - 1) },
                    color = colors.background.copy(alpha = 0.8f),
                    contentColor = colors.primary,
                    border = BorderStroke(1.dp, colors.primary),
                    shape = CircleShape
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp).heightIn(min = 48.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("Выше · ${aboutChapters[(chapterIndex - 1).coerceAtLeast(0)].name}",
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false))
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null,
                            modifier = Modifier.size(20.dp).rotate(-90f))
                    }
                }
            }
            AnimatedVisibility(
                visible = chapterIndex < aboutChapters.lastIndex && !listState.isScrollInProgress,
                modifier = Modifier.align(Alignment.BottomCenter).padding(horizontal = 20.dp, vertical = 12.dp),
                enter = fadeIn() + slideInVertically { it / 2 },
                exit = fadeOut()
            ) {
                Surface(
                    onClick = { scrollToChapter(chapterIndex + 1) },
                    color = colors.background.copy(alpha = 0.8f),
                    contentColor = colors.primary,
                    border = BorderStroke(1.dp, colors.primary),
                    shape = CircleShape
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp).heightIn(min = 48.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("Далее · ${aboutChapters[(chapterIndex + 1).coerceAtMost(aboutChapters.lastIndex)].name}",
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false))
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null,
                            modifier = Modifier.size(20.dp).rotate(90f))
                    }
                }
            }
        }
    }
}
