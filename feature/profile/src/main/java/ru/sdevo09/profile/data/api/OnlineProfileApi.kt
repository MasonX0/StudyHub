package ru.sdevo09.profile.data.api

import kotlinx.serialization.Serializable
import retrofit2.http.GET
import ru.sdevo09.profile.data.dto.*

@Serializable
internal data class UserResponse(val name: String, val surname: String, val middleName: String? = null,
    val email: String, val profilePicture: String? = null, val course: Int? = null,
    val groupName: String? = null, val faculty: String? = null, val program: String? = null, val studyForm: String? = null,
    val academicPerformance: List<AcademicPerformanceDto> = emptyList())

@Serializable internal data class MemberRow(val name: String, val birthDate: String? = null, val role: String, val avatarUrl: String? = null)

/** HTTP-контракт для доступа к данным через Retrofit. */
internal interface OnlineProfileApi {
    @retrofit2.http.Multipart
    @retrofit2.http.PUT("users/picture")
    suspend fun changeAvatar(@retrofit2.http.Part file: okhttp3.MultipartBody.Part)

    @GET("directory/members") suspend fun members(): List<MemberRow>
    @GET("directory/profile") suspend fun current(): UserResponse
}
