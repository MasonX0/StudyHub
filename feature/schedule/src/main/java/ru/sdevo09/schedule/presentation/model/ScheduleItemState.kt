package ru.sdevo09.schedule.presentation.model

sealed interface ScheduleItemState {

    data object Loading : ScheduleItemState
    data class Error(val isOwnGroup: Boolean) : ScheduleItemState
    data class ScheduleContent (
        val groupId:String,
        val title:String,
        val schedule: List<ScheduleItemUiState>,
        val selectedLessonId: String? = null,
        val lessonDetails: LessonDetailsState? = null,
        val query: String = "",
        val selectedDate: java.time.LocalDate? = null,
        val selectedDay: java.time.DayOfWeek? = null,
        val isOwnGroup: Boolean = true,
        val changeSummaries: List<String> = emptyList(),
        val changesById: Map<String, String> = emptyMap(),
        val demoActiveLessonId: String? = null,
        val activeLessonId: String? = null,
    ) : ScheduleItemState
}