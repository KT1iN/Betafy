package com.betafy.presentation.navigation.screen

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import com.betafy.betafyapp.core.uikit.components.LocalTourAnchorRegistry
import com.betafy.betafyapp.core.uikit.components.TourAnchorRegistry
import com.betafy.betafyapp.core.uikit.components.rememberTourSettings
import com.betafy.betafyapp.core.uikit.components.setToursEnabled
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.betafy.presentation.navigation.model.NavigationBottomModel

@Composable
fun NavigationScreen(
    profileContent: @Composable () -> Unit,
    searchContent: @Composable ((Boolean, String) -> Unit, () -> Unit) -> Unit,
    publicProfileContent: @Composable (Boolean, String, () -> Unit, () -> Unit) -> Unit,
    userName: String = "",
    tourUserId: String = "",
    chatsUnread: Int = 0,
    chatsHaveItems: Boolean = false,
    chatThreadOpen: Boolean = false,
    bell: (@Composable (NavigationBottomModel, (String) -> Unit) -> Unit)? = null,
    matchContent: @Composable (() -> Unit) -> Unit = { _ -> PlaceholderScreen("Мэтч") },
    chatsContent: @Composable (String?, Int) -> Unit = { _, _ -> PlaceholderScreen("Чаты") },
    navController: NavHostController = rememberNavController()
) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val currentItem = NavigationBottomModel.getNavItems()
        .firstOrNull { it.route == currentRoute } ?: NavigationBottomModel.Search
    val isThread = currentRoute == NavigationBottomModel.Chats.route && chatThreadOpen
    val showTabs = !isThread && (
        currentRoute == null || NavigationBottomModel.getNavItems().any { it.route == currentRoute }
    )
    val openProfileTab: () -> Unit = {
        navController.navigate(NavigationBottomModel.Profile.route) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }
    var chatMatchId by remember { mutableStateOf<String?>(null) }
    var chatToken by remember { mutableStateOf(0) }

    val context = LocalContext.current
    val tourPrefs = remember { context.getSharedPreferences("betafy_tour", android.content.Context.MODE_PRIVATE) }
    val tourSettings = rememberTourSettings(tourUserId)
    val tourKey = "spotlight:v1:${tourUserId}:${currentItem.route}"
    var seen by remember(tourKey, tourSettings) {
        mutableStateOf(tourPrefs.getBoolean(tourKey, false) || tourPrefs.getBoolean("skip:$tourUserId", false))
    }
    var stepIndex by remember(tourKey, tourSettings.generation) { mutableIntStateOf(0) }
    val steps = when (currentItem) {
        NavigationBottomModel.Search -> listOf(
            TourStep("search.field", "Найдите историю или человека", "Нажмите на строку и введите название книги или @username."),
            TourStep("search.filters", "Выберите, что искать", "Переключайте категории, чтобы увидеть только книги, ридеров или авторов."),
            TourStep("nav.${NavigationBottomModel.Profile.route}", "Создайте свой профиль", "Откройте профиль и выберите, с чего начать: вы писатель или бета-ридер.")
        )
        NavigationBottomModel.Match -> listOf(
            TourStep("match.mode", "Выберите направление", "Переключайтесь между поиском ридера для книги и поиском писателя."),
            TourStep("header.bell", "Следите за ответами", "В колокольчике появятся уведомления о запросах и новых событиях.")
        )
        NavigationBottomModel.Chats -> listOf(
            TourStep("chats.list", "Ваши переписки", if (chatsHaveItems)
                "Откройте чат, чтобы продолжить общение. Удержание строки открывает дополнительные действия."
                else "Здесь появятся чаты после принятия запроса на переписку."),
            TourStep("header.bell", "Новые события", "Здесь можно увидеть уведомления о запросах и сообщениях.")
        )
        NavigationBottomModel.Profile -> listOf(
            TourStep("header.bell", "Уведомления", "Нажмите на колокольчик, чтобы посмотреть новые события."),
            TourStep("profile.menu", "Настройте профиль", "Откройте меню, чтобы создать профиль писателя или ридера, изменить настройки и открыть FAQ.")
        )
        else -> emptyList()
    }
    val keyboardOpen = WindowInsets.ime.getBottom(LocalDensity.current) > 0
    val layoutDirection = LocalLayoutDirection.current
    val bottomBarOverlap = if (showTabs && !keyboardOpen) BottomBarOverlapHeight else 0.dp
    val tourActive = tourUserId.isNotBlank() && tourSettings.enabled && showTabs && !seen && !keyboardOpen
    val currentStep = steps.getOrNull(stepIndex)
    val anchors = remember { mutableStateMapOf<String, Rect>() }
    val activeState = rememberUpdatedState(tourActive)
    val stepState = rememberUpdatedState(currentStep)
    val advanceState = rememberUpdatedState {
        if (stepIndex < steps.lastIndex) stepIndex++ else {
            tourPrefs.edit().putBoolean(tourKey, true).apply()
            seen = true
        }
    }
    val registry = remember(tourKey) {
        object : TourAnchorRegistry {
            override fun update(id: String, bounds: Rect) { if (anchors[id] != bounds) anchors[id] = bounds }
            override fun remove(id: String) { anchors.remove(id) }
            override fun activate(id: String) {
                if (activeState.value && stepState.value?.anchor == id) advanceState.value()
            }
        }
    }
    Box(Modifier.fillMaxSize()) {
        CompositionLocalProvider(LocalTourAnchorRegistry provides registry) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            if (showTabs && !keyboardOpen) AppBottomBar(navController, chatsUnread)
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(PaddingValues(
                    start = innerPadding.calculateStartPadding(layoutDirection),
                    top = innerPadding.calculateTopPadding(),
                    end = innerPadding.calculateEndPadding(layoutDirection),
                    bottom = (innerPadding.calculateBottomPadding() - bottomBarOverlap).coerceAtLeast(0.dp)
                ))
        ) {
            if (showTabs) {
                ScreenHeader(
                    item = currentItem,
                    userName = userName,
                    bell = bell?.let { slot ->
                        {
                            slot(currentItem) { matchId ->
                                chatMatchId = matchId
                                chatToken += 1
                                navController.navigate(NavigationBottomModel.Chats.route) {
                                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        }
                    }
                )
            }

            NavHost(
                navController = navController,
                startDestination = NavigationBottomModel.Search.route,
                modifier = Modifier.weight(1f)
            ) {
                composable(NavigationBottomModel.Search.route) {
                    searchContent({ reader, uid ->
                        val role = if (reader) "reader" else "writer"
                        navController.navigate("search/$role/${android.net.Uri.encode(uid)}")
                    }, openProfileTab)
                }
                listOf("reader", "writer").forEach { role ->
                    composable("search/$role/{uid}") { entry ->
                        publicProfileContent(
                            role == "reader",
                            entry.arguments?.getString("uid").orEmpty(),
                            { navController.popBackStack() },
                            openProfileTab
                        )
                    }
                }
                composable(NavigationBottomModel.Match.route) { matchContent(openProfileTab) }
                composable(NavigationBottomModel.Chats.route) { chatsContent(chatMatchId, chatToken) }
                composable(NavigationBottomModel.Profile.route) { profileContent() }
            }
        }
    }
        }
        if (tourActive && currentStep != null) {
            anchors[currentStep.anchor]?.let { bounds ->
                SpotlightTour(
                    bounds = bounds,
                    step = currentStep,
                    index = stepIndex,
                    count = steps.size,
                    onNext = { advanceState.value() },
                    onSkip = {
                        setToursEnabled(context, tourUserId, false)
                        seen = true
                    }
                )
            }
        }
    }
}

@Composable
private fun PlaceholderScreen(title: String) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(text = title, color = MaterialTheme.colorScheme.onSurface)
    }
}
