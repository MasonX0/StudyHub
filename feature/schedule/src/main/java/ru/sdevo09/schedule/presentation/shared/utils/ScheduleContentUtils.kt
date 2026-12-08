// Назначение: Преобразование данных для интерфейса ScheduleContentUtils для расписания.
package ru.sdevo09.schedule.presentation.shared.utils

import android.content.res.Resources
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import ru.sdevo09.design_system.R as StudyLocale
import ru.sdevo09.design_system.component.molecule.search.SearchFieldState
import ru.sdevo09.schedule.presentation.shared.model.LessonCardState
import ru.sdevo09.schedule.presentation.shared.model.LessonCardSubgroup
import ru.sdevo09.schedule.presentation.shared.model.LessonType
import ru.sdevo09.schedule.presentation.shared.model.ScheduleDayState
import ru.sdevo09.schedule.presentation.shared.model.ScheduleDisplayState
import ru.sdevo09.schedule.presentation.shared.model.ScheduleIntent
import ru.sdevo09.schedule.presentation.shared.model.ScheduleItemState

internal fun ScheduleItemState.ScheduleContent.toDisplayState(localized: Resources,
    today: LocalDate = LocalDate.now(),
): ScheduleDisplayState {
    val query = query.trim()
    val anchor = selectedDate ?: today
    val locale = localized.configuration.locales[0] ?: Locale.getDefault()
    val format = DateTimeFormatter.ofPattern("EEEE, d MMMM", locale)
    val days = lessons.byDay.mapNotNull { (day, groups) ->
        if (selectedDay != null && day != selectedDay) return@mapNotNull null
        val lessons = groups.filter { group ->
            query.isEmpty() || group.any { lesson ->
                listOf(lesson.discipline, lesson.lector, lesson.location).any { it.contains(query, ignoreCase = true) }
            }
        }.map { lessons ->
            val lesson = lessons.first()
            LessonCardState(
                id = lesson.id,
                type = LessonType.fromLabel(lesson.type),
                isActive = lessons.any { it.id == activeLessonId },
                lessonNumber = lesson.type.substringBefore(' ').takeIf { it.isNotBlank() && it.all(Char::isDigit) },
                time = lesson.time,
                title = lesson.discipline,
                teacher = lesson.lector,
                rooms = lessons.map { it.location },
                subgroups = lessons.filter { it.subgroupNumber > 0 }.map {
                    LessonCardSubgroup(it.subgroupNumber, it.lector, it.location)
                },
                hasNote = lessons.any { it.noteType != null },
                checkedIn = if (isOwnGroup) lessons.firstNotNullOfOrNull { it.checkedIn } else null,
                label = lesson.type.dropWhile { it.isDigit() }.trim().replaceFirstChar { it.uppercase() },
            )
        }
        if (lessons.isEmpty()) return@mapNotNull null
        val date = anchor.plusDays((day.value - anchor.dayOfWeek.value).toLong())
        val count = lessons.size
        ScheduleDayState(date, date.format(format).replaceFirstChar { it.titlecase(locale) },
            localized.getQuantityString(StudyLocale.plurals.studyhub_common_lesson_count, count, count), lessons.any { it.isActive }, lessons)
    }
    return ScheduleDisplayState(
        title = title,
        week = weekNumber?.let { localized.getString(StudyLocale.string.studyhub_common_week, it) },
        search = SearchFieldState(this.query, localized.getString(StudyLocale.string.studyhub_common_search_lessons)),
        groupSearchStatus = groupSearchStatus,
        groupSuggestions = groupSuggestions,
        findGroup = query.takeIf { it.isNotEmpty() }?.let { ScheduleIntent.Tools.FindGroup(it) },
        showOwnGroup = !isOwnGroup,
        emptyMessage = if (days.isNotEmpty()) null else if (query.isEmpty()) localized.getString(StudyLocale.string.studyhub_common_no_lessons) else localized.getString(StudyLocale.string.studyhub_common_no_results),
        days = days,
    )
}
