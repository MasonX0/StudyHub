package ru.sdevo09.schedule.data.repository

import java.time.DayOfWeek
import java.time.LocalDate
import ru.sdevo09.schedule.data.api.Entry
import ru.sdevo09.schedule.data.datasource.OnlineScheduleDataSource
import ru.sdevo09.schedule.data.dto.*
import ru.sdevo09.schedule.domain.model.Schedule
import ru.sdevo09.schedule.domain.repository.ScheduleRepository

internal class OnlineScheduleRepository(private val remote: OnlineScheduleDataSource) : ScheduleRepository {
    override suspend fun searchGroups(query: String) = remote.searchGroups(query)

    private val entries = java.util.concurrent.ConcurrentHashMap<String, Entry>()
    private suspend fun schedule(group: String?, date: LocalDate?): Schedule {
        val from = date ?: LocalDate.now().with(DayOfWeek.MONDAY)
        val to = if (date == null) from.plusDays(6) else from
        val calendar = remote.weeks(group, from.toString(), to.toString())
        val lessons = calendar.weeks.flatMap { week ->
            week.days.flatMap { day -> day.lessons.map { entry ->
                entries[entry.id.toString()] = entry
                entry.preview(week.number)
            } }
        }
        return ScheduleDto(calendar.groupId.toString(), calendar.groupName, lessons, weekNumber = calendar.weeks.firstOrNull()?.number?.toString()).toDomain()
    }
    override suspend fun getSchedule(userId: String, date: LocalDate?) = schedule(null, date)
    override suspend fun getGroupSchedule(groupName: String, date: LocalDate?) = schedule(groupName, date)
    override suspend fun getLessonDetails(lessonId: String) = entries.getValue(lessonId).let {
        LessonDetailsDto(lessonId, listOf(LessonSubgroupDto(lessonId, it.subgroup ?: 0, it.teacher, it.room.orEmpty()))).toDomain()
    }
}
