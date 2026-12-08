// Назначение: Модель состояния AuthUiState для авторизации.
package ru.sdevo09.auth.presentation.shared.model

import ru.sdevo09.auth.domain.model.Session

/** Represents the active sign-in or recovery step. */
sealed interface AuthUiState {
    val form: AuthForm
    data class Content(override val form: AuthForm) : AuthUiState
    data class Loading(override val form: AuthForm) : AuthUiState
    data class Error(override val form: AuthForm, val message: Int) : AuthUiState
    data class SignedIn(val session: Session, override val form: AuthForm = AuthForm()) : AuthUiState
}
