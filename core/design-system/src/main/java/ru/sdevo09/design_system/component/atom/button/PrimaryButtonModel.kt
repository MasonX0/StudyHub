package ru.sdevo09.design_system.component.atom.button

import androidx.compose.foundation.background
import androidx.compose.ui.graphics.Color



data class PrimaryButtonState(val label: String, val enabled: Boolean = true, val muted: Boolean = false)

internal data class PrimaryButtonDisplayState(val background: Color, val foreground: Color)
