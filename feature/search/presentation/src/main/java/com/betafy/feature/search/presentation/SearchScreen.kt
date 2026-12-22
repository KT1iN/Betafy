package com.betafy.feature.search.presentation

import com.betafy.betafyapp.core.uikit.components.ExpandableText
import com.betafy.betafyapp.core.uikit.components.ExpandableTagRow

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.betafy.betafyapp.core.uikit.components.CopyrightTags
import com.betafy.betafyapp.core.uikit.components.TagRow
import com.betafy.betafyapp.core.uikit.components.tourAnchor
import com.betafy.betafyapp.core.uikit.theme.BetafyHeaderText
import com.betafy.betafyapp.core.uikit.theme.BetafySizes
import com.betafy.betafyapp.core.uikit.theme.BetafySpacing
import com.betafy.betafyapp.core.uikit.theme.brandColors
import com.betafy.betafyapp.core.uikit.theme.extendedColors
import com.betafy.feature.search.domain.PublicProfile
import com.betafy.feature.search.domain.SearchFilters
import com.betafy.feature.search.domain.SearchRole
import com.betafy.feature.search.domain.SearchSort
import com.betafy.feature.search.domain.filterBooks
import com.betafy.feature.search.domain.filterProfiles

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(
    model: SearchViewModel,
    uid: String,
    open: (PublicProfile) -> Unit,
    openProfileTab: () -> Unit
) {
    LaunchedEffect(uid) { model.load(uid) }
    val catalog = model.catalog
    val mode = model.mode
    val isReader = mode == SearchMode.READERS
    val showPeople = mode != SearchMode.BOOKS
    val bothRoles = mode == SearchMode.ALL || mode == SearchMode.PEOPLE
    val showBooks = mode == SearchMode.ALL || mode == SearchMode.BOOKS
    val canFilter = mode == SearchMode.READERS || mode == SearchMode.AUTHORS || mode == SearchMode.BOOKS
    val filters = model.filters
    val active = if (canFilter) filterLabels(filters, catalog, booksMode = mode == SearchMode.BOOKS) else emptyList()
    val cards = remember(catalog, mode, model.role, model.appliedQuery, filters, model.sort) {
        val people = catalog?.profiles.orEmpty()
        if (bothRoles) {
            SearchRole.entries.flatMap { role ->
                filterProfiles(people, role, model.appliedQuery, SearchFilters(), SearchSort.NAME)
            }.distinctBy { it.uid }.sortedBy { it.name.lowercase() }
        } else {
            filterProfiles(people, model.role, model.appliedQuery, filters, model.sort)
        }
    }
    val books = remember(catalog, model.appliedQuery, mode, filters, model.sort) {
        filterBooks(
            catalog?.books.orEmpty(), model.appliedQuery,
            if (mode == SearchMode.BOOKS) filters else SearchFilters(),
            if (mode == SearchMode.BOOKS) model.sort else SearchSort.NAME
        )
    }
    val list = rememberLazyListState()
    LaunchedEffect(mode, model.role, model.appliedQuery, filters, model.sort) { list.scrollToItem(0) }
    var showFilters by remember { mutableStateOf(false) }
    var showSort by remember { mutableStateOf(false) }
    val openCard: (PublicProfile) -> Unit = { if (it.uid == uid) openProfileTab() else open(it) }

    val colors = MaterialTheme.colorScheme
    val brand = MaterialTheme.brandColors
    val extended = MaterialTheme.extendedColors

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = BetafySpacing.screenHorizontal),
        verticalArrangement = Arrangement.spacedBy(BetafySpacing.xs)
    ) {
       // Поле поиска + кнопка фильтров
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(BetafySpacing.xs)
        ) {
            OutlinedTextField(
                value = model.query,
                onValueChange = model::changeQuery,
                placeholder = {
                    Text("@username или название книги", maxLines = 1, overflow = TextOverflow.Ellipsis)
                },
                singleLine = true,
                shape = CircleShape,
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                trailingIcon = if (model.query.isNotEmpty()) {
                    {
                        IconButton(onClick = { model.changeQuery("") }) {
                            Icon(Icons.Filled.Close, contentDescription = "Очистить")
                        }
                    }
                } else null,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = colors.surfaceContainerLow,
                    unfocusedContainerColor = colors.surfaceContainerLow,
                    focusedBorderColor = colors.primary,
                    unfocusedBorderColor = colors.outlineVariant
                ),
                modifier = Modifier.weight(1f).tourAnchor("search.field")
            )
            if (canFilter) FilterButton(count = active.size, onClick = { showFilters = true })
        }

        // Режимы
        LazyRow(modifier = Modifier.tourAnchor("search.filters"), horizontalArrangement = Arrangement.spacedBy(BetafySpacing.xs)) {
            items(SearchMode.entries) { option ->
                PillChip(
                    label = option.label,
                    selected = mode == option,
                    onClick = { model.changeMode(option) }
                )
            }
        }

        // Быстрые фильтры ридеров и книг
        if (isReader || mode == SearchMode.BOOKS) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(BetafySpacing.xs)) {
                item {
                    PillChip(
                        label = if (mode == SearchMode.BOOKS) "Бета-чтение открыто" else "Свободны",
                        selected = filters.availableOnly,
                        onClick = { model.setFilters(filters.copy(availableOnly = !filters.availableOnly)) },
                        selectedContainer = colors.secondaryContainer,
                        selectedContent = colors.onSecondaryContainer
                    )
                }
                items(cooperationLabels) { label ->
                    PillChip(
                        label = label.replaceFirstChar(Char::uppercaseChar),
                        selected = label in filters.cooperation,
                        onClick = { model.setFilters(filters.copy(cooperation = filters.cooperation.toggle(label))) },
                        selectedContainer = colors.secondaryContainer,
                        selectedContent = colors.onSecondaryContainer
                    )
                }
            }
        }

        // Активные фильтры
        if (active.isNotEmpty()) {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(BetafySpacing.xs),
                verticalAlignment = Alignment.CenterVertically
            ) {
                items(active) { (label, updated) ->
                    PillChip(
                        label = "$label  ×",
                        selected = true,
                        onClick = { model.setFilters(updated) },
                        selectedContainer = extended.blush.colorContainer,
                        selectedContent = extended.blush.onColorContainer
                    )
                }
                item {
                    TextButton(onClick = { model.setFilters(SearchFilters()) }) { Text("Сбросить всё") }
                }
            }
        }

        PullToRefreshBox(
            isRefreshing = catalog != null && model.loading,
            onRefresh = { model.load(uid, refresh = true) },
            modifier = Modifier.weight(1f)
        ) {
            LazyColumn(
                state = list,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(top = BetafySpacing.xxs, bottom = BetafySpacing.md),
                verticalArrangement = Arrangement.spacedBy(BetafySpacing.xs)
            ) {
                if (catalog == null && model.loading) {
                    items(4) {
                        Surface(
                            modifier = Modifier.fillMaxWidth().height(140.dp),
                            shape = MaterialTheme.shapes.large,
                            color = colors.surfaceContainer
                        ) {}
                    }
                } else if (model.error != null) {
                    item {
                        EmptyState(
                            title = "Не удалось загрузить",
                            subtitle = model.error.orEmpty(),
                            tone = brand.tangerine,
                            actionLabel = "Повторить",
                            onAction = { model.load(uid, refresh = true) }
                        )
                    }
                } else if (catalog != null) {
                    // Баннер «создайте профиль»
                    if (!model.bannerDismissed && catalog.profiles.none { it.uid == uid }) {
                        item {
                            ProfileBanner(onCreate = openProfileTab, onDismiss = model::dismissBanner)
                        }
                    }

                    // Витрина для ридеров
                    if (isReader && model.query.isBlank() && active.isEmpty()) {
                        val available = cards.filter { it.available }.take(10)
                        if (available.isNotEmpty()) item {
                            Column(verticalArrangement = Arrangement.spacedBy(BetafySpacing.xs)) {
                                SectionHeader("Свободны сейчас")
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(BetafySpacing.xs)) {
                                    items(available, key = { it.uid }) { card ->
                                        AvailableCard(card) { openCard(card) }
                                    }
                                }
                            }
                        }
                        val popular = cards.flatMap { it.genres.keys }.groupingBy { it }.eachCount()
                            .entries.sortedByDescending { it.value }.take(8)
                        if (popular.isNotEmpty()) item {
                            Column(verticalArrangement = Arrangement.spacedBy(BetafySpacing.xs)) {
                                SectionHeader("Популярные жанры")
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(BetafySpacing.xs)) {
                                    items(popular) { entry ->
                                        PillChip(
                                            label = "${catalog.genres[entry.key] ?: entry.key} · ${entry.value}",
                                            selected = true,
                                            onClick = { model.setFilters(filters.copy(genres = setOf(entry.key))) },
                                            selectedContainer = extended.blush.colorContainer,
                                            selectedContent = extended.blush.onColorContainer
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Люди
                    if (showPeople) item {
                        SectionHeader(
                            title = when (mode) {
                                SearchMode.ALL, SearchMode.PEOPLE -> "Люди"
                                SearchMode.READERS -> "Все ридеры"
                                else -> "Все авторы"
                            },
                            count = cards.size,
                            trailing = if (!bothRoles) {
                                {
                                    Box {
                                        PillChip(
                                            label = "${sortLabel(model.sort)} ▾",
                                            selected = false,
                                            onClick = { showSort = true }
                                        )
                                        DropdownMenu(
                                            expanded = showSort,
                                            onDismissRequest = { showSort = false }
                                        ) {
                                            (if (isReader) SearchSort.entries else listOf(SearchSort.NAME)).forEach { sort ->
                                                DropdownMenuItem(
                                                    text = { Text(sortLabel(sort)) },
                                                    onClick = {
                                                        model.setSort(sort)
                                                        showSort = false
                                                    }
                                                )
                                            }
                                        }
                                    }
                                }
                            } else null
                        )
                    }
                    if (showPeople && cards.isEmpty()) item {
                        if (!bothRoles && catalog.profiles.none { it.role == model.role }) {
                            EmptyState(
                                title = if (isReader) "Пока нет ридеров" else "Пока нет авторов",
                                subtitle = "Загляните позже — профили появятся здесь",
                                tone = brand.lavender
                            )
                        } else {
                            EmptyState(
                                title = "Никого не нашли",
                                subtitle = "Ослабьте фильтры или измените запрос",
                                tone = brand.butter,
                                actionLabel = if (bothRoles) "Очистить поиск" else "Сбросить фильтры",
                                onAction = {
                                    if (bothRoles) model.changeQuery("") else model.setFilters(SearchFilters())
                                }
                            )
                        }
                    }
                    if (showPeople) items(cards.take(model.visibleCount), key = { "${it.role}:${it.uid}" }) { card ->
                        if (bothRoles) {
                            SearchCompactCard(card, card.uid == uid) { openCard(card) }
                        } else {
                            SearchCard(card, card.uid == uid) { openCard(card) }
                        }
                    }
                    if (showPeople && cards.size > model.visibleCount) item {
                        ShowMoreButton("Показать ещё", model::showMore)
                    }

                    // Книги
                    if (showBooks) {
                        item {
                            SectionHeader("Книги", count = books.size,
                                trailing = if (mode == SearchMode.BOOKS) ({ BookSortControl(model) }) else null)
                        }
                        if (books.isEmpty()) item {
                            EmptyState(
                                title = "Книги не найдены",
                                subtitle = "Ослабьте фильтры или измените название",
                                tone = brand.mint,
                                actionLabel = if (active.isNotEmpty()) "Сбросить фильтры" else null,
                                onAction = { model.setFilters(SearchFilters()) }
                            )
                        }
                        items(books.take(model.visibleBooks), key = { "book:${it.id}" }) { book ->
                            BookCard(
                                title = book.title,
                                author = book.author,
                                language = book.language,
                                wordCount = book.wordCount,
                                genres = book.genres,
                                description = book.description,
                                copyrightTypes = book.copyrightTypes
                            )
                        }
                        if (books.size > model.visibleBooks) item {
                            ShowMoreButton("Показать ещё книги", model::showMoreBooks)
                        }
                    }
                }
            }
        }
    }
    if (showFilters) SearchFiltersSheet(model, catalog, onClose = { showFilters = false })
}

@Composable
private fun SectionHeader(
    title: String,
    count: Int? = null,
    trailing: (@Composable () -> Unit)? = null
) {
    val colors = MaterialTheme.colorScheme
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(BetafySpacing.xs)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge.copy(fontSize = 15.sp, lineHeight = 22.sp),
                color = colors.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false)
            )
            if (count != null) {
                Text(
                    text = count.toString(),
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.onSurfaceVariant
                )
            }
        }
        trailing?.invoke()
    }
}

@Composable
private fun FilterButton(count: Int, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val brand = MaterialTheme.brandColors
    Box {
        Surface(
            onClick = onClick,
            shape = MaterialTheme.shapes.medium,
            color = colors.primary,
            contentColor = colors.onPrimary,
            modifier = Modifier.size(BetafySizes.textFieldHeight)
        ) {
            Box(contentAlignment = Alignment.Center) {
                TuneIcon(tint = colors.onPrimary)
            }
        }
        if (count > 0) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 4.dp, y = (-4).dp)
                    .size(20.dp)
                    .background(brand.butter, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = count.toString(),
                    style = MaterialTheme.typography.labelSmall,
                    color = brand.night
                )
            }
        }
    }
}

@Composable
private fun TuneIcon(tint: Color, modifier: Modifier = Modifier) {
    Canvas(modifier.size(BetafySizes.icon)) {
        val stroke = 2.dp.toPx()
        val knob = 3.5.dp.toPx()
        val rows = listOf(6.dp.toPx() to 15.dp.toPx(), 12.dp.toPx() to 8.dp.toPx(), 18.dp.toPx() to 16.dp.toPx())
        rows.forEach { (y, x) ->
            drawLine(tint, Offset(3.dp.toPx(), y), Offset(21.dp.toPx(), y), stroke, StrokeCap.Round)
            drawCircle(tint, knob, Offset(x, y))
        }
    }
}

@Composable
private fun ProfileBanner(onCreate: () -> Unit, onDismiss: () -> Unit) {
    val brand = MaterialTheme.brandColors
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .background(brand.forest)
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .offset(x = 28.dp, y = 28.dp)
                .size(96.dp)
                .background(brand.lavender, CircleShape)
        )
        IconButton(
            onClick = onDismiss,
            modifier = Modifier.align(Alignment.TopEnd)
        ) {
            Icon(Icons.Filled.Close, contentDescription = "Закрыть", tint = brand.cream)
        }
        Column(
            modifier = Modifier
                .fillMaxWidth(0.72f)
                .padding(BetafySpacing.md),
            verticalArrangement = Arrangement.spacedBy(BetafySpacing.sm)
        ) {
            Text(
                text = "Создайте профиль, чтобы вас могли найти",
                style = MaterialTheme.typography.titleMedium,
                color = brand.cream
            )
            Button(
                onClick = onCreate,
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = brand.butter,
                    contentColor = brand.night
                ),
                modifier = Modifier.height(BetafySizes.buttonHeightCompact)
            ) {
                Text("Создать профиль", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
private fun AvailableCard(card: PublicProfile, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.large,
        color = colors.surfaceContainerLow,
        border = BorderStroke(BetafySizes.borderThin, colors.outlineVariant),
        modifier = Modifier.width(156.dp)
    ) {
        Column(
            modifier = Modifier.padding(BetafySpacing.sm),
            verticalArrangement = Arrangement.spacedBy(BetafySpacing.xxs)
        ) {
            SearchAvatar(card, 44)
            Spacer(Modifier.height(BetafySpacing.xxs))
            Text(
                text = card.name,
                style = MaterialTheme.typography.titleMedium,
                color = colors.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = card.genres.values.firstOrNull().orEmpty().ifBlank { "Жанры не указаны" },
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun BookCard(
    title: String,
    author: String,
    language: String,
    wordCount: Number?,
    genres: Collection<String>,
    description: String,
    copyrightTypes: List<String>
) {
    val colors = MaterialTheme.colorScheme
    val brand = MaterialTheme.brandColors
    val extended = MaterialTheme.extendedColors
    val tones = listOf(brand.butter, brand.mint, brand.blush, brand.lavender)
    val tone = tones[title.sumOf { it.code } % tones.size]
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = colors.surfaceContainerLow,
        border = BorderStroke(BetafySizes.borderThin, colors.outlineVariant)
    ) {
        Row(
            modifier = Modifier.padding(BetafySpacing.md),
            horizontalArrangement = Arrangement.spacedBy(BetafySpacing.sm)
        ) {
            Box(
                modifier = Modifier
                    .size(BetafySizes.avatarMedium)
                    .background(tone, MaterialTheme.shapes.medium),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = title.firstOrNull()?.uppercase() ?: "?",
                    style = MaterialTheme.typography.titleLarge,
                    color = brand.night
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(BetafySpacing.xs)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                val meta = listOf(author, language, readingTimeLabel(wordCount))
                    .filter(String::isNotBlank).joinToString(" · ")
                if (meta.isNotBlank()) {
                    Text(
                        text = meta,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant
                    )
                }
                CopyrightTags(copyrightTypes)
                if (genres.isNotEmpty()) {
                    ExpandableTagRow(
                        genres.toList(),
                        extended.blush.colorContainer,
                        extended.blush.onColorContainer
                    )
                }
                if (description.isNotBlank()) {
                    ExpandableText(
                        text = description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun BookSortControl(model: SearchViewModel) {
    var expanded by remember { mutableStateOf(false) }
    fun label(sort: SearchSort) = when (sort) {
        SearchSort.NAME -> "По названию А–Я"
        SearchSort.AVAILABLE_FIRST -> "Сначала с бета-чтением"
        SearchSort.WORDS_DESC -> "По времени: дольше"
    }
    Box {
        PillChip(label(model.sort) + " ▾", selected = false, onClick = { expanded = true })
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            SearchSort.entries.forEach { sort ->
                DropdownMenuItem(
                    text = { Text(label(sort)) },
                    onClick = { model.setSort(sort); expanded = false }
                )
            }
        }
    }
}

@Composable
private fun ShowMoreButton(label: String, onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick,
        shape = CircleShape,
        border = BorderStroke(BetafySizes.borderThin, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .height(BetafySizes.minTouchTarget)
    ) {
        Text(label, style = MaterialTheme.typography.labelLarge)
    }
}

private fun sortLabel(sort: SearchSort): String = when (sort) {
    SearchSort.AVAILABLE_FIRST -> "Сначала свободные"
    SearchSort.NAME -> "По имени А–Я"
    SearchSort.WORDS_DESC -> "По времени: дольше"
}