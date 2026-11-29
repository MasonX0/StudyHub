package ru.sdevo09.learning.data.api

import retrofit2.http.GET
import ru.sdevo09.learning.data.dto.CourseDto
import ru.sdevo09.learning.data.dto.ProfileDto

interface LearningApi {
    @GET("profile")
    suspend fun profile(): ProfileDto

    @GET("profile/group/members")
    suspend fun group(): List<ru.sdevo09.learning.domain.model.GroupMember>

    @GET("courses")
    suspend fun courses(): List<CourseDto>
}
