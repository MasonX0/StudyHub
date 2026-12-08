package ru.sdevo09.schedule

import java.time.DayOfWeek
import java.time.LocalDate
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import org.junit.Assert.*
import org.junit.Test
import ru.sdevo09.schedule.data.dto.ScheduleDto
import ru.sdevo09.schedule.data.api.*
import ru.sdevo09.schedule.data.datasource.OnlineScheduleDataSource
import ru.sdevo09.schedule.data.mock.MockScheduleApi
import ru.sdevo09.schedule.data.repository.OnlineScheduleRepository

class ScheduleContractTest {
    @Test
    fun filtersByDateAndLoadsBothLabSubgroupsOnDemand() = runBlocking {
        val backend = MockScheduleApi()
        val source = object : OnlineScheduleApi {
            override suspend fun searchGroups(query: String) = backend.searchGroups(query)
            override suspend fun weeks(group: String?, from: String, to: String): ScheduleCalendar {
                val result = if (group == null) backend.getSchedule("1", from) else backend.getGroupSchedule(group, from)
                val entries = result.lessons.map {
                    Entry(it.id.toInt(), it.discipline, requireNotNull(it.startsAt), requireNotNull(it.endsAt),
                        requireNotNull(it.date), name = it.lector, lessonType = it.type, room = it.location,
                        subgroup = it.subgroupNumber)
                }
                return ScheduleCalendar(result.groupId.toInt(), result.title,
                    listOf(ScheduleWeek(result.lessons.first().weekNumber.toInt(), listOf(ScheduleDay(from, entries)))))
            }
        }
        val repository = OnlineScheduleRepository(OnlineScheduleDataSource(source))
        val friday = LocalDate.of(2026, 11, 27)
        val own = repository.getSchedule("1", friday)
        assertTrue(own.schedule.isNotEmpty())
        assertTrue(own.schedule.all { it.dayOfWeek == DayOfWeek.FRIDAY })
        val lab = own.schedule.first { it.subgroupNumber == 1 }
        val labs = own.schedule.filter { it.discipline == lab.discipline && it.time == lab.time }
        assertEquals(setOf(1, 2), labs.flatMap { repository.getLessonDetails(it.id).subgroups }.map { it.number }.toSet())
        assertEquals(setOf(1, 2), backend.getLesson(lab.id).subgroups.map { it.number }.toSet())
        val other = repository.getGroupSchedule("БПО09-24-01", friday)
        assertNotEquals(own.title, other.title)
        assertTrue(other.schedule.all { it.noteType == null })
        val encoded = Json.encodeToString(ScheduleDto.serializer(), backend.getSchedule("1", friday.toString()))
        assertTrue(encoded.contains("\"group_id\""))
        assertTrue(encoded.contains("\"day_of_week\""))
        assertFalse(encoded.contains("\"dayOfWeek\""))
    }
}
