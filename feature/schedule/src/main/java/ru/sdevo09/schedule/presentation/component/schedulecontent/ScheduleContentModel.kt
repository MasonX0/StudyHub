package ru.sdevo09.schedule.presentation.component.schedulecontent

import ru.sdevo09.schedule.presentation.model.GroupSearchStatus
import ru.sdevo09.design_system.component.molecule.search.SearchFieldState
import ru.sdevo09.schedule.presentation.viewmodel.ScheduleIntent

import ru.sdevo09.schedule.presentation.component.lessoncard.LessonCardState

import java.time.LocalDate

internal data class ScheduleDayState(
    val date: LocalDate,
    val heading: String,
    val count: String,
    val active: Boolean,
    val lessons: List<LessonCardState>,
)

internal data class ScheduleDisplayState(
    val title: String,
    val week: String?,
    val search: SearchFieldState,
    val groupSearchStatus: GroupSearchStatus,
    val groupSuggestions: List<String>,
    val findGroup: ScheduleIntent.Tools.FindGroup?,
    val showOwnGroup: Boolean,
    val emptyMessage: String?,
    val days: List<ScheduleDayState>,
)
