package com.betafy.feature.search.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import com.betafy.betafyapp.core.uikit.components.CopyrightHelpButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.betafy.betafyapp.core.uikit.components.GenreOption
import com.betafy.betafyapp.core.uikit.components.GenrePickerSheet
import com.betafy.betafyapp.core.uikit.components.InfoRow
import com.betafy.betafyapp.core.uikit.components.LetterAvatar
import com.betafy.betafyapp.core.uikit.components.ProfileHero
import com.betafy.betafyapp.core.uikit.components.ProfileSection
import com.betafy.betafyapp.core.uikit.components.TagChip
import com.betafy.betafyapp.core.uikit.components.TagRow
import com.betafy.betafyapp.core.uikit.theme.BetafySizes
import com.betafy.betafyapp.core.uikit.theme.BetafySpacing
import com.betafy.betafyapp.core.uikit.theme.brandColors
import com.betafy.betafyapp.core.uikit.theme.extendedColors
import com.betafy.feature.search.domain.PublicProfile
import com.betafy.feature.search.domain.SearchCatalog
import com.betafy.feature.search.domain.SearchFilters
import com.betafy.feature.search.domain.SearchRole
import com.betafy.feature.search.domain.filterProfiles
import com.betafy.feature.search.domain.filterBooks
import java.text.NumberFormat
import java.util.Locale
import kotlinx.coroutines.launch

internal val cooperationLabels = listOf("бартер", "бесплатно", "платно")
internal fun Set<String>.toggle(value: String): Set<String> = if (value in this) this - value else this + value

internal fun filterLabels(filters: SearchFilters, catalog: SearchCatalog?): List<Pair<String, SearchFilters>> = buildList {
    filters.genres.forEach { add((catalog?.genres?.get(it) ?: it) to filters.copy(genres = filters.genres - it)) }
    filters.competencies.forEach {
        add((catalog?.competencies?.get(it) ?: it) to filters.copy(competencies = filters.competencies - it))
    }
    filters.cooperation.forEach { add(it to filters.copy(cooperation = filters.cooperation - it)) }
    filters.experience.forEach { add(it to filters.copy(experience = filters.experience - it)) }
    filters.copyrightTypes.forEach { add(it to filters.copy(copyrightTypes = filters.copyrightTypes - it)) }
    filters.language?.let { add(it to filters.copy(language = null)) }
    if (filters.availableOnly) add("Свободны" to filters.copy(availableOnly = false))
    if (filters.minWords > 0) add("От ${number(filters.minWords)} слов" to filters.copy(minWords = 0))
}

// ───────────────────────── Общие мелкие компоненты ─────────────────────────

/** Пилюля-чип в стиле дизайн-системы. По умолчанию выбранный = forest. */
@Composable
internal fun PillChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    selectedContainer: Color = MaterialTheme.colorScheme.primary,
    selectedContent: Color = MaterialTheme.colorScheme.onPrimary
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = CircleShape,
        color = if (selected) selectedContainer else colors.surfaceContainerLow,
        contentColor = if (selected) selectedContent else colors.onSurface,
        border = if (selected) null else BorderStroke(BetafySizes.borderThin, colors.outlineVariant)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
        )
    }
}

/** Заглушка с «глазастым» кружком — как герой на пустом профиле. */
@Composable
internal fun EmptyState(
    title: String,
    subtitle: String?,
    tone: Color,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: () -> Unit = {}
) {
    val colors = MaterialTheme.colorScheme
    val night = MaterialTheme.brandColors.night
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = BetafySpacing.lg, horizontal = BetafySpacing.md),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(BetafySpacing.xs)
    ) {
        Box(Modifier.size(88.dp).background(tone, CircleShape)) {
            Row(
                modifier = Modifier.align(Alignment.TopCenter).padding(top = 30.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                repeat(2) {
                    Box(
                        modifier = Modifier.size(16.dp).background(Color.White, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(Modifier.size(7.dp).background(night, CircleShape))
                    }
                }
            }
        }
        Spacer(Modifier.height(BetafySpacing.xs))
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall.copy(fontSize = 18.sp, lineHeight = 26.sp),
            color = colors.onSurface,
            textAlign = TextAlign.Center
        )
        if (!subtitle.isNullOrBlank()) {
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyLarge,
                color = colors.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
        if (actionLabel != null) {
            Spacer(Modifier.height(BetafySpacing.xs))
            Button(onClick = onAction, shape = CircleShape) { Text(actionLabel) }
        }
    }
}

@Composable
internal fun SearchAvatar(card: PublicProfile, size: Int, byRole: Boolean = true) {
    val brand = MaterialTheme.brandColors
    val color = if (byRole) {
        if (card.role == SearchRole.READER) brand.lavender else brand.butter
    } else {
        val palette = listOf(brand.lavender, brand.mint, brand.blush, brand.butter)
        palette[card.uid.sumOf { it.code } % palette.size]
    }
    LetterAvatar(
        letter = card.name.firstOrNull()?.uppercase() ?: "?",
        color = color,
        size = size.dp,
        style = MaterialTheme.typography.titleLarge
    )
}

// ───────────────────────── Карточки в списке ─────────────────────────

@Composable
internal fun SearchCompactCard(card: PublicProfile, own: Boolean, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = colors.surfaceContainerLow,
        border = BorderStroke(BetafySizes.borderThin, colors.outlineVariant)
    ) {
        Row(
            modifier = Modifier.padding(BetafySpacing.sm),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(BetafySpacing.sm)
        ) {
            SearchAvatar(card, 44, byRole = false)
            Column(Modifier.weight(1f)) {
                Text(
                    text = card.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (card.username.isNotBlank()) {
                    Text(
                        text = "@${card.username}",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant
                    )
                }
            }
            if (own) TagChip("Это вы", colors.primaryContainer, colors.onPrimaryContainer)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun SearchCard(card: PublicProfile, own: Boolean, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val extended = MaterialTheme.extendedColors
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = colors.surfaceContainerLow,
        border = BorderStroke(BetafySizes.borderThin, colors.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(BetafySpacing.md),
            verticalArrangement = Arrangement.spacedBy(BetafySpacing.sm)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(BetafySpacing.sm),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SearchAvatar(card, 48)
                Column(Modifier.weight(1f)) {
                    Text(
                        text = card.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (card.username.isNotBlank()) {
                        Text(
                            text = "@${card.username}",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurfaceVariant
                        )
                    }
                }
                when {
                    own -> TagChip("Это вы", colors.primaryContainer, colors.onPrimaryContainer)
                    card.available -> TagChip(
                        "Принимает работы",
                        extended.success.colorContainer,
                        extended.success.onColorContainer
                    )
                }
            }
            val metadata = listOf(card.experience, card.language).filter(String::isNotBlank).joinToString(" · ")
            if (metadata.isNotBlank()) {
                Text(
                    text = metadata,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant
                )
            }
            if (card.role == SearchRole.READER) {
                val genres = card.genres.values.take(3) +
                        listOfNotNull((card.genres.size - 3).takeIf { it > 0 }?.let { "+$it" })
                GenreTags(genres)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = when {
                            card.maxWords == 0 -> "Объём не указан"
                            card.maxWords < 1000 -> "до ${card.maxWords} слов"
                            else -> "до ${card.maxWords / 1000} тыс. слов"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant
                    )
                    CooperationTag(card)
                }
            } else if (card.bio.isNotBlank()) {
                Text(
                    text = card.bio,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun CooperationTag(card: PublicProfile) {
    val label = cooperation(card)
    if (label.isBlank()) return
    val colors = MaterialTheme.colorScheme
    val extended = MaterialTheme.extendedColors
    val (container, content) = when (card.cooperation.lowercase()) {
        "бартер" -> extended.info.colorContainer to extended.info.onColorContainer
        "бесплатно" -> extended.success.colorContainer to extended.success.onColorContainer
        "платно" -> colors.tertiaryContainer to colors.onTertiaryContainer
        else -> colors.surfaceContainerHighest to colors.onSurfaceVariant
    }
    TagChip(label, container, content)
}

@Composable
private fun GenreTags(tags: Collection<String>) {
    if (tags.isEmpty()) return
    val blush = MaterialTheme.extendedColors.blush
    TagRow(tags.toList(), blush.colorContainer, blush.onColorContainer)
}

// ───────────────────────── Фильтры ─────────────────────────

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
internal fun SearchFiltersSheet(model: SearchViewModel, catalog: SearchCatalog?, onClose: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val extended = MaterialTheme.extendedColors
    var draft by remember { mutableStateOf(model.filters) }
    var chooseGenres by remember { mutableStateOf(false) }
    val booksMode = model.mode == SearchMode.BOOKS
    val count = if (booksMode) filterBooks(catalog?.books.orEmpty(), model.query, draft).size
        else filterProfiles(catalog?.profiles.orEmpty(), model.role, model.query, draft, model.sort).size
    val languages = listOf("Русский", "English") + if (booksMode) catalog?.books.orEmpty().map { it.language }
        else catalog?.profiles.orEmpty().map { it.language }
    val experience = listOf("Нет опыта", "До 1 года", "1–3 года", "Больше 3 лет") +
            catalog?.profiles.orEmpty().map { it.experience }

    ModalBottomSheet(
        onDismissRequest = onClose,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = colors.surface,
        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(.9f)
                .padding(horizontal = BetafySpacing.screenHorizontal)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Фильтры",
                    style = MaterialTheme.typography.headlineSmall.copy(fontSize = 18.sp, lineHeight = 26.sp),
                    color = colors.onSurface,
                    modifier = Modifier.weight(1f)
                )
                TextButton(onClick = { draft = SearchFilters() }) { Text("Сбросить") }
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(vertical = BetafySpacing.xs),
                verticalArrangement = Arrangement.spacedBy(BetafySpacing.lg)
            ) {
                if (booksMode || model.role == SearchRole.READER) {
                    FilterGroup(
                        title = "Авторское право",
                        options = listOf("Ориджинал", "Фанфик").associateWith { it },
                        selected = draft.copyrightTypes
                    ) { draft = draft.copy(copyrightTypes = draft.copyrightTypes.toggle(it)) }
                }
                if (!booksMode && model.role == SearchRole.READER) {
                    FilterSection("Жанры") {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(BetafySpacing.xs),
                            verticalArrangement = Arrangement.spacedBy(BetafySpacing.xs)
                        ) {
                            draft.genres.forEach { id ->
                                PillChip(
                                    label = "${catalog?.genres?.get(id) ?: id}  ×",
                                    selected = true,
                                    onClick = { draft = draft.copy(genres = draft.genres.toggle(id)) },
                                    selectedContainer = extended.blush.colorContainer,
                                    selectedContent = extended.blush.onColorContainer
                                )
                            }
                            PillChip(
                                label = if (draft.genres.isEmpty()) "Выбрать жанры" else "Добавить",
                                selected = false,
                                onClick = { chooseGenres = true }
                            )
                        }
                    }
                    FilterGroup(
                        title = "Формат",
                        options = cooperationLabels.associateWith { it.replaceFirstChar(Char::uppercaseChar) },
                        selected = draft.cooperation
                    ) { draft = draft.copy(cooperation = draft.cooperation.toggle(it)) }

                    FilterSection("Объём") {
                        Text(
                            text = if (draft.minWords == 0) "Объём не ограничен" else "Читает от ${number(draft.minWords)} слов",
                            style = MaterialTheme.typography.bodyLarge,
                            color = colors.onSurface
                        )
                        Slider(
                            value = draft.minWords.toFloat(),
                            onValueChange = { draft = draft.copy(minWords = it.toInt()) },
                            valueRange = 0f..300000f,
                            steps = 29,
                            colors = SliderDefaults.colors(
                                thumbColor = colors.primary,
                                activeTrackColor = colors.primary,
                                inactiveTrackColor = colors.surfaceContainerHighest
                            )
                        )
                    }
                    FilterGroup(
                        title = "Компетенции",
                        options = catalog?.competencies.orEmpty(),
                        selected = draft.competencies
                    ) { draft = draft.copy(competencies = draft.competencies.toggle(it)) }

                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = colors.surfaceContainerLow,
                        border = BorderStroke(BetafySizes.borderThin, colors.outlineVariant)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = BetafySpacing.md, vertical = BetafySpacing.xs),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Только принимают работы",
                                style = MaterialTheme.typography.bodyLarge,
                                color = colors.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                            Switch(
                                checked = draft.availableOnly,
                                onCheckedChange = { draft = draft.copy(availableOnly = it) }
                            )
                        }
                    }
                }
                FilterGroup(
                    title = "Язык",
                    options = (listOf("Любой") + languages).filter(String::isNotBlank).associateWith { it },
                    selected = setOf(draft.language ?: "Любой")
                ) { draft = draft.copy(language = it.takeUnless { value -> value == "Любой" }) }

                if (!booksMode) FilterGroup(
                    title = "Опыт",
                    options = experience.filter(String::isNotBlank).associateWith { it },
                    selected = draft.experience
                ) { draft = draft.copy(experience = draft.experience.toggle(it)) }
            }
            Button(
                onClick = { model.setFilters(draft); onClose() },
                shape = CircleShape,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(BetafySizes.buttonHeight)
            ) {
                Text("Показать $count", style = MaterialTheme.typography.titleMedium)
            }
            Spacer(Modifier.height(BetafySpacing.sm))
        }
    }
    if (chooseGenres) {
        GenrePickerSheet(
            genres = catalog?.genres.orEmpty().map { GenreOption(it.key, it.value) },
            selectedIds = draft.genres,
            onToggle = { draft = draft.copy(genres = draft.genres.toggle(it)) },
            onDismiss = { chooseGenres = false }
        )
    }
}

@Composable
private fun FilterSection(
    title: String,
    titleTrailing: @Composable () -> Unit = {},
    content: @Composable ColumnScope.() -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(BetafySpacing.xs)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = title.uppercase(),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 4.dp)
            )
            titleTrailing()
        }
        content()
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FilterGroup(title: String, options: Map<String, String>, selected: Set<String>, toggle: (String) -> Unit) {
    if (options.isEmpty()) return
    val colors = MaterialTheme.colorScheme
    FilterSection(
        title,
        titleTrailing = { if (title == "Авторское право") CopyrightHelpButton() }
    ) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(BetafySpacing.xs),
            verticalArrangement = Arrangement.spacedBy(BetafySpacing.xs)
        ) {
            options.forEach { (id, label) ->
                PillChip(
                    label = label,
                    selected = id in selected,
                    onClick = { toggle(id) },
                    selectedContainer = colors.secondaryContainer,
                    selectedContent = colors.onSecondaryContainer
                )
            }
        }
    }
}

// ───────────────────────── Публичный профиль ─────────────────────────

@Composable
fun PublicProfileScreen(
    model: SearchViewModel,
    role: SearchRole,
    uid: String,
    ownUid: String,
    back: () -> Unit,
    openProfileTab: () -> Unit,
    onSendRequest: suspend (String) -> Result<Unit>
) {
    var result by remember(role, uid) { mutableStateOf<Result<PublicProfile?>?>(null) }
    var attempt by remember { mutableIntStateOf(0) }
    LaunchedEffect(role, uid, attempt) { result = model.loadProfile(role, uid) }
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val card = result?.getOrNull()
    var requestOpen by rememberSaveable(uid) { mutableStateOf(false) }
    val isReader = role == SearchRole.READER
    val colors = MaterialTheme.colorScheme
    val brand = MaterialTheme.brandColors
    val extended = MaterialTheme.extendedColors

    Scaffold(
        snackbarHost = { SnackbarHost(snackbar) },
        bottomBar = {
            if (card != null) Surface(color = colors.surface) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = BetafySpacing.screenHorizontal, vertical = BetafySpacing.sm),
                    horizontalArrangement = Arrangement.spacedBy(BetafySpacing.xs)
                ) {
                    if (uid == ownUid) {
                        Button(
                            onClick = openProfileTab,
                            shape = CircleShape,
                            modifier = Modifier.weight(1f).height(BetafySizes.buttonHeight)
                        ) { Text("Редактировать", style = MaterialTheme.typography.titleMedium) }
                    } else {
                        Button(
                            onClick = { requestOpen = true },
                            shape = CircleShape,
                            modifier = Modifier.weight(1f).heightIn(min = BetafySizes.buttonHeight)
                        ) { Text("Отправить запрос на переписку", style = MaterialTheme.typography.titleMedium) }
                    }
                }
            }
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            PublicProfileTopBar(isReader = isReader, onBack = back)
            when {
                result == null -> Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }

                card != null -> Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = BetafySpacing.screenHorizontal, vertical = BetafySpacing.xs),
                    verticalArrangement = Arrangement.spacedBy(BetafySpacing.md)
                ) {
                    ProfileHero(
                        initial = card.name.firstOrNull()?.uppercase() ?: "?",
                        name = card.name,
                        subtitle = listOf(if (isReader) "Бета-ридер" else "Писатель", card.experience, card.language)
                            .filter(String::isNotBlank).joinToString(" · "),
                        container = if (isReader) colors.secondaryContainer else colors.tertiaryContainer,
                        onContainer = if (isReader) colors.onSecondaryContainer else colors.onTertiaryContainer,
                        avatar = if (isReader) brand.lavender else brand.butter,
                        badge = "Принимает работы".takeIf { card.available }
                    )
                    ProfileSection(if (isReader) "О себе" else "Об авторе") {
                        if (card.bio.isBlank()) {
                            EmptyHint("Пока ничего не рассказали")
                        } else {
                            Text(
                                text = card.bio,
                                style = MaterialTheme.typography.bodyLarge,
                                color = colors.onSurface
                            )
                        }
                    }
                    if (isReader) {
                        ProfileSection("Условия") {
                            InfoRow(
                                "Максимальный объём",
                                if (card.maxWords > 0) "до ${number(card.maxWords)} слов" else "Не указан"
                            )
                            InfoRow("Формат", card.cooperation.ifBlank { "Не указан" })
                            if (card.cooperation.equals("платно", true) && card.price > 0) {
                                InfoRow("Цена", "${number(card.price)} ₽")
                            }
                        }
                        ProfileSection("Авторское право", titleTrailing = { CopyrightHelpButton() }) {
                            if (card.copyrightTypes.isEmpty()) EmptyHint("Не указано")
                            else TagRow(card.copyrightTypes, colors.secondaryContainer, colors.onSecondaryContainer)
                        }
                        ProfileSection("Жанры") {
                            if (card.genres.isEmpty()) EmptyHint("Жанры не выбраны")
                            else TagRow(
                                card.genres.values.toList(),
                                extended.blush.colorContainer,
                                extended.blush.onColorContainer
                            )
                        }
                        ProfileSection("Компетенции") {
                            if (card.competencies.isEmpty()) EmptyHint("Компетенции не выбраны")
                            else TagRow(
                                card.competencies.values.toList(),
                                colors.secondaryContainer,
                                colors.onSecondaryContainer
                            )
                        }
                    }
                    Spacer(Modifier.height(BetafySpacing.md))
                }

                else -> Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    val failed = result?.isFailure == true
                    EmptyState(
                        title = if (failed) "Не удалось загрузить" else "Профиль не найден",
                        subtitle = result?.exceptionOrNull()?.message,
                        tone = if (failed) brand.tangerine else brand.butter,
                        actionLabel = if (failed) "Повторить" else "Назад",
                        onAction = if (failed) ({ attempt++; result = null }) else back
                    )
                }
            }
        }
    }
    if (requestOpen && card != null && uid != ownUid) {
        ConversationRequestDialog(
            recipient = card.name,
            onDismiss = { requestOpen = false },
            onSend = onSendRequest,
            onSent = {
                requestOpen = false
                scope.launch { snackbar.showSnackbar("Запрос на переписку отправлен") }
            }
        )
    }
}

@Composable
private fun PublicProfileTopBar(isReader: Boolean, onBack: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val container = if (isReader) colors.secondaryContainer else colors.tertiaryContainer
    val content = if (isReader) colors.onSecondaryContainer else colors.onTertiaryContainer
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = BetafySpacing.screenHorizontal, vertical = BetafySpacing.xs),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        IconButton(
            onClick = onBack,
            modifier = Modifier
                .size(BetafySizes.minTouchTarget)
                .background(colors.surfaceContainer, CircleShape)
        ) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад", tint = colors.onSurface)
        }
        Surface(shape = CircleShape, color = container, contentColor = content) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(Modifier.size(8.dp).background(content, CircleShape))
                Text(
                    text = if (isReader) "Профиль ридера" else "Профиль автора",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

@Composable
private fun EmptyHint(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

// ───────────────────────── Форматирование ─────────────────────────

internal fun number(value: Number): String =
    NumberFormat.getNumberInstance(Locale.forLanguageTag("ru-RU")).format(value)

internal fun wordsLabel(count: Number?): String =
    if (count == null || count.toLong() <= 0) "" else "${number(count)} слов"

private fun cooperation(card: PublicProfile): String =
    if (card.cooperation.equals("платно", true) && card.price > 0) "${card.cooperation} · ${number(card.price)} ₽"
    else card.cooperation
