package ru.sdevo09.design_system.component.molecule.textinput

import androidx.compose.ui.graphics.Color

data class TextInputState(
    val label: String,
    val value: String,
    val singleLine: Boolean = false,
    val enabled: Boolean = true,
    val placeholder: String? = null,
)

internal data class TextInputColors(val border: Color, val text: Color, val label: Color)
