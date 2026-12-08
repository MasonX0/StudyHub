package ru.sdevo09.auth.data.api

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.POST
import ru.sdevo09.auth.data.dto.CodeDto
import ru.sdevo09.auth.data.dto.CredentialsDto
import ru.sdevo09.auth.data.dto.EmailDto
import ru.sdevo09.auth.data.dto.ProofDto
import ru.sdevo09.auth.data.dto.ResetPasswordDto
import ru.sdevo09.auth.data.dto.SessionDto

interface AuthApi {
    @retrofit2.http.GET("users/me") suspend fun currentUser(): ru.sdevo09.auth.data.dto.CurrentUserDto
    @POST("login") suspend fun signIn(@Body body: CredentialsDto): Response<SessionDto>
    @POST("logout") suspend fun signOut()
    @POST("auth/password/code") suspend fun sendCode(@Body body: EmailDto)
    @POST("auth/password/verify") suspend fun verifyCode(@Body body: CodeDto): ProofDto
    @POST("auth/password/reset") suspend fun resetPassword(@Body body: ResetPasswordDto)
}
