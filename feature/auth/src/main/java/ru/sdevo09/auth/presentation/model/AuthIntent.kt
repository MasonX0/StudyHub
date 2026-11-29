package ru.sdevo09.auth.presentation.model

sealed interface AuthIntent {
    data class Email(val value: String) : AuthIntent
    data class Password(val value: String) : AuthIntent
    data class Repeat(val value: String) : AuthIntent
    data class Code(val value: String) : AuthIntent
    data object ForgotPassword : AuthIntent
    data object Submit : AuthIntent
    data object Resend : AuthIntent
    data object TogglePasswordVisibility : AuthIntent
    data object ShowInformation : AuthIntent
    data object DismissInformation : AuthIntent
    data object Back : AuthIntent
    data object SignOut : AuthIntent
}
