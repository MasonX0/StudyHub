package ru.sdevo09.schedule.data.api

import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query
import ru.sdevo09.schedule.data.dto.LessonDetailsDto
import ru.sdevo09.schedule.data.dto.ScheduleDto

interface ScheduleApi {
    /** Finds groups matching the entered name or ID. */
    @GET("directory/groups")
    suspend fun searchGroups(@Query("query") query: String): List<String>

    @GET("users/{userId}/schedule")
    suspend fun getSchedule(@Path("userId") userId: String, @Query("date") date: String?): ScheduleDto

    @GET("schedule/groups")
    suspend fun getGroupSchedule(@Query("group_name") groupName: String, @Query("date") date: String?): ScheduleDto

    @GET("schedule/lessons/{lessonId}")
    suspend fun getLesson(@Path("lessonId") lessonId: String): LessonDetailsDto
}
