package ru.sdevo09.schedule.data.api

import ru.sdevo09.schedule.data.dto.LessonDetailsDto
import ru.sdevo09.schedule.data.dto.ScheduleDto

interface ScheduleApi {
    /** Finds groups matching the entered name or ID. */
    suspend fun searchGroups(query: String): List<String>

    suspend fun getSchedule(userId: String, date: String?): ScheduleDto

    suspend fun getGroupSchedule(groupName: String, date: String?): ScheduleDto

    suspend fun getLesson(lessonId: String): LessonDetailsDto
}
