// Назначение: Эффекты экрана AuthEffect для авторизации.
package ru.sdevo09.auth.presentation.shared.model

sealed interface AuthEffect {
    data object ShowInformation : AuthEffect
    data object DismissInformation : AuthEffect
}
