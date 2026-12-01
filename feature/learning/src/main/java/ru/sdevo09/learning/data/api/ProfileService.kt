package ru.sdevo09.learning.data.api

import kotlinx.serialization.Serializable
import retrofit2.http.GET
import ru.sdevo09.learning.data.dto.*
import ru.sdevo09.learning.domain.model.GroupMember

@Serializable
internal data class UserResponse(val name: String, val surname: String, val middleName: String? = null,
    val email: String, val profilePicture: String? = null)

internal interface ProfileService {
    @GET("users/me") suspend fun current(): UserResponse
}

internal class ServerLearningApi(private val service: ProfileService) : LearningApi {
    override suspend fun profile() = service.current().let {
        ProfileDto(listOfNotNull(it.surname, it.name, it.middleName).joinToString(" "), "", 0, 0, 0,
            avatarUrl = it.profilePicture, email = it.email)
    }
    override suspend fun group() = emptyList<GroupMember>()
    override suspend fun courses() = emptyList<CourseDto>()
}
