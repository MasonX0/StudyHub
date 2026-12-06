package ru.sdevo09.schedule.presentation.component.lessonteacherrow

import androidx.compose.foundation.layout.*

internal data class LessonTeacherRowState(val teacher: String, val room: String, val subgroup: Int)

internal data class LessonTeacherRowDisplay(val context: String, val name: String)
