// Назначение: Компонент интерфейса AuthForm для авторизации.
package ru.sdevo09.auth.presentation.shared.model

import android.util.Patterns

data class AuthForm(
    val step: AuthStep = AuthStep.Login,
    val email: String = "",
    val password: String = "",
    val repeat: String = "",
    val code: String = "",
    val resendIn: Int = 0,
    val passwordVisible: Boolean = false,
) {
    val emailValid get() = Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()
    val passwordValid get() = password.length >= 8 && password.any(Char::isUpperCase) &&
        password.any(Char::isLowerCase) && password.any(Char::isDigit) &&
        password.any { !it.isLetterOrDigit() && !it.isWhitespace() } && password.none(Char::isWhitespace)
    val canSubmit get() = when (step) {
        AuthStep.Login -> emailValid && password.isNotEmpty()
        AuthStep.Email -> emailValid
        AuthStep.Code -> code.length == 6
        AuthStep.Reset -> passwordValid && password == repeat
        AuthStep.Success -> true
    }
}
