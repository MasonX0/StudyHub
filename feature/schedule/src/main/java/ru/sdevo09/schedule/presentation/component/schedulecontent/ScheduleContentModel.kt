package ru.sdevo09.schedule.presentation.component

import java.time.LocalDate

internal data class ScheduleDayState(
    val date: LocalDate,
    val heading: String,
    val count: String,
    val active: Boolean,
    val lessons: List<LessonCardState>,
)
