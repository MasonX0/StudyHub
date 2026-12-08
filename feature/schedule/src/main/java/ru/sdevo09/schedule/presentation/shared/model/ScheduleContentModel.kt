// Назначение: Модель состояния ScheduleContentModel для расписания.
package ru.sdevo09.schedule.presentation.shared.model

import java.time.LocalDate
import ru.sdevo09.design_system.component.molecule.search.SearchFieldState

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
