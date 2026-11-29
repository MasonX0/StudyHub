package ru.sdevo09.auth.presentation.component

import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import ru.sdevo09.design_system.core.scheme.alias.scheme.ColorSchemeAlias

internal data class AuthFieldDisplayState(
    val placeholder: String?,
    val caption: String?,
    val outline: Color,
    val foreground: Color,
    val transformation: VisualTransformation,
)

internal fun AuthFieldState.toDisplayState(focused: Boolean, colors: ColorSchemeAlias): AuthFieldDisplayState =
    AuthFieldDisplayState(
        placeholder = label.takeIf { value.isEmpty() && !focused },
        caption = label.takeIf { value.isNotEmpty() || focused },
        outline = when (appearance) {
            AuthFieldAppearance.Error -> colors.other.noteHigh
            AuthFieldAppearance.Success -> colors.other.successTint
            AuthFieldAppearance.Default -> if (focused || value.isNotEmpty()) colors.other.accentPrimary
                else colors.other.noteLow
        },
        foreground = if (enabled) colors.text.primary else colors.other.disabledForeground,
        transformation = if (hidden) PasswordVisualTransformation() else VisualTransformation.None,
    )
