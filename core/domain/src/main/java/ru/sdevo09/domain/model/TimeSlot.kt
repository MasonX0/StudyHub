package ru.sdevo09.domain.model.schedule

import java.time.DayOfWeek
import java.time.LocalTime

data class TimeSlot(
    val id: String,
    val startTime: LocalTime,
    val endTime: LocalTime,
    val weekNumber: Int,
    val dayOfWeek: DayOfWeek
)
