// Назначение: Модель состояния ScheduleSearchContentModel для расписания.
package ru.sdevo09.schedule.presentation.shared.model

import ru.sdevo09.design_system.component.molecule.search.SearchFieldState

/** Holds the search field and the matching groups and lessons. */
internal data class ScheduleSearchDisplay(
    val field: SearchFieldState,
    val showEmpty: Boolean,
    val groups: List<String>,
    val status: GroupSearchStatus,
    val submit: ScheduleIntent.Tools.FindGroup?,
    val lessons: List<LessonCardState>,
)
