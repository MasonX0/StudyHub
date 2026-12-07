// Назначение: Хранит запрос поиска и отменяет устаревшие обращения к справочнику групп.
package ru.sdevo09.schedule.presentation.screen.schedulesearch.model

import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import ru.sdevo09.schedule.presentation.shared.model.GroupSearchStatus
import ru.sdevo09.schedule.presentation.shared.model.ScheduleIntent

data class ScheduleSearchState(val query: String, val groups: List<String> = emptyList(),
    val status: GroupSearchStatus = GroupSearchStatus.Idle)

sealed interface ScheduleSearchEffect {
    data object Back : ScheduleSearchEffect
    data class Select(val action: ScheduleIntent) : ScheduleSearchEffect
}
