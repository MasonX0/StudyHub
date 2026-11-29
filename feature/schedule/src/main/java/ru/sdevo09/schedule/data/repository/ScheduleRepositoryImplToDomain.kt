package ru.sdevo09.schedule.data.repository

import ru.sdevo09.schedule.data.dto.LessonDetailsDto
import ru.sdevo09.schedule.domain.model.LessonDetails
import ru.sdevo09.schedule.domain.model.LessonSubgroup

internal fun LessonDetailsDto.toDomain() = LessonDetails(
    id,
    subgroups.map { LessonSubgroup(it.id, it.number, it.teacher, it.room) },
)
