package ru.sdevo09.schedule.domain.repository

import java.time.LocalDate
import ru.sdevo09.schedule.domain.model.LessonDetails
import ru.sdevo09.schedule.domain.model.Schedule

/** Контракт доступа к данным: расписание групп и сведения о занятиях. */
interface ScheduleRepository {
    /** Ищет группы по части названия или точному идентификатору. */
    suspend fun searchGroups(query: String): List<String>

    suspend fun getSchedule(userId: String, date: LocalDate? = null): Schedule
    /** При [date] = null возвращает текущую неделю, иначе — расписание на выбранный день. */
    suspend fun getGroupSchedule(groupName: String, date: LocalDate? = null): Schedule
    suspend fun getLessonDetails(lessonId: String): LessonDetails
}
