package ru.sdevo09.schedule.data.repository

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import ru.sdevo09.schedule.data.dto.LessonPreviewDto
import ru.sdevo09.schedule.domain.model.CheckedIn
import ru.sdevo09.schedule.domain.model.NoteType
import ru.sdevo09.schedule.domain.model.ScheduleItem

internal fun LessonPreviewDto.toDomain() = ScheduleItem(
    id, discipline, DayOfWeek.valueOf(dayOfWeek), time, weekNumber, type, subgroupNumber, lector, location,
    checkedIn?.let(CheckedIn::valueOf), noteType?.let(NoteType::valueOf),
    date?.let(LocalDate::parse), startsAt?.let(LocalTime::parse), endsAt?.let(LocalTime::parse),
)
