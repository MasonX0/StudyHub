package ru.sdevo09.learning.data.api

import kotlinx.serialization.Serializable
import retrofit2.http.GET
import ru.sdevo09.learning.data.dto.*
import ru.sdevo09.learning.domain.model.GroupMember

@Serializable
internal data class UserResponse(val name: String, val surname: String, val middleName: String? = null,
    val email: String, val profilePicture: String? = null, val course: Int? = null,
    val groupName: String? = null, val faculty: String? = null, val program: String? = null, val studyForm: String? = null,
    val academicPerformance: List<AcademicPerformanceDto> = emptyList())

@Serializable internal data class MemberRow(val name: String, val birthDate: String? = null, val role: String)

internal interface ProfileService {
    @GET("directory/members") suspend fun members(): List<MemberRow>
    @GET("directory/profile") suspend fun current(): UserResponse
}

internal class ServerLearningApi(private val service: ProfileService) : LearningApi {
    override suspend fun profile() = service.current().let {
        ProfileDto(listOfNotNull(it.surname, it.name, it.middleName).joinToString(" "), it.groupName.orEmpty(), it.course ?: 0, 0, 0,
            academicPerformance = it.academicPerformance, institute = it.faculty, program = it.program, studyForm = it.studyForm,
            avatarUrl = it.profilePicture, email = it.email)
    }
    override suspend fun group() = service.members().map { GroupMember(it.name, it.birthDate.orEmpty(), it.role.takeIf { role -> role == "STUDENT_LEADER" }?.let { "Староста" }) }
    override suspend fun courses() = emptyList<CourseDto>()
}
