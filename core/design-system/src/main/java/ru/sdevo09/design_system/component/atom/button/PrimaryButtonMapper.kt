package ru.sdevo09.design_system.component.atom.button

import androidx.compose.foundation.background
import androidx.compose.ui.graphics.Color
import ru.sdevo09.design_system.core.scheme.alias.scheme.ColorSchemeAlias

internal data class PrimaryButtonDisplayState(val background: Color, val foreground: Color)

internal fun PrimaryButtonState.toDisplayState(colors: ColorSchemeAlias): PrimaryButtonDisplayState =
    if (enabled && !muted) PrimaryButtonDisplayState(colors.other.accentPrimary, colors.other.accentOnAccent)
    else PrimaryButtonDisplayState(colors.other.surfacePressed, colors.text.secondary)
