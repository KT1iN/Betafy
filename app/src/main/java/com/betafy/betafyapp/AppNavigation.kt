package com.betafy.betafyapp

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.betafy.feature.chats.domain.model.ConversationRequest
import com.betafy.feature.chats.presentation.ChatsScreen
import com.betafy.feature.chats.presentation.ChatsViewModel
import com.betafy.feature.auth.presentation.SecuritySettingsScreen
import com.betafy.feature.auth.presentation.PasswordResetScreen
import com.betafy.feature.auth.presentation.LoginScreen
import com.betafy.feature.auth.presentation.RegisterScreen
import com.betafy.feature.auth.presentation.SessionViewModel
import com.betafy.feature.match.presentation.MatchScreen
import com.betafy.feature.match.presentation.MatchViewModel
import com.betafy.feature.notification.presentation.NotificationBell
import com.betafy.feature.notification.presentation.NotificationInboxViewModel
import com.betafy.feature.notification.presentation.NotificationKinds
import com.betafy.feature.profile.presentation.MyProfileRoute
import com.betafy.feature.profile.presentation.ProfileKind
import com.betafy.feature.profile.presentation.ProfileRoutes
import com.betafy.feature.profile.presentation.WorkRoutes
import com.betafy.feature.profile.presentation.addWork.AddWorkRoute
import com.betafy.feature.profile.presentation.profileEdit.ProfileEditRoute
import com.betafy.feature.search.presentation.SearchScreen
import com.betafy.feature.search.presentation.SearchViewModel
import com.betafy.feature.search.presentation.PublicProfileScreen
import com.betafy.feature.search.domain.SearchRole
import com.betafy.feature.splash.presentation.SplashScreen
import com.betafy.presentation.navigation.screen.NavigationScreen
import com.betafy.presentation.navigation.screen.colors
import kotlinx.coroutines.delay

private const val SPLASH = "splash"
private const val LOGIN = "login"
private const val REGISTER = "register"
private const val HOME = "home"
private const val SECURITY = "security"
private const val FAQ = "faq"
private const val ABOUT = "about"
private const val PASSWORD_RESET = "password_reset"

private const val REGISTERED_KEY = "registered"

private const val SPLASH_DURATION = 5000L

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    val session: SessionViewModel = hiltViewModel()
    val inbox: NotificationInboxViewModel = hiltViewModel()

    NavHost(
        navController = navController,
        startDestination = SPLASH
    ) {

        // ====================================================
        // SPLASH SCREEN
        // ====================================================

        composable(SPLASH) {

            LaunchedEffect(Unit) {
                // Ждём завершения анимации заставки.
                delay(SPLASH_DURATION)

                // Проверяем авторизацию после заставки.
                val destination = if (session.isLoggedIn()) {
                    HOME
                } else {
                    LOGIN
                }

                navController.navigate(destination) {
                    popUpTo(SPLASH) {
                        inclusive = true
                    }

                    launchSingleTop = true
                }
            }

            SplashScreen()
        }

        // ====================================================
        // LOGIN
        // ====================================================

        composable(LOGIN) { entry ->

            val registered by entry.savedStateHandle
                .getStateFlow(REGISTERED_KEY, false)
                .collectAsStateWithLifecycle()

            LoginScreen(
                onAuthorized = {
                    navController.navigate(HOME) {
                        popUpTo(LOGIN) {
                            inclusive = true
                        }

                        launchSingleTop = true
                    }
                },

                onRegisterClick = {
                    navController.navigate(REGISTER)
                },

                registered = registered,
                onForgotPassword = { navController.navigate(PASSWORD_RESET) }
            )
        }

        // ====================================================
        // REGISTER
        // ====================================================

        composable(FAQ) { FaqScreen(onBack = { navController.popBackStack() }) }
        composable(ABOUT) {
            AboutScreen(onBack = { navController.popBackStack() }, onOpenFaq = { navController.navigate(FAQ) })
        }
        composable(SECURITY) {
            SecuritySettingsScreen(
                onBack = { navController.popBackStack() },
                onNameChanged = session::refreshUsername
            )
        }
        composable(PASSWORD_RESET) {
            PasswordResetScreen(onBack = { navController.popBackStack() })
        }

        composable(REGISTER) {

            RegisterScreen(
                onRegistered = {
                    navController.previousBackStackEntry
                        ?.savedStateHandle
                        ?.set(REGISTERED_KEY, true)

                    navController.popBackStack()
                },

                onBackToLogin = {
                    navController.popBackStack()
                }
            )
        }

        // ====================================================
        // HOME
        // ====================================================

        composable(HOME) {
            val matching: MatchViewModel = hiltViewModel()
            val chats: ChatsViewModel = hiltViewModel()
            var preferWriterProfile by remember { mutableStateOf(false) }
            val userName by session.username.collectAsStateWithLifecycle()
            val chatState by chats.state.collectAsStateWithLifecycle()
            val lifecycleOwner = LocalLifecycleOwner.current
            LaunchedEffect(chats) {
                chats.incoming.collect { event ->
                    val userId = session.currentUserId().orEmpty()
                    val nick = event.peerUsername
                    val text = if (nick.isBlank()) {
                        "Вам написал ${event.peerName}"
                    } else {
                        "Вам написал ${event.peerName} (@$nick)"
                    }
                    inbox.signal(userId, NotificationKinds.MESSAGE, text, event.matchId)
                }
            }
            LaunchedEffect(lifecycleOwner) {
                lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
                    val userId = session.currentUserId()
                    chats.start(userId.orEmpty())
                    inbox.open(userId.orEmpty())
                    session.refreshUsername()
                }
            }

            val search: SearchViewModel = hiltViewModel()
            val uid = session.currentUserId().orEmpty()
            val requestFlow = remember(chats, uid) { chats.observeRequests(uid) }
            val requests by requestFlow.collectAsStateWithLifecycle(initialValue = emptyList())
            val matchesFlow = remember(matching, uid) { matching.observeNotices(uid) }
            val matchNotices by matchesFlow.collectAsStateWithLifecycle(initialValue = emptyList())
            LaunchedEffect(uid, matchNotices) {
                matching.refreshAfterDeclines(uid, matchNotices.filter { it.declined }.map { it.matchId })
                matchNotices.forEach { notice ->
                    val kind = if (notice.declined) NotificationKinds.REQUEST_DECLINED else NotificationKinds.INTEREST
                    inbox.ensure(uid, kind, notice.text, notice.matchId)
                }
            }
            LaunchedEffect(uid, requests) {
                requests.forEach { request ->
                    if (request.recipientId == uid && request.status == ConversationRequest.PENDING) {
                        inbox.ensure(
                            uid, NotificationKinds.CONVERSATION_REQUEST,
                            "Вам предложили начать переписку", request.id
                        )
                    } else if (request.senderId == uid && request.status == ConversationRequest.DECLINED) {
                        val nick = request.recipientUsername.trim().removePrefix("@")
                        val who = if (nick.isBlank()) "Пользователь" else "Пользователь @$nick"
                        inbox.ensure(uid, NotificationKinds.REQUEST_DECLINED, "$who отклонил ваш запрос", request.id)
                    }
                }
            }
            NavigationScreen(
                searchContent = { open, profile ->
                    SearchScreen(search, uid, { open(it.role == SearchRole.READER, it.uid) }, profile)
                },
                publicProfileContent = { reader, profileUid, back, profile ->
                    PublicProfileScreen(
                        model = search,
                        role = if (reader) SearchRole.READER else SearchRole.AUTHOR,
                        uid = profileUid,
                        ownUid = uid,
                        back = back,
                        openProfileTab = profile,
                        onSendRequest = { message -> chats.requestConversation(profileUid, message) }
                    )
                },
                userName = userName,
                tourUserId = uid,
                chatsUnread = chatState.unread,
                chatsHaveItems = chatState.orderedChats.isNotEmpty(),
                chatThreadOpen = chatState.opened != null,
                profileContent = {
                    MyProfileRoute(
                        preferWriter = preferWriterProfile,
                        onWriterPreferenceConsumed = { preferWriterProfile = false },
                        onLogout = {
                            session.signOut()
                            navController.navigate(LOGIN) {
                                popUpTo(HOME) { inclusive = true }
                                launchSingleTop = true
                            }
                        },
                        onOpenSecurity = { navController.navigate(SECURITY) },
                        onOpenFaq = { navController.navigate(FAQ) },
                        onOpenAbout = { navController.navigate(ABOUT) },
                        onCreateReader = { navController.navigate(ProfileRoutes.create(ProfileKind.READER)) },
                        onCreateWriter = { navController.navigate(ProfileRoutes.create(ProfileKind.WRITER)) },
                        onOpenReaderSettings = { navController.navigate(ProfileRoutes.edit(ProfileKind.READER)) },
                        onOpenWriterSettings = { navController.navigate(ProfileRoutes.edit(ProfileKind.WRITER)) },
                        onAddWork = { navController.navigate(WorkRoutes.ADD) }
                    )
                },
                matchContent = { openProfile ->
                    MatchScreen(
                        userId = session.currentUserId().orEmpty(),
                        onOpenProfile = { preferWriterProfile = true; openProfile() }
                    )
                },
                chatsContent = { matchId, token ->
                    ChatsScreen(
                        userId = session.currentUserId().orEmpty(),
                        focusMatchId = matchId,
                        focusToken = token,
                        viewModel = chats
                    )
                },
                bell = { item, openChat ->
                    NotificationBell(
                        accent = item.accent.colors().accent,
                        viewModel = inbox,
                        onWrite = openChat,
                        requestText = { id ->
                            requests.firstOrNull {
                                it.id == id && it.recipientId == uid && it.status == ConversationRequest.PENDING
                            }?.text
                        },
                        canAnswerMatch = { id -> matchNotices.any { it.matchId == id && !it.declined } },
                        onAnswerMatch = { id, accepted -> matching.answerInterest(uid, id, accepted) },
                        onAnswerRequest = chats::answerConversationRequest
                    )
                }
            )
        }

        composable(
            route = ProfileRoutes.PATTERN,
            arguments = listOf(
                navArgument(ProfileRoutes.ARG_KIND) { type = NavType.StringType },
                navArgument(ProfileRoutes.ARG_EDIT) {
                    type = NavType.BoolType
                    defaultValue = false
                }
            )
        ) {
            ProfileEditRoute(
                onBack = { navController.popBackStack() },
                onDone = { message ->
                    inbox.record(session.currentUserId().orEmpty(), NotificationKinds.PROFILE, message)
                    navController.popBackStack()
                }
            )
        }

        composable(WorkRoutes.ADD) {
            AddWorkRoute(
                onBack = { navController.popBackStack() },
                onDone = { navController.popBackStack() }
            )
        }
    }
}
