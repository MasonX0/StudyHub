package ru.sdevo09.schedule.presentation.component.schedulesearchcontent

import ru.sdevo09.schedule.presentation.model.GroupSearchStatus

import ru.sdevo09.design_system.component.molecule.search.SearchFieldState
import ru.sdevo09.schedule.presentation.component.lessoncard.LessonCardState
import ru.sdevo09.schedule.presentation.viewmodel.ScheduleIntent


/** Holds the search field and the matching groups and lessons. */
internal data class ScheduleSearchDisplay(
    val field: SearchFieldState,
    val showEmpty: Boolean,
    val groups: List<String>,
    val status: GroupSearchStatus,
    val submit: ScheduleIntent.Tools.FindGroup?,
    val lessons: List<LessonCardState>,
)
