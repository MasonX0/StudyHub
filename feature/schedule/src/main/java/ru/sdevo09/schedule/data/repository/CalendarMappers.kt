package ru.sdevo09.schedule.data.repository

import java.time.LocalDate
import ru.sdevo09.schedule.data.api.Entry
import ru.sdevo09.schedule.data.dto.LessonPreviewDto

internal val Entry.teacher get() = listOfNotNull(surname, name, middleName).joinToString(" ")
internal fun Entry.preview(weekNumber: Int): LessonPreviewDto {
    val day = LocalDate.parse(date)
    val type = when (lessonType) {
        "LESSON" -> "Лекция"
        "PRACTICE" -> "Практика"
        "LABORATORY" -> "Лабораторная"
        "EXAM" -> "Экзамен"
        "CONFERENCE" -> "Конференция"
        else -> lessonType
    }
    return LessonPreviewDto(id.toString(), subject, day.dayOfWeek.name, start.take(5) + " - " + end.take(5),
        weekNumber.toString(), type, subgroup ?: 0, teacher, room.orEmpty(),
        date = date, startsAt = start, endsAt = end)
}
