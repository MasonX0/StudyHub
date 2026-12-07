package ru.sdevo09.auth

import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import ru.sdevo09.auth.domain.model.Session
import ru.sdevo09.auth.data.session.SessionDataSource
import ru.sdevo09.auth.data.datasource.OnlineAuthDataSource
import ru.sdevo09.auth.data.mock.MockAuthApi
import ru.sdevo09.auth.data.repository.OnlineAuthRepository

class AuthContractTest {
    @Test
    fun signsInWithSessionCookieAndAcceptsAnySixDigitMockCode() = runBlocking {
        val sessions = object : SessionDataSource {
            var session: Session? = null
            override fun current() = session
            override fun save(session: Session) { this.session = session }
            override fun clear() { session = null }
        }
        val auth = OnlineAuthRepository(OnlineAuthDataSource(MockAuthApi()), sessions)
        val email = "student@example.com"
        val earlier = System.currentTimeMillis()
        val session = auth.signIn(email, "initial")
        assertTrue(session.cookie.startsWith("session="))
        assertFalse(session.cookie.contains(";"))
        assertTrue(session.expiresAt >= earlier + 86_400_000)
        auth.sendCode(email)
        val proof = auth.verifyCode(email, "900123")
        auth.resetPassword(email, proof, "Password1!")
        assertEquals(session.userId, auth.signIn(email, "Password1!").userId)
        auth.signOut()
    }
}
