package ru.sdevo09.auth.data.datasource

import ru.sdevo09.auth.data.api.AuthApi
import ru.sdevo09.auth.data.dto.*

internal class OnlineAuthDataSource(private val api: AuthApi) {
    suspend fun currentUser() = api.currentUser()
    suspend fun signIn(credentials: CredentialsDto) = api.signIn(credentials)
    suspend fun signOut() = api.signOut()
    suspend fun sendCode(email: EmailDto) = api.sendCode(email)
    suspend fun verifyCode(code: CodeDto) = api.verifyCode(code)
    suspend fun resetPassword(reset: ResetPasswordDto) = api.resetPassword(reset)
}
