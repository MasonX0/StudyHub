package ru.sdevo09.auth.domain.repository

import ru.sdevo09.auth.domain.model.Session

interface AuthRepository {
    suspend fun signIn(email: String, password: String): Session
    suspend fun signOut()
    suspend fun sendCode(email: String)
    suspend fun verifyCode(email: String, code: String): String
    suspend fun resetPassword(email: String, proof: String, password: String)
}
