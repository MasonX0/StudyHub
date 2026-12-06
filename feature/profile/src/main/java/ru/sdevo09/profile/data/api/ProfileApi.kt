package ru.sdevo09.profile.data.api

import retrofit2.http.GET
import ru.sdevo09.profile.data.dto.CourseDto
import ru.sdevo09.profile.data.dto.ProfileDto

interface ProfileApi {
    suspend fun changeAvatar(uri: String)

    @GET("profile")
    suspend fun profile(): ProfileDto

    @GET("profile/group/members")
    suspend fun group(): List<ru.sdevo09.profile.domain.model.GroupMember>

    @GET("courses")
    suspend fun courses(): List<CourseDto>
}
