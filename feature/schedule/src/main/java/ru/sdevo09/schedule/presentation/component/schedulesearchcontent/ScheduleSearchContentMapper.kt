package ru.sdevo09.schedule.presentation.component.schedulesearchcontent
import android.content.res.Resources
import ru.sdevo09.design_system.R as StudyLocale

import ru.sdevo09.design_system.component.molecule.search.SearchFieldState
import ru.sdevo09.schedule.presentation.component.LessonCardState
import ru.sdevo09.schedule.presentation.component.ScheduleDisplayState
import ru.sdevo09.schedule.presentation.viewmodel.ScheduleIntent

internal data class ScheduleSearchDisplay(
    val field: SearchFieldState,
    val empty: Boolean,
    val submit: ScheduleIntent.FindGroup?,
    val lessons: List<LessonCardState>,
)

internal fun ScheduleDisplayState.toSearchDisplay(localized: Resources): ScheduleSearchDisplay {
    val lessons = if (search.query.isBlank()) emptyList() else days.flatMap { it.lessons }
    return ScheduleSearchDisplay(
        search.copy(hint = localized.getString(StudyLocale.string.studyhub_common_search_group_hint), showClose = true),
        lessons.isEmpty(),
        findGroup,
        lessons,
    )
}
