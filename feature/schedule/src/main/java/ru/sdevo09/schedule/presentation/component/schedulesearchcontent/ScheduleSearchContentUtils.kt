package ru.sdevo09.schedule.presentation.component.schedulesearchcontent

import ru.sdevo09.schedule.presentation.model.GroupSearchStatus
import android.content.res.Resources
import ru.sdevo09.design_system.R as StudyLocale

import ru.sdevo09.schedule.presentation.component.schedulecontent.ScheduleDisplayState

internal fun ScheduleDisplayState.toSearchDisplay(localized: Resources): ScheduleSearchDisplay {
    val lessons = if (search.query.isBlank()) emptyList() else days.flatMap { it.lessons }
    return ScheduleSearchDisplay(
        search.copy(hint = localized.getString(StudyLocale.string.studyhub_common_search_group_hint), showClose = true),
        groupSearchStatus == GroupSearchStatus.Complete && groupSuggestions.isEmpty() && lessons.isEmpty(),
        groupSuggestions,
        groupSearchStatus,
        findGroup,
        lessons,
    )
}
