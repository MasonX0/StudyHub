// Назначение: Компонент интерфейса ScheduleHeader для расписания.
package ru.sdevo09.schedule.presentation.shared.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import ru.sdevo09.design_system.AshinaTheme
import ru.sdevo09.design_system.R as StudyLocale
import ru.sdevo09.design_system.component.atom.button.PrimaryButton
import ru.sdevo09.design_system.component.atom.button.PrimaryButtonState
import ru.sdevo09.design_system.component.molecule.search.SearchField
import ru.sdevo09.design_system.component.molecule.search.SearchFieldIntent
import ru.sdevo09.schedule.presentation.shared.components.fields.schedulegroupheader.ScheduleGroupHeader
import ru.sdevo09.schedule.presentation.shared.components.fields.weekbadge.WeekBadge
import ru.sdevo09.schedule.presentation.shared.model.ScheduleDisplayState
import ru.sdevo09.schedule.presentation.shared.model.ScheduleIntent
import ru.sdevo09.schedule.presentation.shared.utils.toSearchDisplay

@Composable
internal fun ScheduleHeader(state: ScheduleDisplayState, searching: Boolean, allowDemoLesson: Boolean, onIntent: (ScheduleIntent) -> Unit) {
    val spacing = AshinaTheme.spacing
    Column(Modifier.fillMaxWidth().padding(horizontal = spacing.s500).padding(top = if (searching) 10.dp else spacing.s500)) {
        if (searching) {
            val display = state.toSearchDisplay(LocalContext.current.resources)
            SearchField(display.field, autoFocus = true, onIntent = { intent ->
                when (intent) {
                    is SearchFieldIntent.Change -> onIntent(ScheduleIntent.Tools.Search(intent.query))
                    SearchFieldIntent.Submit -> display.submit?.let(onIntent)
                    SearchFieldIntent.Close -> onIntent(ScheduleIntent.Tools.ToggleTools)
                }
            }, modifier = Modifier.fillMaxWidth().padding(end = spacing.s400))
        } else {
            ScheduleGroupHeader(
                state.title,
                showChanges = false,
                onChanges = { onIntent(ScheduleIntent.Tools.ShowChanges) },
                onDemoLesson = { onIntent(ScheduleIntent.Calendar.CycleDemoActiveLesson) }.takeIf { allowDemoLesson },
            )
            state.week?.let { WeekBadge(it) }
            if (state.showOwnGroup) {
                PrimaryButton(
                    PrimaryButtonState(stringResource(StudyLocale.string.studyhub_ui_own_group)),
                    onIntent = { onIntent(ScheduleIntent.Tools.OpenOwnGroup) },
                    modifier = Modifier.fillMaxWidth().padding(vertical = spacing.s300),
                )
            }
        }
    }
}
