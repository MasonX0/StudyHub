// Назначение: Компонент интерфейса ScheduleLessons для расписания.
package ru.sdevo09.schedule.presentation.shared.model

/** Группирует пары по дням. Лабораторные одной дисциплины с общими неделей и временем объединяет по подгруппам. */
class ScheduleLessons(val entries: List<ScheduleItemUiState>) {
    val byDay = entries.groupBy { it.dayOfWeek }.toSortedMap().mapValues { (_, lessons) ->
        lessons.groupBy { lesson ->
            if (lesson.subgroupNumber > 0 && LessonType.fromLabel(lesson.type) == LessonType.Lab) {
                listOf(lesson.weekNumber, lesson.time, lesson.discipline, lesson.type)
            } else listOf(lesson.id)
        }.values.toList()
    }
}
