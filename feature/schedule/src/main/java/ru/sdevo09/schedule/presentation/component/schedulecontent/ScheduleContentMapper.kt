package ru.sdevo09.schedule.presentation.component
import android.content.res.Resources
import ru.sdevo09.design_system.R as StudyLocale

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import ru.sdevo09.design_system.component.molecule.search.SearchFieldState
import ru.sdevo09.schedule.presentation.model.ScheduleItemState
import ru.sdevo09.schedule.presentation.viewmodel.ScheduleIntent

internal data class ScheduleDisplayState(
    val title: String,
    val week: String?,
    val search: SearchFieldState,
    val findGroup: ScheduleIntent.FindGroup?,
    val showOwnGroup: Boolean,
    val emptyMessage: String?,
    val days: List<ScheduleDayState>,
)

internal fun ScheduleItemState.ScheduleContent.toDisplayState(localized: Resources,
    today: LocalDate = LocalDate.now(),
): ScheduleDisplayState {
    val query = query.trim()
    val cards = schedule.groupBy { lesson ->
        if (lesson.subgroupNumber > 0 && LessonType.fromLabel(lesson.type) == LessonType.Lab) {
            listOf(lesson.dayOfWeek, lesson.weekNumber, lesson.time, lesson.discipline, lesson.type)
        } else listOf(lesson.id)
    }.values.asSequence().filter { lessons ->
        (selectedDay == null || lessons.first().dayOfWeek == selectedDay) && lessons.any { lesson ->
            listOf(lesson.discipline, lesson.lector, lesson.location).any { it.contains(query, ignoreCase = true) }
        }
    }.map { lessons ->
        val lesson = lessons.first()
        lesson.dayOfWeek to LessonCardState(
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
    }.toList()
    val anchor = selectedDate ?: today
    val locale = localized.configuration.locales[0] ?: Locale.getDefault()
    val format = DateTimeFormatter.ofPattern("EEEE, d MMMM", locale)
    val days = cards.groupBy({ it.first }, { it.second }).toSortedMap().map { (day, lessons) ->
        val date = anchor.plusDays((day.value - anchor.dayOfWeek.value).toLong())
        val count = lessons.size
        ScheduleDayState(date, date.format(format).replaceFirstChar { it.titlecase(locale) },
            localized.getQuantityString(StudyLocale.plurals.studyhub_common_lesson_count, count, count), lessons.any { it.isActive }, lessons)
    }
    return ScheduleDisplayState(
        title = title,
        week = schedule.firstOrNull()?.let { localized.getString(StudyLocale.string.studyhub_common_week, it.weekNumber) },
        search = SearchFieldState(this.query, localized.getString(StudyLocale.string.studyhub_common_search_lessons)),
        findGroup = query.takeIf { it.isNotEmpty() }?.let { ScheduleIntent.FindGroup(it) },
        showOwnGroup = !isOwnGroup,
        emptyMessage = if (cards.isNotEmpty()) null else if (query.isEmpty()) localized.getString(StudyLocale.string.studyhub_common_no_lessons) else localized.getString(StudyLocale.string.studyhub_common_no_results),
        days = days,
    )
}
