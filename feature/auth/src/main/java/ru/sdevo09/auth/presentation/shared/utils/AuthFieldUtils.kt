// Назначение: Преобразование данных для интерфейса AuthFieldUtils для авторизации.
package ru.sdevo09.auth.presentation.shared.utils

import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import ru.sdevo09.auth.presentation.shared.model.AuthFieldAppearance
import ru.sdevo09.auth.presentation.shared.model.AuthFieldDisplayState
import ru.sdevo09.auth.presentation.shared.model.AuthFieldState
import ru.sdevo09.design_system.core.scheme.alias.scheme.ColorSchemeAlias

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
