package ru.sdevo09.profile.data.api

import kotlinx.serialization.Serializable
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import retrofit2.http.GET
import ru.sdevo09.profile.data.dto.*
import ru.sdevo09.profile.data.toDomain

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

internal class OnlineProfileDataSource(
    private val service: OnlineProfileApi,
    private val resolver: android.content.ContentResolver,
    private val origin: okhttp3.HttpUrl,
) : ProfileApi {
    override suspend fun changeAvatar(uri: String) {
        val image = android.net.Uri.parse(uri)
        val mime = requireNotNull(resolver.getType(image)).also { require(it.startsWith("image/")) }
        val extension = requireNotNull(android.webkit.MimeTypeMap.getSingleton().getExtensionFromMimeType(mime))
        val body = object : okhttp3.RequestBody() {
            override fun contentType() = mime.toMediaTypeOrNull()
            override fun writeTo(sink: okio.BufferedSink) {
                requireNotNull(resolver.openInputStream(image)).use { input ->
                    input.copyTo(sink.outputStream())
                }
            }
        }
        service.changeAvatar(okhttp3.MultipartBody.Part.createFormData("file", "avatar.$extension", body))
    }

    override suspend fun profile() = service.current().let {
        ProfileDto(listOfNotNull(it.surname, it.name, it.middleName).joinToString(" "), it.groupName.orEmpty(), it.course ?: 0, 0, 0,
            academicPerformance = it.academicPerformance, institute = it.faculty, program = it.program, studyForm = it.studyForm,
            avatarUrl = it.profilePicture?.let { url -> origin.resolve(url)?.toString() }, email = it.email)
    }
    override suspend fun group() = service.members().map { it.toDomain(origin) }
    override suspend fun courses() = emptyList<CourseDto>()
}
