package ru.sdevo09.design_system.component.molecule.textinput

import androidx.compose.ui.graphics.Color
import ru.sdevo09.design_system.core.scheme.alias.scheme.ColorSchemeAlias

internal data class TextInputColors(val border: Color, val text: Color, val label: Color)

internal fun TextInputState.toColors(focused: Boolean, colors: ColorSchemeAlias): TextInputColors =
    TextInputColors(
        border = when {
            !enabled -> colors.other.borderDefault
            focused -> colors.other.borderFocus
            else -> colors.text.tertiary
        },
        text = if (enabled) colors.text.primary else colors.other.disabledForeground,
        label = if (enabled) colors.text.secondary else colors.other.disabledForeground,
    )
