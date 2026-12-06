package ru.sdevo09.design_system.component.atom.dialogaction

import androidx.compose.foundation.background
import androidx.compose.ui.graphics.Color



data class DialogActionState(val label: String, val tone: DialogActionTone, val enabled: Boolean = true)

enum class DialogActionTone { Neutral, Destructive }

internal data class DialogActionDisplayState(
    val label: String, val enabled: Boolean, val background: Color, val foreground: Color,
)
