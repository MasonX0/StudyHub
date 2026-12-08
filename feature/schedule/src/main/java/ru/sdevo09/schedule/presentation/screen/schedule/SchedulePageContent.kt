// Назначение: Компонент интерфейса SchedulePageContent для расписания.
package ru.sdevo09.schedule.presentation.screen.schedule

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import java.time.LocalDate
import ru.sdevo09.design_system.AshinaTheme
import ru.sdevo09.design_system.R as StudyStrings
import ru.sdevo09.design_system.component.atom.button.PrimaryButton
import ru.sdevo09.design_system.component.atom.button.PrimaryButtonState
import ru.sdevo09.schedule.R as FeatureStrings
import ru.sdevo09.schedule.presentation.screen.schedule.model.ScheduleToolsState
import ru.sdevo09.schedule.presentation.screen.schedulesearch.components.schedulesearchcontent.ScheduleSearchContent
import ru.sdevo09.schedule.presentation.shared.components.ScheduleLoadingList
import ru.sdevo09.schedule.presentation.shared.model.ScheduleDisplayState
import ru.sdevo09.schedule.presentation.shared.model.ScheduleIntent
import ru.sdevo09.schedule.presentation.shared.model.ScheduleItemState
import ru.sdevo09.schedule.presentation.shared.model.ScheduleToolsMode

@Composable
internal fun SchedulePageContent(current: ScheduleItemState, display: ScheduleDisplayState?, search: Boolean, mode: ScheduleToolsMode, onIntent: (ScheduleIntent) -> Unit) {
    val spacing = AshinaTheme.spacing
    when (current) {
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
                        onIntent = { onIntent(ScheduleIntent.Calendar.Retry) },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    if (!current.isOwnGroup) {
                        PrimaryButton(
                            PrimaryButtonState(stringResource(FeatureStrings.string.schedule_own_group)),
                            onIntent = { onIntent(ScheduleIntent.Tools.OpenOwnGroup) },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
        is ScheduleItemState.ScheduleContent -> {
            requireNotNull(display)
            if (search) {
                ScheduleSearchContent(display, onIntent, Modifier.fillMaxSize())
            } else {
                Box(Modifier.fillMaxSize()) {
                    ScheduleContent(
                        display,
                        onIntent = onIntent,
                        modifier = Modifier.fillMaxSize(),
                    )
                    ScheduleTools(
                        ScheduleToolsState(mode, current.selectedDate, LocalDate.now()),
                        onIntent = onIntent,
                        modifier = Modifier.align(Alignment.BottomEnd)
                            .padding(start = 26.dp, end = spacing.s600, bottom = 102.dp)
                    )
                }
            }
        }
    }
}
