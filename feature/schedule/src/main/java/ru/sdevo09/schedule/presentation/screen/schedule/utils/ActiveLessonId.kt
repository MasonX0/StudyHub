// Назначение: Компонент интерфейса ActiveLessonId для расписания.
package ru.sdevo09.schedule.presentation.screen.schedule.utils

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import ru.sdevo09.schedule.presentation.shared.model.ScheduleItemUiState

private val LessonClockPattern = Regex("\\d{2}:\\d{2}")

internal fun List<ScheduleItemUiState>.activeLessonId(
    now: LocalDateTime,
    selectedDate: LocalDate? = null,
): String? {
    val highlightUntil = now.plusDays(1)
    return asSequence().mapNotNull { lesson ->
        val times = LessonClockPattern.findAll(lesson.time).map { it.value }.toList()
        val start = lesson.startsAt ?: times.firstOrNull()?.let { runCatching { LocalTime.parse(it) }.getOrNull() }
        val end = lesson.endsAt ?: times.getOrNull(1)?.let { runCatching { LocalTime.parse(it) }.getOrNull() }
        if (start == null || end == null || !start.isBefore(end)) return@mapNotNull null
        val day = lesson.date ?: selectedDate ?: now.toLocalDate().plusDays(
            (lesson.dayOfWeek.value - now.dayOfWeek.value).toLong(),
        )
        if (day.dayOfWeek != lesson.dayOfWeek) return@mapNotNull null
        val startsAt = day.atTime(start)
        val endsAt = day.atTime(end)
        Triple(lesson.id, startsAt, endsAt).takeIf { now < endsAt && startsAt <= highlightUntil }
    }.minWithOrNull(compareBy<Triple<String, LocalDateTime, LocalDateTime>>(
        { it.second.isAfter(now) },
        { if (it.second.isAfter(now)) it.second else it.third },
    ))?.first
}
