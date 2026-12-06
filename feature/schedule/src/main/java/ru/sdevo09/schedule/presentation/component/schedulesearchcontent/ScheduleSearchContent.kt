package ru.sdevo09.schedule.presentation.component.schedulesearchcontent

import ru.sdevo09.schedule.presentation.model.GroupSearchStatus
import ru.sdevo09.design_system.R as StudyLocale
import androidx.compose.ui.platform.LocalContext
import ru.sdevo09.design_system.R as StudyStrings
import androidx.compose.ui.res.stringResource

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ru.sdevo09.design_system.AshinaTheme
import ru.sdevo09.design_system.component.atom.button.PrimaryButton
import ru.sdevo09.design_system.component.atom.button.PrimaryButtonState
import ru.sdevo09.design_system.component.molecule.search.NoResults
import ru.sdevo09.design_system.component.molecule.search.SearchField
import ru.sdevo09.design_system.component.molecule.search.SearchFieldIntent
import ru.sdevo09.schedule.presentation.component.lessoncard.LessonCard
import ru.sdevo09.schedule.presentation.component.lessoncard.LessonCardIntent
import ru.sdevo09.schedule.presentation.component.schedulecontent.ScheduleDisplayState
import ru.sdevo09.schedule.presentation.viewmodel.ScheduleIntent

@Composable
internal fun ScheduleSearchContent(state: ScheduleDisplayState, onIntent: (ScheduleIntent) -> Unit,
                                   modifier: Modifier = Modifier) {
    val display = state.toSearchDisplay(LocalContext.current.resources)
    val spacing = AshinaTheme.spacing
    LazyColumn(modifier, contentPadding = PaddingValues(start = spacing.s500, end = spacing.s500, top = 10.dp),
        verticalArrangement = Arrangement.spacedBy(spacing.s500)) {
        item {
            SearchField(display.field, autoFocus = true, onIntent = { intent ->
                when (intent) {
                    is SearchFieldIntent.Change -> onIntent(ScheduleIntent.Tools.Search(intent.query))
                    SearchFieldIntent.Submit -> display.submit?.let(onIntent)
                    SearchFieldIntent.Close -> onIntent(ScheduleIntent.Tools.ToggleTools)
                }
            }, modifier = Modifier.fillMaxWidth().padding(end = spacing.s400))
        }
        items(display.groups) { name ->
            PrimaryButton(PrimaryButtonState(name),
                { onIntent(ScheduleIntent.Tools.FindGroup(name)) }, Modifier.fillMaxWidth())
        }
        if (display.status == GroupSearchStatus.Loading) item {
            androidx.compose.material3.LinearProgressIndicator(Modifier.fillMaxWidth())
        }
        if (display.status == GroupSearchStatus.Failed) item {
            PrimaryButton(PrimaryButtonState(stringResource(ru.sdevo09.schedule.R.string.schedule_retry_group_search)),
                { onIntent(ScheduleIntent.Tools.Search(display.field.query)) }, Modifier.fillMaxWidth())
        }
        if (display.showEmpty) item {
            NoResults(stringResource(StudyStrings.string.studyhub_common_no_results), stringResource(StudyLocale.string.studyhub_common_schedule_search_help))
        }
        items(display.lessons, key = { it.id }) { lesson ->
            LessonCard(lesson, onIntent = { intent ->
                when (intent) {
                    is LessonCardIntent.CheckIn -> onIntent(ScheduleIntent.Lesson.CheckInDemo(intent.lessonId))
                    is LessonCardIntent.Open -> onIntent(ScheduleIntent.Lesson.OpenLesson(intent.lessonId))
                }
            })
        }
        display.submit?.let { action ->
            item { PrimaryButton(PrimaryButtonState(stringResource(StudyLocale.string.studyhub_common_find_group)), { onIntent(action) }, Modifier.fillMaxWidth()) }
        }
    }
}
