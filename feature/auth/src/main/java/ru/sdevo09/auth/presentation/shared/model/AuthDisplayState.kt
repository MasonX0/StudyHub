// Назначение: Компонент интерфейса AuthContent для авторизации.
package ru.sdevo09.auth.presentation.shared.model

import ru.sdevo09.auth.presentation.shared.components.AuthContent
import ru.sdevo09.design_system.component.atom.button.PrimaryButtonState

internal data class AuthDisplayState(
    val title: String,
    val submit: PrimaryButtonState,
    val loading: Boolean,
    val back: Boolean,
    val avatar: Int?,
    val fields: List<AuthDisplayField>,
    val hint: String?,
    val footer: String?,
    val requirements: String?,
    val error: String?,
    val action: AuthDisplayAction?,
)

internal data class AuthDisplayField(val state: AuthFieldState, val edit: (String) -> AuthIntent)
internal data class AuthDisplayAction(val label: String, val intent: AuthIntent, val enabled: Boolean)
