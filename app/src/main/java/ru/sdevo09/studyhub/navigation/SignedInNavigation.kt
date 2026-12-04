package ru.sdevo09.studyhub.navigation

import android.widget.Toast
import ru.sdevo09.studyhub.BuildConfig
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.lifecycle.Lifecycle
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import ru.sdevo09.chats.presentation.screen.ChatsScreen
import ru.sdevo09.chats.presentation.model.ChatScreenState
import ru.sdevo09.chats.presentation.viewmodel.ChatViewModel
import ru.sdevo09.design_system.AshinaTheme
import ru.sdevo09.design_system.component.organism.navigation.BottomBar
import ru.sdevo09.design_system.component.organism.navigation.BottomBarIntent
import ru.sdevo09.design_system.component.organism.navigation.BottomBarDestination
import ru.sdevo09.design_system.component.screen.PlaceholderScreen
import ru.sdevo09.schedule.presentation.model.ScheduleToolsMode
import ru.sdevo09.learning.presentation.screen.LearningScreen
import ru.sdevo09.learning.presentation.model.LearningPage
import ru.sdevo09.learning.presentation.model.LearningState
import ru.sdevo09.learning.presentation.viewmodel.LearningViewModel
import ru.sdevo09.notes.presentation.screen.NotesScreen
import ru.sdevo09.schedule.presentation.screen.ScheduleScreen
import ru.sdevo09.schedule.presentation.component.scheduletools.toBottomBarAppearance
import ru.sdevo09.schedule.presentation.model.ScheduleItemState
import ru.sdevo09.schedule.presentation.viewmodel.ScheduleViewModel
import ru.sdevo09.studyhub.navigation.rout.ChatsRoute
import ru.sdevo09.studyhub.navigation.rout.LearningRoute
import ru.sdevo09.studyhub.navigation.rout.NotesRoute
import ru.sdevo09.studyhub.navigation.rout.PlaceholderRoute
import ru.sdevo09.studyhub.navigation.rout.ScheduleRoute
import ru.sdevo09.studyhub.navigation.utils.slideDirectionTo
import ru.sdevo09.studyhub.presentation.utls.toBottomBarState
import ru.sdevo09.studyhub.presentation.utls.toRoute

@Composable
internal fun SignedInNavigation(
    userId: String,
    sessionKey: Long,
    darkTheme: Boolean,
    onThemeChange: (Boolean) -> Unit,
    onSignOut: () -> Unit,
) {
    val navController = rememberNavController()
    val entry by navController.currentBackStackEntryAsState()
    val schedule: ScheduleViewModel = koinViewModel(key = "schedule-$sessionKey") { parametersOf(userId) }
    val scheduleState by schedule.schedule.collectAsStateWithLifecycle()
    val toolsMode by schedule.toolsMode.collectAsStateWithLifecycle()

    val chat: ChatViewModel = koinViewModel(key = "chats-$sessionKey")
    val chatState by chat.uiState.collectAsStateWithLifecycle()
    val chatContent: ChatScreenState.Content? = when (val current = chatState) {
        is ChatScreenState.Content -> current
        is ChatScreenState.Error -> current.previous
        is ChatScreenState.Loading -> current.previous
    }

    val learning: LearningViewModel = koinViewModel(key = "learning-$sessionKey")
    val learningState by learning.uiState.collectAsStateWithLifecycle()
    val menuVisible = androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
    val learningPage = (learningState as? LearningState.Content)?.pages?.lastOrNull()

    val chatShowsBar = chatContent?.list?.archived != true && chatContent?.openChannelId == null

    val bottomBar = entry?.destination.toBottomBarState(scheduleState.toBottomBarAppearance())
        ?.takeUnless {
            it.selected == BottomBarDestination.Schedule && toolsMode == ScheduleToolsMode.Search ||
                    it.selected == BottomBarDestination.Chats && !chatShowsBar ||
                    it.selected == BottomBarDestination.Learning && (
                    menuVisible.value || (learningPage != null && learningPage != LearningPage.Home)
                    )
        }
    val colors = AshinaTheme.colorScheme
    val spacing = AshinaTheme.spacing
    val mock: (String) -> Unit = { navController.navigate(PlaceholderRoute(it)) }

    Scaffold(containerColor = colors.background.secondary) { padding ->
        Box(Modifier.fillMaxSize()) {
            NavHost(
                navController = navController,
                startDestination = ScheduleRoute,
                modifier = Modifier.padding(padding).imePadding().clipToBounds(),
                enterTransition = {
                    slideIntoContainer(
                        initialState.destination.slideDirectionTo(targetState.destination, false),
                        tween(200),
                    )
                },
                exitTransition = { androidx.compose.animation.fadeOut(tween(140)) },
                popEnterTransition = {
                    slideIntoContainer(
                        initialState.destination.slideDirectionTo(targetState.destination, true),
                        tween(200),
                    )
                },
                popExitTransition = { androidx.compose.animation.fadeOut(tween(140)) },
            ) {
                composable<ScheduleRoute> {
                    ScheduleScreen(
                        onAddNote = { id ->
                            val title = (scheduleState as? ScheduleItemState.ScheduleContent)
                                ?.schedule?.firstOrNull { it.id == id }?.discipline
                            navController.navigate(NotesRoute(lessonId = id, lessonTitle = title))
                        },
                        userId = userId,
                        onOpenTeacher = mock,
                        onOpenNote = { navController.navigate(NotesRoute(noteId = it)) },
                        allowDemoLesson = BuildConfig.DEBUG,
                        viewModel = schedule,
                    )
                }
                composable<ChatsRoute> {
                    ChatsScreen(chat, onTeacher = mock, reserveBottomBarSpace = chatShowsBar)
                }
                composable<LearningRoute> {
                    LearningScreen(
                        learning,
                        onNotes = { navController.navigate(NotesRoute()) },
                        onSignOut = onSignOut,
                        onMock = mock,
                        darkTheme = darkTheme,
                        onThemeChange = onThemeChange,
                        onMenuVisibility = { menuVisible.value = it },
                    )
                }
                composable<NotesRoute> { backStackEntry ->
                    val route = backStackEntry.toRoute<NotesRoute>()
                    NotesScreen(
                        route.lessonId,
                        noteId = route.noteId,
                        userId = userId,
                        lessonTitle = route.lessonTitle,
                        onBack = { navController.popBackStack() },
                    )
                }
                composable<PlaceholderRoute> { backStackEntry ->
                    val route = backStackEntry.toRoute<PlaceholderRoute>()
                    val context = LocalContext.current
                    LaunchedEffect(route.title) {
                        Toast.makeText(context, route.title, Toast.LENGTH_SHORT).show()
                    }
                    PlaceholderScreen(
                        onBack = { navController.popBackStack() },
                    )
                }
            }
            bottomBar?.let { state ->
                Box(
                    Modifier.align(Alignment.BottomCenter).fillMaxWidth()
                        .navigationBarsPadding().padding(bottom = spacing.s500),
                    contentAlignment = Alignment.Center,
                ) {
                    BottomBar(state, onIntent = { intent ->
                        if (navController.currentBackStackEntry?.lifecycle?.currentState != Lifecycle.State.RESUMED) {
                            return@BottomBar
                        }
                        when (intent) {
                            is BottomBarIntent.Navigate ->
                                navController.navigate(intent.destination.toRoute()) {
                                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                        }
                    })
                }
            }
        }
    }
}