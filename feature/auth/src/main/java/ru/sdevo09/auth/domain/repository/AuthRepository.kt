package ru.sdevo09.auth.domain.repository

import ru.sdevo09.auth.domain.model.Session

/** Контракт доступа к данным: вход и восстановление доступа. */
interface AuthRepository {
    fun savedSession(): Session?
    suspend fun validate(session: Session): Boolean
    fun clearSession()
    /** Проверяет cookie на сервере и возвращает идентификатор пользователя. */
    suspend fun currentUserId(): String
    suspend fun signIn(email: String, password: String): Session
    suspend fun signOut()
    suspend fun sendCode(email: String)
    suspend fun verifyCode(email: String, code: String): String
    suspend fun resetPassword(email: String, proof: String, password: String)
}
