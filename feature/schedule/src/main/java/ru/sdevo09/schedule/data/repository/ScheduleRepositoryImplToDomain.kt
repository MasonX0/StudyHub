package ru.sdevo09.schedule.data.repository

import ru.sdevo09.schedule.domain.model.Schedule
import ru.sdevo09.schedule.domain.model.ScheduleChange
import ru.sdevo09.schedule.data.dto.ScheduleDto

import ru.sdevo09.schedule.data.dto.LessonDetailsDto
import ru.sdevo09.schedule.domain.model.LessonDetails
import ru.sdevo09.schedule.domain.model.LessonSubgroup

internal fun LessonDetailsDto.toDomain() = LessonDetails(
    id,
    subgroups.map { LessonSubgroup(it.id, it.number, it.teacher, it.room) },
)

internal fun ScheduleDto.toDomain() = Schedule(
        groupId, title, lessons.map { it.toDomain() },
        changes.map { ScheduleChange(it.id, it.lessonId, it.changedAt, it.summary) },
        weekNumber = weekNumber ?: lessons.firstOrNull()?.weekNumber,
    )
