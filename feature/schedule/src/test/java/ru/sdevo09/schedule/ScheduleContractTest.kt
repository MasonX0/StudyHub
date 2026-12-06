package ru.sdevo09.schedule

import java.time.DayOfWeek
import java.time.LocalDate
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import org.junit.Assert.*
import org.junit.Test
import ru.sdevo09.schedule.data.dto.ScheduleDto
import ru.sdevo09.schedule.data.mock.MockScheduleApi
import ru.sdevo09.schedule.data.repository.OnlineScheduleRepository

class ScheduleContractTest {
    @Test
    fun filtersByDateAndLoadsBothLabSubgroupsOnDemand() = runBlocking {
        val backend = MockScheduleApi()
        val repository = OnlineScheduleRepository(backend)
        val friday = LocalDate.of(2026, 11, 27)
        val own = repository.getSchedule("1", friday)
        assertTrue(own.schedule.isNotEmpty())
        assertTrue(own.schedule.all { it.dayOfWeek == DayOfWeek.FRIDAY })
        val lab = own.schedule.first { it.subgroupNumber == 1 }
        assertEquals(setOf(1, 2), repository.getLessonDetails(lab.id).subgroups.map { it.number }.toSet())
        val other = repository.getGroupSchedule("БПО09-24-01", friday)
        assertNotEquals(own.title, other.title)
        assertTrue(other.schedule.all { it.noteType == null })
        val encoded = Json.encodeToString(ScheduleDto.serializer(), backend.getSchedule("1", friday.toString()))
        assertTrue(encoded.contains("\"group_id\""))
        assertTrue(encoded.contains("\"day_of_week\""))
        assertFalse(encoded.contains("\"dayOfWeek\""))
    }
}
