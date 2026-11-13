package ru.sdevo09.schedule.presentation.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import ru.sdevo09.schedule.domain.model.ScheduleItem
import ru.sdevo09.schedule.domain.repository.ScheduleRepository
import ru.sdevo09.schedule.presentation.model.ScheduleItemState
import ru.sdevo09.schedule.presentation.model.ScheduleItemUiState

data class ScheduleViewModel (
    private val scheduleRepository: ScheduleRepository
): ViewModel() {
    private val _schedule = MutableStateFlow<ScheduleItemState>(ScheduleItemState.Loading)
    val schedule : StateFlow<ScheduleItemState> = _schedule.asStateFlow()

    fun loadSchedule(groupId:String){
        val domainSchedule = scheduleRepository.getSchedule(groupId)
        val uiSchedule= domainSchedule.schedule.map{ it -> it.toUiModel()
        }
        _schedule.value = ScheduleItemState.ScheduleContent(
            groupId = domainSchedule.groupId,
            title = domainSchedule.title,
            schedule = uiSchedule
            )
    }
    fun getScheduleItemById(id:String): ScheduleItem {
        return getScheduleItemById(id)
    }

    // Маппер: из домена в UI
    fun ScheduleItem.toUiModel(): ScheduleItemUiState {
        return ScheduleItemUiState(
            id = this.id,
            discipline = this.discipline,
            dayOfWeek = this.dayOfWeek,
            time = this.time,
            weekNumber = this.weekNumber,
            type = this.type, // Пока String, потом поменяешь на Enum
            subgroupNumber = this.subgroupNumber,
            lector = this.lector,
            location = this.location,
            checkedIn = this.checkedIn,
            noteType = this.noteType,
            isFocused = false // По умолчанию фокуса нет
        )
    }
}