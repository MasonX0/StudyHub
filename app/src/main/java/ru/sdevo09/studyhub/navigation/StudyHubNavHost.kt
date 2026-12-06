package ru.sdevo09.studyhub.navigation

import androidx.compose.runtime.setValue
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import org.koin.compose.viewmodel.koinViewModel
import ru.sdevo09.chats.presentation.screen.ChatsScreen
import ru.sdevo09.chats.presentation.viewmodel.ChatViewModel
import ru.sdevo09.design_system.component.screen.PlaceholderScreen
import ru.sdevo09.notes.presentation.screen.NotesScreen
import ru.sdevo09.profile.presentation.screen.ProfileScreen
import ru.sdevo09.schedule.presentation.model.ScheduleItemState
import ru.sdevo09.schedule.presentation.screen.ScheduleScreen
import ru.sdevo09.studyhub.BuildConfig
import ru.sdevo09.studyhub.navigation.routes.ChatsRoute
import ru.sdevo09.studyhub.navigation.routes.NotesRoute
import ru.sdevo09.studyhub.navigation.routes.PlaceholderRoute
import ru.sdevo09.studyhub.navigation.routes.ProfileRoute
import ru.sdevo09.studyhub.navigation.routes.ScheduleRoute
import ru.sdevo09.studyhub.navigation.utils.slideDirectionTo

/** Связывает типизированные маршруты с экранами и их навигационными действиями. */
@Composable
internal fun StudyHubNavHost(
    navController: NavHostController,
    userId: String,
    darkTheme: Boolean,
    onThemeChange: (Boolean) -> Unit,
    onSignOut: () -> Unit,
    onMenuVisibility: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val openPlaceholder: (String) -> Unit = { navController.navigate(PlaceholderRoute(it)) }
    NavHost(
        navController = navController,
        startDestination = ScheduleRoute,
        modifier = modifier,
        enterTransition = {
            slideIntoContainer(
                initialState.destination.slideDirectionTo(targetState.destination, false),
                tween(260),
            )
        },
        exitTransition = {
            slideOutOfContainer(
                initialState.destination.slideDirectionTo(targetState.destination, false),
                tween(260),
            )
        },
        popEnterTransition = {
            slideIntoContainer(
                initialState.destination.slideDirectionTo(targetState.destination, true),
                tween(260),
            )
        },
        popExitTransition = {
            slideOutOfContainer(
                initialState.destination.slideDirectionTo(targetState.destination, true),
                tween(260),
            )
        },
    ) {
        composable<ScheduleRoute> { entry ->
            val schedule = sessionSchedule(navController, entry, userId)
            ScheduleScreen(
                onAddNote = { id ->
                    val title = (schedule.schedule.value as? ScheduleItemState.ScheduleContent)
                        ?.schedule?.firstOrNull { it.id == id }?.discipline
                    navController.navigate(NotesRoute(lessonId = id, lessonTitle = title, createNote = id == null))
                },
                userId = userId,
                onOpenTeacher = openPlaceholder,
                onOpenNote = { navController.navigate(NotesRoute(noteId = it)) },
                allowDemoLesson = BuildConfig.DEBUG,
                viewModel = schedule,
            )
        }
        composable<ChatsRoute> {
            val chat: ChatViewModel = koinViewModel()
            val state by chat.uiState.collectAsStateWithLifecycle()
            ChatsScreen(chat, onTeacher = openPlaceholder, reserveBottomBarSpace = state.showsBottomBar())
        }
        composable<ProfileRoute> {
            ProfileScreen(
                koinViewModel(),
                onNotes = { navController.navigate(NotesRoute()) },
                onSignOut = onSignOut,
                onMock = openPlaceholder,
                darkTheme = darkTheme,
                onThemeChange = onThemeChange,
                onMenuVisibility = onMenuVisibility,
            )
        }
        composable<NotesRoute> { backStackEntry ->
            val route = backStackEntry.toRoute<NotesRoute>()
            NotesScreen(
                route.lessonId,
                noteId = route.noteId,
                userId = userId,
                lessonTitle = route.lessonTitle,
                createNote = route.createNote,
                onBack = { navController.popBackStack() },
            )
        }
        composable<PlaceholderRoute> { backStackEntry ->
            val route = backStackEntry.toRoute<PlaceholderRoute>()
            var showFeedback by androidx.compose.runtime.remember(route.title) { androidx.compose.runtime.mutableStateOf(true) }
            if (showFeedback) ru.sdevo09.design_system.component.molecule.feedbacktoast.TransientFeedbackToast(route.title) { showFeedback = false }
            PlaceholderScreen(
                onBack = { navController.popBackStack() },
            )
        }
    }
}
