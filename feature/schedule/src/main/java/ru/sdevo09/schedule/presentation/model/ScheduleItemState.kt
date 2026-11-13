package ru.sdevo09.schedule.presentation.model

sealed interface ScheduleItemState {

    data object Loading : ScheduleItemState
    data object Error : ScheduleItemState
    data class ScheduleContent (
        val groupId:String,
        val title:String,
        val schedule: List<ScheduleItemUiState>
    ) : ScheduleItemState
}