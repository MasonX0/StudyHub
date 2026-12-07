// Назначение: Действия пользователя AuthIntent для авторизации.
package ru.sdevo09.auth.presentation.shared.model

/** Действия пользователя: вход и восстановление доступа. */
sealed interface AuthIntent {

    /** Handles authentication form input. */
    sealed interface Form : AuthIntent {
        data class EditEmail(val value: String) : Form
        data class EditPassword(val value: String) : Form
        data class EditRepeatedPassword(val value: String) : Form
        data class EditCode(val value: String) : Form
        data object Submit : Form
        data object TogglePasswordVisibility : Form
    }

    /** Handles account recovery. */
    sealed interface Recovery : AuthIntent {
        data object StartRecovery : Recovery
        data object ResendCode : Recovery
    }

    /** Handles screen navigation and session actions. */
    sealed interface Navigation : AuthIntent {
        data object ShowInformation : Navigation
        data object DismissInformation : Navigation
        data object Back : Navigation
        data object SignOut : Navigation
    }
}
