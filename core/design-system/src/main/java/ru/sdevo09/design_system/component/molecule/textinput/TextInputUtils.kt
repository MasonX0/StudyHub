package ru.sdevo09.design_system.component.molecule.textinput

import ru.sdevo09.design_system.core.scheme.alias.scheme.ColorSchemeAlias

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
