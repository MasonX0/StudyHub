package ru.sdevo09.auth.presentation.model

sealed interface AuthEffect {
    data object ShowInformation : AuthEffect
    data object DismissInformation : AuthEffect
}
