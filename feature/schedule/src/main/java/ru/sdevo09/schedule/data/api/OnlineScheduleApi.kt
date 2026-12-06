package ru.sdevo09.schedule.data.api

import java.time.*
import java.time.temporal.IsoFields
import kotlinx.serialization.Serializable
import retrofit2.http.*
import ru.sdevo09.schedule.data.dto.*

@Serializable
internal data class Entry(val id: Int, val subject: String, val start: String, val end: String,
    val date: String, val name: String? = null, val surname: String? = null, val middleName: String? = null,
    val lessonType: String, val room: String? = null, val subgroup: Int? = null) {
    val teacher get() = listOfNotNull(surname, name, middleName).joinToString(" ")
    fun preview(weekNumber: Int): LessonPreviewDto {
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
}

/** Calendar interval returned in chronological order, including empty days. */
@Serializable internal data class ScheduleCalendar(val groupId: Int, val groupName: String, val weeks: List<ScheduleWeek>)
@Serializable internal data class ScheduleWeek(val number: Int, val days: List<ScheduleDay>)
@Serializable internal data class ScheduleDay(val date: String, val lessons: List<Entry>)

/** HTTP-контракт для доступа к данным через Retrofit. */
internal interface OnlineScheduleApi {
    /** Finds groups matching the entered name or ID. */
    @GET("directory/groups")
    suspend fun searchGroups(@Query("query") query: String): List<String>

    @GET("schedule/weeks")
    suspend fun weeks(@Query("query") group: String?, @Query("from") from: String, @Query("to") to: String): ScheduleCalendar
}

internal class OnlineScheduleDataSource(private val service: OnlineScheduleApi) : ScheduleApi {
    override suspend fun searchGroups(query: String) = service.searchGroups(query)

    private val entries = java.util.concurrent.ConcurrentHashMap<String, Entry>()
    private suspend fun schedule(group: String?, date: String?): ScheduleDto {
        val from = date?.let(LocalDate::parse) ?: LocalDate.now().with(DayOfWeek.MONDAY)
        val to = if (date == null) from.plusDays(6) else from
        val calendar = service.weeks(group, from.toString(), to.toString())
        val lessons = calendar.weeks.flatMap { week ->
            week.days.flatMap { day -> day.lessons.map { entry ->
                entries[entry.id.toString()] = entry
                entry.preview(week.number)
            } }
        }
        return ScheduleDto(calendar.groupId.toString(), calendar.groupName, lessons, weekNumber = calendar.weeks.firstOrNull()?.number?.toString())
    }
    override suspend fun getSchedule(userId: String, date: String?) = schedule(null, date)
    override suspend fun getGroupSchedule(groupName: String, date: String?) = schedule(groupName, date)
    override suspend fun getLesson(lessonId: String) = entries.getValue(lessonId).let {
        LessonDetailsDto(lessonId, listOf(LessonSubgroupDto(lessonId, it.subgroup ?: 0, it.teacher, it.room.orEmpty())))
    }
}
