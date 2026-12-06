package ru.sdevo09.auth.data.repository

import retrofit2.HttpException
import ru.sdevo09.auth.data.api.AuthApi
import ru.sdevo09.auth.domain.model.Session
import ru.sdevo09.auth.data.dto.CodeDto
import ru.sdevo09.auth.data.dto.CredentialsDto
import ru.sdevo09.auth.data.dto.EmailDto
import ru.sdevo09.auth.data.dto.ResetPasswordDto
import ru.sdevo09.auth.data.toDomain
import ru.sdevo09.auth.domain.repository.AuthRepository

/** Сетевая реализация контракта [AuthRepository]. */
class OnlineAuthRepository(private val api: AuthApi) : AuthRepository {
    override suspend fun currentUserId() = api.currentUser().id.toString()

    override suspend fun signIn(email: String, password: String): Session {
        val response = api.signIn(CredentialsDto(email, password))
        if (!response.isSuccessful) throw HttpException(response)
        val cookie = response.headers().values("Set-Cookie").asSequence()
            .map { it.substringBefore(';').trim() }
            .firstOrNull { it.startsWith("session=") && it.length > "session=".length }
        return checkNotNull(response.body()).toDomain(checkNotNull(cookie))
    }

    override suspend fun signOut() = api.signOut()

    override suspend fun sendCode(email: String) = api.sendCode(EmailDto(email))
    override suspend fun verifyCode(email: String, code: String) = api.verifyCode(CodeDto(email, code)).proof
    override suspend fun resetPassword(email: String, proof: String, password: String) =
        api.resetPassword(ResetPasswordDto(email, proof, password))
}
