package ru.sdevo09.schedule.data.mock

import java.time.LocalDate
import java.time.LocalTime
import java.time.DayOfWeek
import java.time.temporal.TemporalAdjusters
import ru.sdevo09.schedule.data.dto.LessonPreviewDto
import ru.sdevo09.schedule.data.dto.ScheduleChangeDto
import ru.sdevo09.schedule.data.api.ScheduleApi
import ru.sdevo09.schedule.data.api.toDto
import ru.sdevo09.schedule.data.dto.LessonDetailsDto
import ru.sdevo09.schedule.data.dto.LessonSubgroupDto
import ru.sdevo09.schedule.data.dto.ScheduleDto

class MockScheduleApi : ScheduleApi {
    private val groups = listOf(mockSchedule.title, "БПО09-24-01", "БПО09-24-03")

    override suspend fun searchGroups(query: String) = groups.filterIndexed { index, name ->
        query.isNotBlank() && (name.contains(query.trim(), ignoreCase = true) || index.toString() == query.trim())
    }

    override suspend fun getSchedule(userId: String, date: String?): ScheduleDto {
        require(userId.isNotBlank())
        val day = date?.let { LocalDate.parse(it).dayOfWeek }
        val lessons = mockSchedule.schedule.filter { day == null || it.dayOfWeek == day }
        return ScheduleDto(
            mockSchedule.groupId,
            mockSchedule.title,
            lessons.map { it.toDto().withTiming(date) },
            changes = listOf(ScheduleChangeDto("mock-schedule-change", "1", System.currentTimeMillis(),
                "Уточнена аудитория пары «Базы данных».")),
        )
    }

    override suspend fun getGroupSchedule(groupName: String, date: String?): ScheduleDto {
        val name = groups.firstOrNull { it.equals(groupName, ignoreCase = true) }
            ?: error("Группа не найдена")
        val day = date?.let { LocalDate.parse(it).dayOfWeek }
        val lessons = mockSchedule.schedule.filter { day == null || it.dayOfWeek == day }
        return ScheduleDto(groups.indexOf(name).toString(), name, lessons.map {
            it.toDto().withTiming(date).copy(noteType = null, checkedIn = null)
        })
    }

    private fun LessonPreviewDto.withTiming(requestedDate: String?): LessonPreviewDto {
        val day = DayOfWeek.valueOf(dayOfWeek)
        val date = requestedDate?.let(LocalDate::parse) ?: LocalDate.now()
            .with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)).plusDays(day.ordinal.toLong())
        val times = time.split(" - ").map { LocalTime.parse(it.trim()) }
        return copy(date = date.toString(), startsAt = times[0].toString(), endsAt = times[1].toString())
    }

    override suspend fun getLesson(lessonId: String): LessonDetailsDto {
        val selected = mockSchedule.schedule.first { it.id == lessonId }
        val subgroups = if (selected.subgroupNumber > 0 && selected.type.contains("лаборатор", ignoreCase = true)) {
            mockSchedule.schedule.filter {
                it.subgroupNumber > 0 && it.dayOfWeek == selected.dayOfWeek && it.weekNumber == selected.weekNumber &&
                    it.time == selected.time && it.discipline == selected.discipline && it.type == selected.type
            }
        } else {
            listOf(selected)
        }
        return LessonDetailsDto(lessonId, subgroups.map {
            LessonSubgroupDto(it.id, it.subgroupNumber, it.lector, it.location)
        })
    }
}
