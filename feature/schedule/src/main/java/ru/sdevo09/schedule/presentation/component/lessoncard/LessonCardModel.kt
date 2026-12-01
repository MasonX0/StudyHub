package ru.sdevo09.schedule.presentation.component

import androidx.compose.ui.graphics.Color


internal data class LessonCardState(
    val id: String,
    val type: LessonType,
    val isActive: Boolean,
    val lessonNumber: String?,
    val time: String,
    val title: String,
    val teacher: String,
    val rooms: List<String>,
    val subgroups: List<LessonCardSubgroup>,
    val label: String,
    val hasNote: Boolean = false,
    val checkedIn: ru.sdevo09.schedule.domain.model.CheckedIn? = null,
)
internal data class LessonAppearance(val accent: Color, val tint: Color)

internal data class LessonCardSubgroup(val number: Int, val teacher: String, val room: String)

internal sealed interface LessonCardIntent {
    data class CheckIn(val lessonId: String) : LessonCardIntent
    data class Open(val lessonId: String) : LessonCardIntent
}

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
