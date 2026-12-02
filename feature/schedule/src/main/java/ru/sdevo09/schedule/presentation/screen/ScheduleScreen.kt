package ru.sdevo09.schedule.presentation.screen
import androidx.compose.ui.platform.LocalContext
import ru.sdevo09.schedule.R as FeatureStrings
import ru.sdevo09.design_system.R as StudyStrings
import androidx.compose.ui.res.stringResource

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import ru.sdevo09.design_system.component.atom.button.PrimaryButton
import ru.sdevo09.design_system.component.atom.button.PrimaryButtonState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import java.time.LocalDate
import ru.sdevo09.schedule.presentation.model.ScheduleToolsMode
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import ru.sdevo09.design_system.AshinaTheme
import ru.sdevo09.design_system.R
import ru.sdevo09.schedule.presentation.component.ScheduleContent
import ru.sdevo09.schedule.presentation.component.scheduletools.ScheduleEffectHandler
import ru.sdevo09.schedule.presentation.component.schedulesearchcontent.ScheduleSearchContent
import ru.sdevo09.schedule.presentation.component.scheduletools.ScheduleTools
import ru.sdevo09.schedule.presentation.component.ScheduleToolsState
import ru.sdevo09.schedule.presentation.component.toDisplayState
import ru.sdevo09.schedule.presentation.model.ScheduleItemState
import ru.sdevo09.schedule.presentation.viewmodel.ScheduleIntent
import ru.sdevo09.schedule.presentation.viewmodel.ScheduleViewModel

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun ScheduleScreen(
    onAddNote: (String) -> Unit,
    userId: String,
    onOpenTeacher: (String) -> Unit,
    onOpenNote: (String) -> Unit,
    allowDemoLesson: Boolean = false,
    viewModel: ScheduleViewModel = koinViewModel { parametersOf(userId) },
) {
    val state by viewModel.schedule.collectAsStateWithLifecycle()
    val mode by viewModel.toolsMode.collectAsStateWithLifecycle()
    val spacing = AshinaTheme.spacing
    val colors = AshinaTheme.colorScheme
    val prefs = LocalContext.current.getSharedPreferences("schedule_ack", android.content.Context.MODE_PRIVATE)
    val content = state as? ScheduleItemState.ScheduleContent
    val ackKey = userId + "/" + content?.groupId
    var acknowledged by androidx.compose.runtime.remember(ackKey) {
        androidx.compose.runtime.mutableStateOf(prefs.getStringSet(ackKey, emptySet()).orEmpty().toSet())
    }
    val pending = content?.changesById.orEmpty().filterKeys { it !in acknowledged }
    if (pending.isNotEmpty()) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = {},
            title = { Text(stringResource(FeatureStrings.string.schedule_changes_title)) },
            text = { Text(pending.values.joinToString("\n")) },
            confirmButton = { androidx.compose.material3.TextButton(onClick = {
                acknowledged = acknowledged + pending.keys
                prefs.edit().putStringSet(ackKey, acknowledged).apply()
            }) { Text(stringResource(android.R.string.ok)) } }
        )
    }
    androidx.compose.material3.pulltorefresh.PullToRefreshBox(isRefreshing = state == ScheduleItemState.Loading, onRefresh = { viewModel.onIntent(ScheduleIntent.Retry) }) {
        when (val current = state) {
            ScheduleItemState.Loading -> ScheduleLoadingList()

            is ScheduleItemState.Error -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(start= spacing.s500, end = spacing.s500, bottom = 200.dp),
                    verticalArrangement = Arrangement.spacedBy(spacing.s300),
                ) {
                    Image(
                        painter = painterResource(ru.sdevo09.schedule.R.drawable.mockcat),
                        contentDescription = null,
                        modifier = Modifier
                            .size(300.dp)
                    )
                    Text(stringResource(FeatureStrings.string.schedule_load_failed))
                    PrimaryButton(
                        PrimaryButtonState(stringResource(StudyStrings.string.studyhub_common_retry)),
                        onIntent = { viewModel.onIntent(ScheduleIntent.Retry) },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    if (!current.isOwnGroup) {
                        PrimaryButton(
                            PrimaryButtonState(stringResource(FeatureStrings.string.schedule_own_group)),
                            onIntent = { viewModel.onIntent(ScheduleIntent.OwnGroup) },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
            is ScheduleItemState.ScheduleContent -> {
                val display = current.toDisplayState(LocalContext.current.resources)
                if (mode == ScheduleToolsMode.Search) {
                    BackHandler { viewModel.onIntent(ScheduleIntent.ToggleTools) }
                    ScheduleSearchContent(display, viewModel::onIntent, Modifier.fillMaxSize())
                } else {
                    Box(Modifier.fillMaxSize()) {
                        ScheduleContent(
                            display,
                            onIntent = viewModel::onIntent,
                            modifier = Modifier.fillMaxSize(),
                            hasChanges = pending.isNotEmpty(),
                            allowDemoLesson = allowDemoLesson && current.isOwnGroup,
                        )
                        ScheduleTools(
                            ScheduleToolsState(mode, current.selectedDate, LocalDate.now()),
                            onIntent = viewModel::onIntent,
                            modifier = Modifier.align(Alignment.BottomEnd)
                                .padding(start = 26.dp, end = spacing.s600, bottom = 102.dp)
                        )
                    }
                }
            }
        }
    }
    ScheduleEffectHandler(
        viewModel.effects,
        state,
        viewModel::onIntent,
        onAddNote,
        onOpenTeacher,
        onOpenNote
    )
}
