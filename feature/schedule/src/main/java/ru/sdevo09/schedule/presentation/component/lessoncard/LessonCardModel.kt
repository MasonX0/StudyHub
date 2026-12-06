package ru.sdevo09.schedule.presentation.component.lessoncard

import androidx.compose.ui.unit.Dp

import ru.sdevo09.schedule.presentation.model.LessonType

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

internal data class LessonCardDisplayState(
    val id: String,
    val number: String?,
    val time: String,
    val title: String,
    val teacher: String?,
    val headerRooms: List<String>,
    val subgroups: List<LessonCardSubgroup>,
    val label: String,
    val accent: Color,
    val timeBackground: Color,
    val timeSectionBorderColor: Color,
    val roomBackground: Color,
    val outline: Color,
    val shadowElevation: Dp,
    val cardBackground: Color,
)
