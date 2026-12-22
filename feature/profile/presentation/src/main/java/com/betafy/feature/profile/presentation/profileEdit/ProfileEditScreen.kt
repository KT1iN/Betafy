package com.betafy.feature.profile.presentation.profileEdit

import com.betafy.common.ReadingTime

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import com.betafy.betafyapp.core.uikit.components.rememberTourSettings
import com.betafy.betafyapp.core.uikit.components.setToursEnabled
import androidx.compose.material3.Text
import com.betafy.betafyapp.core.uikit.components.AppBackButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalContext
import com.betafy.betafyapp.core.uikit.components.LocalTourAnchorRegistry
import com.betafy.betafyapp.core.uikit.components.TourAnchorRegistry
import com.betafy.betafyapp.core.uikit.components.tourAnchor
import com.betafy.betafyapp.core.uikit.components.TourStep
import com.betafy.betafyapp.core.uikit.components.SpotlightTour
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.betafy.betafyapp.core.uikit.theme.BetafySizes
import com.betafy.betafyapp.core.uikit.theme.BetafySpacing
import com.betafy.feature.profile.domain.model.ProfileChoices
import com.betafy.feature.profile.presentation.ProfileKind

@Composable
fun ProfileEditRoute(
    onBack: () -> Unit,
    onDone: (message: String) -> Unit,
    viewModel: ProfileEditViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(state.saved) {
        if (state.saved) onDone(savedMessage(state))
    }
    LaunchedEffect(state.deleted) {
        if (state.deleted) onDone(deletedMessage(state))
    }

    ProfileEditScreen(
        state = state,
        onBack = onBack,
        onBioChange = viewModel::onBioChange,
        onExperienceChange = viewModel::onExperienceChange,
        onLanguageChange = viewModel::onLanguageChange,
        onMaxWordCountChange = viewModel::onMaxWordCountChange,
        onAvailableChange = viewModel::onAvailableChange,
        onCooperationChange = viewModel::onCooperationChange,
        onPriceChange = viewModel::onPriceChange,
        onToggleGenre = viewModel::toggleGenre,
        onToggleFeedbackType = viewModel::toggleFeedbackType,
        onToggleCopyrightType = viewModel::toggleCopyrightType,
        onRetry = viewModel::load,
        onSave = viewModel::save,
        onDelete = viewModel::delete
    )
}

@Composable
fun ProfileEditScreen(
    state: ProfileEditUiState,
    onBack: () -> Unit,
    onBioChange: (String) -> Unit,
    onExperienceChange: (String) -> Unit,
    onLanguageChange: (String) -> Unit,
    onMaxWordCountChange: (String) -> Unit,
    onAvailableChange: (Boolean) -> Unit,
    onCooperationChange: (String) -> Unit,
    onPriceChange: (String) -> Unit,
    onToggleGenre: (String) -> Unit,
    onToggleFeedbackType: (String) -> Unit,
    onToggleCopyrightType: (String) -> Unit = {},
    onRetry: () -> Unit,
    onSave: () -> Unit,
    onDelete: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val context = LocalContext.current
    val guidePrefs = remember { context.getSharedPreferences("betafy_tour", android.content.Context.MODE_PRIVATE) }
    val tourSettings = rememberTourSettings(state.userId)
    var guideStep by rememberSaveable(state.kind, state.isEditing, state.userId, tourSettings.generation) {
        mutableIntStateOf(if (state.isEditing || guidePrefs.getBoolean("skip:${state.userId}", false)) -1 else 0)
    }
    val steps = remember(state.kind) {
        buildList {
            add(TourStep("form.bio", "Расскажите о себе", "Заполните поле, чтобы другие участники узнали вас."))
            add(TourStep("form.experience", "Выберите опыт", "Укажите, сколько времени вы читаете или пишете."))
            add(TourStep("form.language", "Выберите язык", "Он поможет подобрать совместимые профили и книги."))
            if (state.kind == ProfileKind.READER) {
                add(TourStep("form.volume", "Объём работы", "Укажите максимальное количество слов, которое готовы прочитать."))
                add(TourStep("form.copyright", "Авторское право", "Выберите ориджинал, фанфик или оба варианта."))
                add(TourStep("form.format", "Формат сотрудничества", "Выберите подходящие условия чтения."))
                add(TourStep("form.genres", "Ваши жанры", "Выберите жанры, которые вам интересны."))
                add(TourStep("form.feedback", "Обратная связь", "Отметьте, на что готовы обратить внимание."))
            }
            add(TourStep("form.save", "Создайте профиль", "Проверьте заполненные данные и нажмите «Создать»."))
        }
    }
    val anchors = remember { mutableStateMapOf<String, Rect>() }
    val requesters = remember(state.kind) { steps.associate { it.anchor to BringIntoViewRequester() } }
    val currentStep = steps.getOrNull(guideStep)
    val keyboardOpen = WindowInsets.ime.getBottom(LocalDensity.current) > 0
    val enabled = tourSettings.enabled && state.loaded && !state.isEditing && !keyboardOpen && currentStep != null
    val currentStepState = rememberUpdatedState(currentStep)
    val enabledState = rememberUpdatedState(enabled)
    val registry = remember(state.kind, state.isEditing, state.userId) {
        object : TourAnchorRegistry {
            override fun update(id: String, bounds: Rect) { if (anchors[id] != bounds) anchors[id] = bounds }
            override fun remove(id: String) { anchors.remove(id) }
            override fun activate(id: String) {
                if (enabledState.value && currentStepState.value?.anchor == id && id == "form.save") guideStep = -1
            }
        }
    }
    LaunchedEffect(guideStep, state.loaded, keyboardOpen) {
        if (enabled) currentStep?.let { requesters[it.anchor]?.bringIntoView() }
    }

    val title = when {
        state.isEditing && state.kind == ProfileKind.READER ->
            "Редактирование профиля ридера"

        state.isEditing ->
            "Редактирование профиля писателя"

        state.kind == ProfileKind.READER ->
            "Создание профиля ридера"

        else ->
            "Создание профиля писателя"
    }

    Box(Modifier.fillMaxSize()) {
        CompositionLocalProvider(LocalTourAnchorRegistry provides registry) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .safeDrawingPadding()
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = BetafySpacing.screenHorizontal,
                    vertical = BetafySpacing.xs
                ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(BetafySpacing.xs)
        ) {
            AppBackButton(onBack)

            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = colors.onSurface
            )
        }

        when {
            state.isLoading && !state.loaded -> Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }

            !state.loaded -> Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = BetafySpacing.screenHorizontal),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = state.error ?: "Не удалось загрузить данные",
                    color = colors.error,
                    style = MaterialTheme.typography.bodyLarge
                )

                Spacer(Modifier.height(BetafySpacing.md))

                Button(
                    onClick = onRetry,
                    shape = CircleShape
                ) {
                    Text("Повторить")
                }
            }

            else -> Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(
                        horizontal = BetafySpacing.screenHorizontal,
                        vertical = BetafySpacing.xs
                    ),
                verticalArrangement = Arrangement.spacedBy(BetafySpacing.md)
            ) {
                OutlinedTextField(
                    value = state.bio,
                    onValueChange = onBioChange,
                    label = {
                        Text(
                            if (state.kind == ProfileKind.READER) {
                                "О себе"
                            } else {
                                "Об авторе"
                            }
                        )
                    },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth().tourAnchor("form.bio").bringIntoViewRequester(requesters.getValue("form.bio"))
                )

                Box(Modifier.tourAnchor("form.experience").bringIntoViewRequester(requesters.getValue("form.experience"))) {
                    ChoiceField(
                        label = "Уровень опыта",
                        value = state.experienceLevel,
                        options = ProfileChoices.experienceLevels,
                        onSelect = { onExperienceChange(it); if (guideStep == 1) guideStep = 2 }
                    )
                }

                Box(Modifier.tourAnchor("form.language").bringIntoViewRequester(requesters.getValue("form.language"))) {
                    ChoiceField(
                        label = "Язык",
                        value = state.preferredLanguage,
                        options = ProfileChoices.languages,
                        onSelect = { onLanguageChange(it); if (guideStep == 2) guideStep = 3 }
                    )
                }

                if (state.kind == ProfileKind.READER) {
                    OutlinedTextField(
                        value = state.maxWordCount,
                        onValueChange = onMaxWordCountChange,
                        label = {
                            Text("Максимальный объём (слов)")
                        },
                        supportingText = { Text(ReadingTime.inputHint(state.maxWordCount), style = MaterialTheme.typography.bodySmall) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number
                        ),
                        modifier = Modifier.fillMaxWidth().tourAnchor("form.volume")
                            .bringIntoViewRequester(requesters.getValue("form.volume"))
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Принимаю работы",
                            style = MaterialTheme.typography.bodyLarge,
                            color = colors.onSurface
                        )

                        Switch(
                            checked = state.isAvailable,
                            onCheckedChange = onAvailableChange
                        )
                    }

                    Box(Modifier.tourAnchor("form.copyright").bringIntoViewRequester(requesters.getValue("form.copyright"))) {
                        CopyrightTypeSelector(selected = state.copyrightTypes, onToggle = onToggleCopyrightType)
                    }

                    SectionLabel("Формат")

                    FlowRow(
                        modifier = Modifier.tourAnchor("form.format").bringIntoViewRequester(requesters.getValue("form.format")),
                        horizontalArrangement = Arrangement.spacedBy(BetafySpacing.xs),
                        verticalArrangement = Arrangement.spacedBy(BetafySpacing.xs)
                    ) {
                        ProfileChoices.cooperationTypes.forEach { option ->
                            FilterChip(
                                selected = state.cooperationType == option,
                                onClick = {
                                    onCooperationChange(option)
                                },
                                label = {
                                    Text(option.replaceFirstChar { it.uppercase() })
                                }
                            )
                        }
                    }

                    if (state.cooperationType == ProfileChoices.PAID) {
                        OutlinedTextField(
                            value = state.price,
                            onValueChange = onPriceChange,
                            label = {
                                Text("Цена, ₽")
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Decimal
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Box(Modifier.tourAnchor("form.genres").bringIntoViewRequester(requesters.getValue("form.genres"))) {
                        GenresCard(genres = state.genres, selectedIds = state.selectedGenreIds, onToggle = onToggleGenre)
                    }
                    Box(Modifier.tourAnchor("form.feedback").bringIntoViewRequester(requesters.getValue("form.feedback"))) {
                        CompetenciesCard(types = state.feedbackTypes, selectedIds = state.selectedFeedbackTypeIds, onToggle = onToggleFeedbackType)
                    }
                }

                state.error?.let {
                    Text(
                        text = it,
                        color = colors.error,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                Button(
                    onClick = onSave,
                    enabled = !state.isSaving && !state.isDeleting,
                    shape = CircleShape,
                    modifier = Modifier
                        .fillMaxWidth()
                        .tourAnchor("form.save")
                        .bringIntoViewRequester(requesters.getValue("form.save"))
                        .height(BetafySizes.buttonHeight)
                ) {
                    if (state.isSaving) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text(
                            text = if (state.isEditing) {
                                "Сохранить"
                            } else {
                                "Создать"
                            },
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                }

                if (state.isEditing) {
                    DeleteProfileSection(
                        kind = state.kind,
                        isDeleting = state.isDeleting,
                        enabled = !state.isSaving && !state.isDeleting,
                        onConfirm = onDelete
                    )
                }

                Spacer(Modifier.height(BetafySpacing.md))
            }
        }
    }
        }
        if (enabled && currentStep != null) {
            anchors[currentStep.anchor]?.let { bounds ->
                SpotlightTour(
                    bounds = bounds, step = currentStep, index = guideStep, count = steps.size,
                    onNext = { if (guideStep < steps.lastIndex) guideStep++ else guideStep = -1 },
                    onSkip = {
                        setToursEnabled(context, state.userId, false)
                        guideStep = -1
                    }
                )
            }
        }
    }
}

@Composable
private fun ChoiceField(
    label: String,
    value: String,
    options: List<String>,
    onSelect: (String) -> Unit
) {
    var expanded by remember {
        mutableStateOf(false)
    }

    Box(modifier = Modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = value,
            onValueChange = {},
            readOnly = true,
            label = {
                Text(label)
            },
            trailingIcon = {
                Icon(
                    Icons.Filled.ArrowDropDown,
                    contentDescription = null
                )
            },
            modifier = Modifier.fillMaxWidth()
        )

        Box(
            modifier = Modifier
                .matchParentSize()
                .clickable {
                    expanded = true
                }
        )

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = {
                expanded = false
            }
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = {
                        Text(option)
                    },
                    onClick = {
                        onSelect(option)
                        expanded = false
                    }
                )
            }
        }
    }
}

private fun savedMessage(state: ProfileEditUiState): String {
    val who = if (state.kind == ProfileKind.READER) {
        "ридера"
    } else {
        "писателя"
    }

    val what = if (state.isEditing) {
        "обновлён"
    } else {
        "создан"
    }

    return "Профиль $who $what"
}

private fun deletedMessage(state: ProfileEditUiState): String {
    val who = if (state.kind == ProfileKind.READER) {
        "ридера"
    } else {
        "писателя"
    }

    return "Профиль $who удалён"
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text.uppercase(),
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}