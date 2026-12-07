// Назначение: Компонент интерфейса ActiveLessonTest для расписания.
package ru.sdevo09.schedule

import java.time.DayOfWeek
import java.time.LocalDateTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import ru.sdevo09.schedule.presentation.screen.schedule.utils.activeLessonId
import ru.sdevo09.schedule.presentation.shared.model.ScheduleItemUiState

class ActiveLessonTest {
    private val friday = LocalDateTime.of(2026, 11, 27, 10, 0)

    @Test
    fun currentLessonTakesPrecedenceOverNext() {
        val upcoming = lesson("upcoming", DayOfWeek.FRIDAY, "10:30 — 12:00")
        val current = lesson("current", DayOfWeek.FRIDAY, "09:30 — 11:00")
        assertEquals("current", listOf(upcoming, current).activeLessonId(friday))
    }

    @Test
    fun selectsNextLessonAcrossDaysAndSkipsFinishedLessons() {
        val lessons = listOf(
            lesson("finished", DayOfWeek.FRIDAY, "08:30 — 10:00"),
            lesson("next", DayOfWeek.SATURDAY, "08:30 — 10:00"),
        )
        assertEquals("next", lessons.activeLessonId(friday))
        assertNull(lessons.activeLessonId(friday.plusDays(1)))
    }

    @Test
    fun highlightsUpcomingLessonStartingWithinOneDay() {
        val lessons = listOf(lesson("next", DayOfWeek.SATURDAY, "10:00 — 11:00"))
        assertNull(lessons.activeLessonId(friday.minusSeconds(1)))
        assertEquals("next", lessons.activeLessonId(friday))
    }

    @Test
    fun usesSelectedDateInsteadOfReinterpretingItsWeekday() {
        val lessons = listOf(lesson("lesson", DayOfWeek.FRIDAY, "10:00 — 11:00"))
        assertNull(lessons.activeLessonId(friday, friday.toLocalDate().plusWeeks(1)))
        assertEquals("lesson", lessons.activeLessonId(friday, friday.toLocalDate()))
    }

    private fun lesson(id: String, day: DayOfWeek, time: String) =
        ScheduleItemUiState(id, "Предмет", day, time, "11", "практика", 0, "Преподаватель", "101")
}
