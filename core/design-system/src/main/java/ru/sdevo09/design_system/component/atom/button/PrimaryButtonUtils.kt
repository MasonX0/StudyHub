package ru.sdevo09.design_system.component.atom.button

import androidx.compose.foundation.background
import ru.sdevo09.design_system.core.scheme.alias.scheme.ColorSchemeAlias

internal fun PrimaryButtonState.toDisplayState(colors: ColorSchemeAlias): PrimaryButtonDisplayState =
    if (enabled && !muted) PrimaryButtonDisplayState(colors.other.accentPrimary, colors.other.accentOnAccent)
    else PrimaryButtonDisplayState(colors.other.surfacePressed, colors.text.secondary)
