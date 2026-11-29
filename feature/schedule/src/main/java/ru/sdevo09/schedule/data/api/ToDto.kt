package ru.sdevo09.schedule.data.api

import ru.sdevo09.schedule.data.dto.LessonPreviewDto
import ru.sdevo09.schedule.domain.model.ScheduleItem

internal fun ScheduleItem.toDto() = LessonPreviewDto(
    id, discipline, dayOfWeek.name, time, weekNumber, type, subgroupNumber, lector, location,
    checkedIn?.name, noteType?.name,
)
