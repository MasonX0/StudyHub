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
    fun preview(): LessonPreviewDto {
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
            day.get(IsoFields.WEEK_OF_WEEK_BASED_YEAR).toString(), type, subgroup ?: 0, teacher, room.orEmpty(),
            date = date, startsAt = start, endsAt = end)
    }
}

@Serializable internal data class GroupInfo(val id: Int, val name: String)
@Serializable internal data class ChangeRow(val id: String, val lessonId: String, val changedAt: Long, val summary: String)

internal interface ScheduleService {
    @GET("directory/group") suspend fun groupInfo(@Query("query") query: String?): GroupInfo
    @GET("directory/schedule-changes") suspend fun changes(): List<ChangeRow>
    @GET("schedule") suspend fun own(@Query("from") from: String, @Query("to") to: String): List<Entry>
    @GET("schedule/{id}") suspend fun group(@Path("id") id: Int, @Query("from") from: String, @Query("to") to: String): List<Entry>
}

internal class ServerScheduleApi(private val service: ScheduleService) : ScheduleApi {
    private val entries = java.util.concurrent.ConcurrentHashMap<String, Entry>()
    private suspend fun schedule(group: String?, date: String?): ScheduleDto {
        val from = date?.let(LocalDate::parse) ?: LocalDate.now().with(DayOfWeek.MONDAY)
        val to = if (date == null) from.plusDays(6) else from
        val info = service.groupInfo(group)
        val rows = if (group == null) service.own(from.toString(), to.toString())
            else service.group(info.id, from.toString(), to.toString())
        rows.forEach { entries[it.id.toString()] = it }
        val changes = if (group == null) service.changes().map { ScheduleChangeDto(it.id, it.lessonId, it.changedAt, it.summary) } else emptyList()
        return ScheduleDto(info.id.toString(), info.name, rows.map { it.preview() }, changes)
    }
    override suspend fun getSchedule(userId: String, date: String?) = schedule(null, date)
    override suspend fun getGroupSchedule(groupName: String, date: String?) = schedule(groupName, date)
    override suspend fun getLesson(lessonId: String) = entries.getValue(lessonId).let {
        LessonDetailsDto(lessonId, listOf(LessonSubgroupDto(lessonId, it.subgroup ?: 0, it.teacher, it.room.orEmpty())))
    }
}
