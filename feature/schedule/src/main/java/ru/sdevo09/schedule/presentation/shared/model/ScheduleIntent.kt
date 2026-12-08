// Назначение: Действия пользователя ScheduleIntent для расписания.
package ru.sdevo09.schedule.presentation.shared.model

import java.time.DayOfWeek

/** Действия пользователя: расписание групп и сведения о занятиях. */
sealed interface ScheduleIntent {

    /** Handles calendar selection and refresh. */
    sealed interface Calendar : ScheduleIntent {
        data object CycleDemoActiveLesson : Calendar
        data class SelectDate(val date: java.time.LocalDate) : Calendar
        data class SelectDay(val day: DayOfWeek?) : Calendar
        data object Retry : Calendar
    }

    /** Handles schedule filters and tools. */
    sealed interface Tools : ScheduleIntent {
        data object ToggleTools : Tools
        data object ShowSearch : Tools
        data object ShowDates : Tools
        data object CreateNote : Tools
        data object ShowChanges : Tools
        data class Search(val query: String) : Tools
        data class FindGroup(val groupName: String) : Tools
        data object OpenOwnGroup : Tools
    }

    /** Handles lesson details. */
    sealed interface Lesson : ScheduleIntent {
        data class OpenLessonNote(val noteId: String) : Lesson
        data class OpenTeacher(val name: String) : Lesson
        data class OpenLesson(val id: String) : Lesson
        data class CheckInDemo(val id: String) : Lesson
        data class RetryLesson(val id: String) : Lesson
        data class AddNote(val id: String) : Lesson
        data object CloseLesson : Lesson
    }
}
