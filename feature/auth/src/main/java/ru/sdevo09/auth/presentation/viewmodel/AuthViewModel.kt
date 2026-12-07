// Назначение: Модель состояния AuthViewModel для авторизации.
package ru.sdevo09.auth.presentation.viewmodel

import android.os.SystemClock
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import retrofit2.HttpException
import ru.sdevo09.auth.R
import ru.sdevo09.auth.domain.model.Session
import ru.sdevo09.auth.domain.repository.AuthRepository
import ru.sdevo09.auth.presentation.shared.model.AuthEffect
import ru.sdevo09.auth.presentation.shared.model.AuthForm
import ru.sdevo09.auth.presentation.shared.model.AuthIntent
import ru.sdevo09.auth.presentation.shared.model.AuthStep
import ru.sdevo09.auth.presentation.shared.model.AuthUiState
import java.io.IOException
import java.net.SocketTimeoutException

/** Управляет входом, восстановлением доступа и завершением сессии. */
class AuthViewModel(
    private val repository: AuthRepository,
) : ViewModel() {
    private val state = MutableStateFlow<AuthUiState>(AuthUiState.Content(AuthForm()))
    val uiState = state.asStateFlow()
    private val effectChannel = Channel<AuthEffect>(Channel.BUFFERED)
    val effects = effectChannel.receiveAsFlow()
    private var proof = ""
    private var resendCount = 0
    private var timer: Job? = null
    private var expiration: Job? = null

    init {
        repository.savedSession()?.let { saved ->
            request(AuthForm()) {
                if (repository.validate(saved)) {
                    showSession(saved)
                } else {
                    repository.clearSession()
                    show(AuthForm())
                }
            }
        }
    }

    fun dispatch(intent: AuthIntent) {
        val current = state.value
        val form = current.form
        if (intent == AuthIntent.Navigation.SignOut) {
            if (current is AuthUiState.SignedIn) {
                expiration?.cancel()
                request(AuthForm()) {
                    try {
                        withTimeout(5_000) { repository.signOut() }
                    } catch (exception: CancellationException) {
                        if (exception !is TimeoutCancellationException) throw exception
                    } catch (_: Exception) {
                        // Local logout still applies if session revocation is unavailable.
                    }
                    show(AuthForm())
                }
            }
            return
        }
        if (current is AuthUiState.SignedIn || current is AuthUiState.Loading) return
        when (intent) {
            is AuthIntent.Form -> handleForm(intent, form)
            is AuthIntent.Recovery -> handleRecovery(intent, form)
            is AuthIntent.Navigation -> handleNavigation(intent, form)
        }
    }

    private fun handleForm(intent: AuthIntent.Form, form: AuthForm) {
        when (intent) {
            is AuthIntent.Form.EditEmail -> show(form.copy(email = intent.value))
            is AuthIntent.Form.EditPassword -> show(form.copy(password = intent.value))
            is AuthIntent.Form.EditRepeatedPassword -> show(form.copy(repeat = intent.value))
            is AuthIntent.Form.EditCode -> show(form.copy(code = intent.value.filter(Char::isDigit).take(6)))
            AuthIntent.Form.Submit -> if (form.canSubmit) submit(form)
            AuthIntent.Form.TogglePasswordVisibility -> show(form.copy(passwordVisible = !form.passwordVisible))
        }
    }

    private fun handleRecovery(intent: AuthIntent.Recovery, form: AuthForm) {
        when (intent) {
            AuthIntent.Recovery.StartRecovery -> show(AuthForm(step = AuthStep.Email, email = form.email))
            AuthIntent.Recovery.ResendCode -> if (form.step == AuthStep.Code && form.resendIn == 0) {
                request(form) {
                    repository.sendCode(form.email.trim())
                    resendCount++
                    startTimer(form.copy(code = ""))
                }
            }
        }
    }

    private fun handleNavigation(intent: AuthIntent.Navigation, form: AuthForm) {
        when (intent) {
            AuthIntent.Navigation.Back -> {
                timer?.cancel()
                proof = ""
                show(AuthForm(step = if (form.step == AuthStep.Code || form.step == AuthStep.Reset)
                    AuthStep.Email else AuthStep.Login, email = form.email))
            }
            AuthIntent.Navigation.SignOut -> Unit
            AuthIntent.Navigation.ShowInformation -> effectChannel.trySend(AuthEffect.ShowInformation)
            AuthIntent.Navigation.DismissInformation -> effectChannel.trySend(AuthEffect.DismissInformation)
        }
    }

    private fun submit(form: AuthForm) = when (form.step) {
        AuthStep.Login -> request(form) {
            val session = repository.signIn(form.email.trim(), form.password)
            showSession(session)
        }
        AuthStep.Email -> request(form) {
            repository.sendCode(form.email.trim())
            resendCount = 0
            startTimer(form.copy(step = AuthStep.Code, code = ""))
        }
        AuthStep.Code -> request(form) {
            proof = repository.verifyCode(form.email.trim(), form.code)
            timer?.cancel()
            show(form.copy(step = AuthStep.Reset, code = "", resendIn = 0))
        }
        AuthStep.Reset -> request(form) {
            repository.resetPassword(form.email.trim(), proof, form.password)
            proof = ""
            show(AuthForm(step = AuthStep.Success, email = form.email))
        }
        AuthStep.Success -> show(AuthForm(email = form.email))
    }

    private fun show(form: AuthForm) { state.value = AuthUiState.Content(form) }

    private fun request(form: AuthForm, action: suspend () -> Unit) {
        state.value = AuthUiState.Loading(form)
        viewModelScope.launch {
            try {
                action()
            } catch (exception: CancellationException) {
                throw exception
            } catch (error: HttpException) {
                val message = when {
                    form.step == AuthStep.Login && error.code() == 401 -> R.string.auth_invalid_credentials
                    error.code() >= 500 -> R.string.auth_service_error
                    else -> R.string.auth_error
                }
                state.value = AuthUiState.Error(form, message)
            } catch (_: SocketTimeoutException) {
                state.value = AuthUiState.Error(form, R.string.auth_timeout)
            } catch (_: IOException) {
                state.value = AuthUiState.Error(form, R.string.auth_server_unavailable)
            } catch (_: Exception) {
                state.value = AuthUiState.Error(state.value.form, R.string.auth_error)
            }
        }
    }

    private fun startTimer(form: AuthForm) {
        timer?.cancel()
        val seconds = when (resendCount) { 0 -> 5; 1 -> 15; else -> 30 }
        val end = SystemClock.elapsedRealtime() + seconds * 1000L
        show(form.copy(resendIn = seconds))
        timer = viewModelScope.launch {
            do {
                delay(250)
                val remaining = ((end - SystemClock.elapsedRealtime() + 999) / 1000).toInt().coerceAtLeast(0)
                val current = state.value
                if (current.form.step != AuthStep.Code) break
                val updated = current.form.copy(resendIn = remaining)
                state.value = when (current) {
                    is AuthUiState.Content -> current.copy(form = updated)
                    is AuthUiState.Error -> current.copy(form = updated)
                    is AuthUiState.Loading -> current.copy(form = updated)
                    is AuthUiState.SignedIn -> current
                }
            } while (remaining > 0)
        }
    }

    private fun showSession(session: Session) {
        state.value = AuthUiState.SignedIn(session)
        expiration?.cancel()
        expiration = viewModelScope.launch {
            delay((session.expiresAt - System.currentTimeMillis()).coerceAtLeast(0))
            repository.clearSession()
            state.value = AuthUiState.Content(AuthForm())
        }
    }
}
