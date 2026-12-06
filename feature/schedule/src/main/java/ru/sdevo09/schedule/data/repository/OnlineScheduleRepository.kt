package ru.sdevo09.schedule.data.repository

import java.time.LocalDate
import ru.sdevo09.schedule.data.api.ScheduleApi
import ru.sdevo09.schedule.domain.model.LessonDetails
import ru.sdevo09.schedule.domain.model.Schedule
import ru.sdevo09.schedule.domain.model.ScheduleChange
import ru.sdevo09.schedule.domain.repository.ScheduleRepository

/** Сетевая реализация контракта [ScheduleRepository]. */
class OnlineScheduleRepository(private val api: ScheduleApi) : ScheduleRepository {
    override suspend fun searchGroups(query: String) = api.searchGroups(query)

    override suspend fun getSchedule(userId: String, date: LocalDate?): Schedule {
        val result = api.getSchedule(userId, date?.toString())
        return Schedule(
            result.groupId, result.title, result.lessons.map { it.toDomain() },
            result.changes.map { ScheduleChange(it.id, it.lessonId, it.changedAt, it.summary) },
            weekNumber = result.weekNumber ?: result.lessons.firstOrNull()?.weekNumber,
        )
    }

    override suspend fun getGroupSchedule(groupName: String, date: LocalDate?): Schedule {
        val result = api.getGroupSchedule(groupName, date?.toString())
        return Schedule(
            result.groupId, result.title, result.lessons.map { it.toDomain() },
            result.changes.map { ScheduleChange(it.id, it.lessonId, it.changedAt, it.summary) },
            weekNumber = result.weekNumber ?: result.lessons.firstOrNull()?.weekNumber,
        )
    }

    override suspend fun getLessonDetails(lessonId: String): LessonDetails =
        api.getLesson(lessonId).toDomain()
}
