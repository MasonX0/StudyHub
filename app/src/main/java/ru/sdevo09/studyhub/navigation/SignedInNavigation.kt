package ru.sdevo09.studyhub.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.compose.rememberLifecycleOwner
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import ru.sdevo09.chats.presentation.model.ChatScreenState
import ru.sdevo09.chats.presentation.screen.ChatsScreen
import ru.sdevo09.chats.presentation.viewmodel.ChatViewModel
import ru.sdevo09.design_system.AshinaTheme
import ru.sdevo09.design_system.component.organism.navigation.bottombar.*
import ru.sdevo09.profile.presentation.model.ProfilePage
import ru.sdevo09.profile.presentation.model.ProfileState
import ru.sdevo09.profile.presentation.screen.ProfileScreen
import ru.sdevo09.profile.presentation.viewmodel.ProfileViewModel
import ru.sdevo09.schedule.presentation.component.scheduletools.toBottomBarAppearance
import ru.sdevo09.schedule.presentation.model.ScheduleItemState
import ru.sdevo09.schedule.presentation.model.ScheduleToolsMode
import ru.sdevo09.schedule.presentation.screen.ScheduleScreen
import ru.sdevo09.schedule.presentation.viewmodel.ScheduleViewModel
import ru.sdevo09.studyhub.BuildConfig
import ru.sdevo09.studyhub.navigation.routes.NotesRoute
import ru.sdevo09.studyhub.navigation.routes.PlaceholderRoute

@Composable
internal fun SignedInNavigation(
    userId: String,
    darkTheme: Boolean,
    onThemeChange: (Boolean) -> Unit,
    onSignOut: () -> Unit,
) {
    val navController = rememberNavController()
    Scaffold(containerColor = AshinaTheme.colorScheme.background.secondary) { padding ->
        StudyHubNavHost(
            navController = navController,
            userId = userId,
            modifier = Modifier.padding(padding).consumeWindowInsets(padding).imePadding().clipToBounds(),
        ) {
            SignedInTabs(
                userId, darkTheme, onThemeChange, onSignOut,
                onNotes = { navController.navigate(it) },
                onPlaceholder = { navController.navigate(PlaceholderRoute(it)) },
            )
        }
    }
}

@Composable
private fun SignedInTabs(
    userId: String,
    darkTheme: Boolean,
    onThemeChange: (Boolean) -> Unit,
    onSignOut: () -> Unit,
    onNotes: (NotesRoute) -> Unit,
    onPlaceholder: (String) -> Unit,
) {
    val tabs = BottomBarDestination.ordered
    val home = tabs.indexOf(BottomBarDestination.Schedule)
    val pager = rememberPagerState(initialPage = home) { tabs.size }
    val selected = tabs[pager.settledPage]
    val scope = rememberCoroutineScope()
    val schedule: ScheduleViewModel = koinViewModel { parametersOf(userId) }
    val appearance by remember(schedule) {
        schedule.schedule.map { it.toBottomBarAppearance() }.distinctUntilChanged()
    }.collectAsStateWithLifecycle(schedule.schedule.value.toBottomBarAppearance())
    var menuVisible by remember { mutableStateOf(false) }
    val showBar = when (selected) {
        BottomBarDestination.Schedule -> {
            val mode by schedule.toolsMode.collectAsStateWithLifecycle()
            mode != ScheduleToolsMode.Search
        }
        BottomBarDestination.Chats -> chatBarVisible(koinViewModel())
        BottomBarDestination.Profile -> {
            val profile: ProfileViewModel = koinViewModel()
            val state by profile.uiState.collectAsStateWithLifecycle()
            val page = (state as? ProfileState.Content)?.pages?.lastOrNull()
            !menuVisible && (page == null || page == ProfilePage.Profile)
        }
    }

    BackHandler(enabled = selected != BottomBarDestination.Schedule) {
        scope.launch { pager.animateScrollToPage(home) }
    }
    Box(Modifier.fillMaxSize()) {
        HorizontalPager(
            state = pager,
            key = { tabs[it].name },
            userScrollEnabled = showBar,
            modifier = Modifier.fillMaxSize(),
        ) { index ->
            val owner = rememberLifecycleOwner(
                maxLifecycle = if (index == pager.settledPage) Lifecycle.State.RESUMED else Lifecycle.State.CREATED,
            )
            CompositionLocalProvider(LocalLifecycleOwner provides owner) {
                when (tabs[index]) {
                    BottomBarDestination.Schedule -> ScheduleScreen(
                        onAddNote = { id ->
                            val title = (schedule.schedule.value as? ScheduleItemState.ScheduleContent)
                                ?.schedule?.firstOrNull { it.id == id }?.discipline
                            onNotes(NotesRoute(lessonId = id, lessonTitle = title, createNote = id == null))
                        },
                        userId = userId,
                        onOpenTeacher = onPlaceholder,
                        onOpenNote = { onNotes(NotesRoute(noteId = it)) },
                        allowDemoLesson = BuildConfig.DEBUG,
                        viewModel = schedule,
                    )
                    BottomBarDestination.Chats -> {
                        val chat: ChatViewModel = koinViewModel()
                        ChatsScreen(chat, onTeacher = onPlaceholder, reserveBottomBarSpace = chatBarVisible(chat))
                    }
                    BottomBarDestination.Profile -> ProfileScreen(
                        koinViewModel(),
                        onNotes = { onNotes(NotesRoute()) },
                        onSignOut = onSignOut,
                        onMock = onPlaceholder,
                        darkTheme = darkTheme,
                        onThemeChange = onThemeChange,
                        onMenuVisibility = { menuVisible = it },
                    )
                }
            }
        }
        if (showBar) {
            Box(
                Modifier.align(Alignment.BottomCenter).fillMaxWidth()
                    .navigationBarsPadding().padding(bottom = AshinaTheme.spacing.s500),
                contentAlignment = Alignment.Center,
            ) {
                BottomBar(BottomBarState(tabs[pager.currentPage], appearance), onIntent = { intent ->
                    if (intent is BottomBarIntent.Navigate) {
                        scope.launch { pager.animateScrollToPage(tabs.indexOf(intent.destination)) }
                    }
                })
            }
        }
    }
}

@Composable
private fun chatBarVisible(chat: ChatViewModel): Boolean {
    val visible by remember(chat) {
        chat.uiState.map { it.showsBottomBar() }.distinctUntilChanged()
    }.collectAsStateWithLifecycle(chat.uiState.value.showsBottomBar())
    return visible
}

private fun ChatScreenState.showsBottomBar(): Boolean {
    val content = when (this) {
        is ChatScreenState.Content -> this
        is ChatScreenState.Error -> previous
        is ChatScreenState.Loading -> previous
    }
    return content?.list?.archived != true && content?.openChannelId == null
}
