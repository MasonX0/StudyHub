// Назначение: Возвращает выбранную группу или занятие из маршрута поиска в расписание.
package ru.sdevo09.studyhub.navigation.featurenav

import androidx.compose.runtime.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.*
import kotlinx.serialization.Serializable
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import ru.sdevo09.design_system.component.organism.navigation.bottombar.BottomBarAppearance
import ru.sdevo09.schedule.presentation.screen.schedule.ScheduleScreen
import ru.sdevo09.schedule.presentation.screen.schedule.utils.toBottomBarAppearance
import ru.sdevo09.schedule.presentation.screen.schedule.viewmodel.ScheduleViewModel
import ru.sdevo09.schedule.presentation.screen.schedulesearch.ScheduleSearchScreen
import ru.sdevo09.schedule.presentation.shared.model.ScheduleIntent
import ru.sdevo09.schedule.presentation.shared.model.ScheduleItemState
import ru.sdevo09.studyhub.BuildConfig
import ru.sdevo09.studyhub.navigation.routes.NotesRoute

@Serializable private data object TimetableRoute
@Serializable private data object ScheduleSearchRoute

@Composable
internal fun ScheduleNavigation(userId: String, onNotes: (NotesRoute) -> Unit, onTeacher: (String) -> Unit,
    onAppearance: (BottomBarAppearance) -> Unit, onBarVisibility: (Boolean) -> Unit) {
    val controller = rememberNavController()
    val entry by controller.currentBackStackEntryAsState()
    SideEffect { onBarVisibility(entry?.destination?.hasRoute<ScheduleSearchRoute>() != true) }
    NavHost(controller, startDestination = TimetableRoute) {
        composable<TimetableRoute> {
            val vm: ScheduleViewModel = koinViewModel { parametersOf(userId) }
            val state by vm.uiState.collectAsStateWithLifecycle()
            SideEffect { onAppearance(state.toBottomBarAppearance()) }
            ScheduleScreen(
                onSearch = { controller.navigate(ScheduleSearchRoute) { launchSingleTop = true } },
                onAddNote = { id ->
                    val title = (state as? ScheduleItemState.ScheduleContent)?.schedule?.find { it.id == id }?.discipline
                    onNotes(NotesRoute(lessonId = id, lessonTitle = title, createNote = id == null))
                },
                userId = userId, onOpenTeacher = onTeacher, onOpenNote = { onNotes(NotesRoute(noteId = it)) },
                allowDemoLesson = BuildConfig.DEBUG, viewModel = vm,
            )
        }
        composable<ScheduleSearchRoute> { searchEntry ->
            val owner = remember(searchEntry) { controller.getBackStackEntry<TimetableRoute>() }
            val timetable: ScheduleViewModel = koinViewModel(viewModelStoreOwner = owner) { parametersOf(userId) }
            val state by timetable.uiState.collectAsStateWithLifecycle()
            ScheduleSearchScreen(state, onBack = { controller.popBackStack() }, onSelect = { action ->
                if (action !is ScheduleIntent.Lesson.CheckInDemo && action != ScheduleIntent.Calendar.Retry) controller.popBackStack()
                timetable.dispatch(action)
            })
        }
    }
}
