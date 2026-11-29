package ru.sdevo09.auth.presentation.component

import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.input.KeyboardType

internal data class AuthFieldState(
    val label: String,
    val value: String,
    val keyboard: KeyboardType,
    val enabled: Boolean,
    val hidden: Boolean = false,
    val toggleLabel: String? = null,
    val appearance: AuthFieldAppearance = AuthFieldAppearance.Default,
)

internal enum class AuthFieldAppearance { Default, Error, Success }

internal sealed interface AuthFieldIntent {
    data class Edit(val text: String) : AuthFieldIntent
    data object ToggleVisibility : AuthFieldIntent
}
