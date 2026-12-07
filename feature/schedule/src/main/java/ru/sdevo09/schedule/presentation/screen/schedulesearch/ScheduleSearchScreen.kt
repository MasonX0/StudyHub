// Назначение: Экран ищет занятия в текущем расписании и группы в справочнике.
package ru.sdevo09.schedule.presentation.screen.schedulesearch

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.viewmodel.koinViewModel
import ru.sdevo09.design_system.AshinaTheme
import ru.sdevo09.design_system.effect.EffectHandler
import ru.sdevo09.schedule.presentation.screen.schedulesearch.components.schedulesearchcontent.ScheduleSearchContent
import ru.sdevo09.schedule.presentation.screen.schedulesearch.model.ScheduleSearchEffect
import ru.sdevo09.schedule.presentation.shared.components.ScheduleHeader
import ru.sdevo09.schedule.presentation.shared.components.ScheduleLoadingList
import ru.sdevo09.schedule.presentation.shared.model.ScheduleIntent
import ru.sdevo09.schedule.presentation.shared.model.ScheduleItemState
import ru.sdevo09.schedule.presentation.shared.utils.toDisplayState

@Composable
fun ScheduleSearchScreen(timetable: ScheduleItemState, onBack: () -> Unit, onSelect: (ScheduleIntent) -> Unit,
    viewModel: ScheduleSearchViewModel = koinViewModel()) {
    val search by viewModel.uiState.collectAsStateWithLifecycle()
    val display = (timetable as? ScheduleItemState.ScheduleContent)?.copy(query = search.query,
        groupSuggestions = search.groups, groupSearchStatus = search.status)?.toDisplayState(LocalContext.current.resources)
    EffectHandler(viewModel.effects) { effect ->
        when (effect) {
            ScheduleSearchEffect.Back -> onBack()
            is ScheduleSearchEffect.Select -> onSelect(effect.action)
        }
    }
    BackHandler { viewModel.dispatch(ScheduleIntent.Tools.ToggleTools) }
    Scaffold(containerColor = AshinaTheme.colorScheme.background.secondary, contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = { if (display != null) ScheduleHeader(display, true, false, viewModel::dispatch) },
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding)) {
            if (display != null) ScheduleSearchContent(display, viewModel::dispatch, Modifier.fillMaxSize())
            else if (timetable is ScheduleItemState.Error) {
                ru.sdevo09.design_system.component.atom.button.PrimaryButton(
                    ru.sdevo09.design_system.component.atom.button.PrimaryButtonState(
                        androidx.compose.ui.res.stringResource(ru.sdevo09.design_system.R.string.studyhub_common_retry)),
                    onIntent = { onSelect(ScheduleIntent.Calendar.Retry) })
            } else ScheduleLoadingList()
        }
    }
}
