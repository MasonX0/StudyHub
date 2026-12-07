// Назначение: Основной маршрут расписания отображает занятия и открывает маршрут поиска.
package ru.sdevo09.schedule.presentation.screen.schedule

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import java.time.LocalDate
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import ru.sdevo09.design_system.AshinaTheme
import ru.sdevo09.schedule.presentation.screen.schedule.viewmodel.ScheduleViewModel
import ru.sdevo09.schedule.presentation.shared.components.ScheduleHeader
import ru.sdevo09.schedule.presentation.shared.model.ScheduleIntent
import ru.sdevo09.schedule.presentation.shared.model.ScheduleItemState
import ru.sdevo09.schedule.presentation.shared.utils.toDisplayState

/** Displays the selected timetable and handles lesson actions. */
@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun ScheduleScreen(
    onSearch: () -> Unit,
    onAddNote: (String?) -> Unit,
    userId: String,
    onOpenTeacher: (String) -> Unit,
    onOpenNote: (String) -> Unit,
    allowDemoLesson: Boolean = false,
    viewModel: ScheduleViewModel = koinViewModel { parametersOf(userId) },
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val mode by viewModel.toolsMode.collectAsStateWithLifecycle()
    val current = state
    val resources = LocalContext.current.resources
    val today = LocalDate.now()
    val display = remember(current, LocalConfiguration.current, today) {
        (current as? ScheduleItemState.ScheduleContent)?.toDisplayState(resources, today)
    }
        Scaffold(
            containerColor = AshinaTheme.colorScheme.background.secondary,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                if (display != null) ScheduleHeader(display, false,
                    allowDemoLesson && (current as? ScheduleItemState.ScheduleContent)?.isOwnGroup == true,
                    viewModel::dispatch)
            },
        ) { padding ->
            androidx.compose.material3.pulltorefresh.PullToRefreshBox(
                modifier = Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding),
                isRefreshing = current == ScheduleItemState.Loading,
                onRefresh = { viewModel.dispatch(ScheduleIntent.Calendar.Retry) },
            ) {
                SchedulePageContent(current, display, false, mode, viewModel::dispatch)
            }
        }
    ScheduleEffectHandler(
        viewModel.effects,
        state,
        viewModel::dispatch,
        onAddNote,
        onOpenTeacher,
        onOpenNote,
        onSearch,
    )
}
