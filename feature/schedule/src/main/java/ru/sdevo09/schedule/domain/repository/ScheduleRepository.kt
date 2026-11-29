package ru.sdevo09.schedule.domain.repository

import java.time.LocalDate
import ru.sdevo09.schedule.domain.model.LessonDetails
import ru.sdevo09.schedule.domain.model.Schedule

interface ScheduleRepository {
    suspend fun getSchedule(userId: String, date: LocalDate? = null): Schedule
    suspend fun getGroupSchedule(groupName: String, date: LocalDate? = null): Schedule
    suspend fun getLessonDetails(lessonId: String): LessonDetails
}
