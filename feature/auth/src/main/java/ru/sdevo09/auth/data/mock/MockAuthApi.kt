package ru.sdevo09.auth.data.mock

import java.util.UUID
import okhttp3.Headers
import retrofit2.Response
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import ru.sdevo09.auth.data.api.AuthApi
import ru.sdevo09.auth.data.dto.CodeDto
import ru.sdevo09.auth.data.dto.CredentialsDto
import ru.sdevo09.auth.data.dto.EmailDto
import ru.sdevo09.auth.data.dto.ProofDto
import ru.sdevo09.auth.data.dto.ResetPasswordDto
import ru.sdevo09.auth.data.dto.SessionDto

class MockAuthApi : AuthApi {
    private val mutex = Mutex()
    private val passwords = mutableMapOf<String, String>()
    private val challenges = mutableSetOf<String>()
    private val proofs = mutableMapOf<String, String>()

    private var signedIn = false

    override suspend fun currentUser() = mutex.withLock {
        check(signedIn)
        ru.sdevo09.auth.data.dto.CurrentUserDto(1)
    }

    override suspend fun signIn(body: CredentialsDto): Response<SessionDto> {
        delay(250)
        mutex.withLock {
            check(passwords[body.email]?.let { it == body.password } != false) { "Неверная почта или пароль" }
            signedIn = true
        }
        val headers = Headers.of("Set-Cookie", "session=${UUID.randomUUID()}; Max-Age=86400; Path=/; Secure; HttpOnly")
        return Response.success(SessionDto(1, java.time.LocalDateTime.now().plusDays(1).toString()), headers)
    }

    override suspend fun signOut() = mutex.withLock { signedIn = false }

    override suspend fun sendCode(body: EmailDto) {
        mutex.withLock {
            challenges.add(body.email)
            proofs.remove(body.email)
        }
    }

    override suspend fun verifyCode(body: CodeDto): ProofDto = mutex.withLock {
        check(body.email in challenges && body.code.length == 6)
        val proof = UUID.randomUUID().toString()
        proofs[body.email] = proof
        ProofDto(proof)
    }

    override suspend fun resetPassword(body: ResetPasswordDto) {
        mutex.withLock {
            check(proofs[body.email] == body.proof)
            proofs.remove(body.email)
            challenges.remove(body.email)
            passwords[body.email] = body.password
        }
    }
}
