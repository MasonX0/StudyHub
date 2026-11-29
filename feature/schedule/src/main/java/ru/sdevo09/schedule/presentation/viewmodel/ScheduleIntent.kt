package ru.sdevo09.schedule.presentation.viewmodel

import java.time.DayOfWeek

sealed interface ScheduleIntent {
    data object CycleDemoActiveLesson : ScheduleIntent
    data object ShowChanges : ScheduleIntent
    data class OpenLessonNote(val noteId: String) : ScheduleIntent
    data class OpenTeacher(val name: String) : ScheduleIntent
    data object ToggleTools : ScheduleIntent
    data object ShowSearch : ScheduleIntent
    data object ShowDates : ScheduleIntent
    data class SelectDate(val date: java.time.LocalDate) : ScheduleIntent
    data object Retry : ScheduleIntent
    data class Search(val query: String) : ScheduleIntent
    data class FindGroup(val groupName: String) : ScheduleIntent
    data object OwnGroup : ScheduleIntent
    data class SelectDay(val day: DayOfWeek?) : ScheduleIntent
    data class OpenLesson(val id: String) : ScheduleIntent
    data class CheckInDemo(val id: String) : ScheduleIntent
    data class RetryLesson(val id: String) : ScheduleIntent
    data class AddNote(val id: String) : ScheduleIntent
    data object CloseLesson : ScheduleIntent
}
