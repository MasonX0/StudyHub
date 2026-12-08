package ru.sdevo09.auth.data.repository

import ru.sdevo09.auth.data.session.SessionDataSource
import retrofit2.HttpException
import ru.sdevo09.auth.data.datasource.OnlineAuthDataSource
import ru.sdevo09.auth.domain.model.Session
import ru.sdevo09.auth.data.dto.CodeDto
import ru.sdevo09.auth.data.dto.CredentialsDto
import ru.sdevo09.auth.data.dto.EmailDto
import ru.sdevo09.auth.data.dto.ResetPasswordDto
import ru.sdevo09.auth.data.toDomain
import ru.sdevo09.auth.domain.repository.AuthRepository

/** Сетевая реализация контракта [AuthRepository]. */
internal class OnlineAuthRepository(
    private val remote: OnlineAuthDataSource,
    private val sessions: SessionDataSource,
) : AuthRepository {
    override fun savedSession() = sessions.current()
    override fun clearSession() = sessions.clear()

    override suspend fun validate(session: Session): Boolean {
        val userId = try {
            currentUserId()
        } catch (error: HttpException) {
            if (error.code() != 401) throw error
            return false
        }
        return userId == session.userId && session.expiresAt > System.currentTimeMillis()
    }

    override suspend fun currentUserId() = remote.currentUser().id.toString()

    override suspend fun signIn(email: String, password: String): Session {
        val response = remote.signIn(CredentialsDto(email, password))
        if (!response.isSuccessful) throw HttpException(response)
        val cookie = response.headers().values("Set-Cookie").asSequence()
            .map { it.substringBefore(';').trim() }
            .firstOrNull { it.startsWith("session=") && it.length > "session=".length }
        return checkNotNull(response.body()).toDomain(checkNotNull(cookie)).also(sessions::save)
    }

    override suspend fun signOut() {
        try {
            remote.signOut()
        } finally {
            clearSession()
        }
    }

    override suspend fun sendCode(email: String) = remote.sendCode(EmailDto(email))
    override suspend fun verifyCode(email: String, code: String) = remote.verifyCode(CodeDto(email, code)).proof
    override suspend fun resetPassword(email: String, proof: String, password: String) =
        remote.resetPassword(ResetPasswordDto(email, proof, password))
}
