// Назначение: Навигация и однократные действия основного расписания.
package ru.sdevo09.schedule.presentation.screen.schedule.model

sealed interface ScheduleEffect {
    data object NavigateToSearch : ScheduleEffect
    data class ShowChanges(val summaries: List<String>) : ScheduleEffect
    data class OpenLessonNote(val noteId: String) : ScheduleEffect
    data class OpenTeacher(val name: String) : ScheduleEffect
    data class ShowLessonDetails(val lessonId: String) : ScheduleEffect
    data object DismissLessonDetails : ScheduleEffect
    data class OpenNoteEditor(val lessonId: String?) : ScheduleEffect
}
