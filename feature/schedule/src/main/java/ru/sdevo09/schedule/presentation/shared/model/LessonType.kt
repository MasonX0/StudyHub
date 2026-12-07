// Назначение: Модель состояния LessonType для расписания.
package ru.sdevo09.schedule.presentation.shared.model

/** Classifies lessons for timetable presentation. */
internal enum class LessonType {
    Lecture, Practice, Lab, Conference;

    companion object {
        fun fromLabel(label: String): LessonType = when {
            label.contains("практик", ignoreCase = true) -> Practice
            label.contains("лаборатор", ignoreCase = true) -> Lab
            label.contains("конференц", ignoreCase = true) -> Conference
            else -> Lecture
        }
    }
}
